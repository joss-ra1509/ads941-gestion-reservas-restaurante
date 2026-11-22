package sv.edu.udb.reservas;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Capa de lógica de negocio: reglas RN01 a RN07 y acceso a datos con consultas parametrizadas. */
@Service
public class RestauranteService {
    static final int DURACION = 90;   // RN01
    private final JdbcTemplate jdbc;
    private final PasswordEncoder enc;
    public RestauranteService(JdbcTemplate jdbc, PasswordEncoder enc) { this.jdbc = jdbc; this.enc = enc; }

    // ---- Clientes (CU02) ----
    public List<Map<String, Object>> clientes(String q) {
        String like = "%" + q.trim() + "%";
        return jdbc.queryForList("""
            SELECT p.id_persona AS id, CONCAT(p.nombre,' ',p.apellido) AS nombre, p.telefono, p.correo, c.restricciones_alimentarias AS restricciones
            FROM cliente c JOIN persona p ON p.id_persona = c.id_persona
            WHERE p.nombre LIKE ? OR p.apellido LIKE ? OR p.telefono LIKE ? ORDER BY p.nombre""", like, like, like);
    }

    @Transactional
    public void registrarCliente(String nombre, String apellido, String telefono, String correo, String restricciones) {
        if (nombre.trim().length() < 2 || apellido.trim().length() < 2 || !telefono.matches("\\d{8}")
                || (!correo.isBlank() && !correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")))
            throw new IllegalArgumentException("Revise los datos: nombre, apellido, teléfono de 8 dígitos y correo válido.");
        Integer dup = jdbc.queryForObject("SELECT COUNT(*) FROM persona p JOIN cliente c ON c.id_persona=p.id_persona WHERE p.telefono=?", Integer.class, telefono);
        if (dup != null && dup > 0) throw new IllegalArgumentException("Ya existe un cliente con ese teléfono.");
        var kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("INSERT INTO persona(nombre,apellido,telefono,correo) VALUES(?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nombre.trim()); ps.setString(2, apellido.trim()); ps.setString(3, telefono);
            ps.setString(4, correo.isBlank() ? null : correo.trim()); return ps;
        }, kh);
        jdbc.update("INSERT INTO cliente(id_persona,fecha_registro,restricciones_alimentarias) VALUES(?,CURDATE(),?)",
                kh.getKey().intValue(), restricciones.isBlank() ? null : restricciones.trim());
    }

    // ---- Disponibilidad (CU04) ----
    public List<Map<String, Object>> zonas() { return jdbc.queryForList("SELECT id_zona AS id, nombre_zona AS nombre FROM zona"); }

    private record Consulta(LocalDate fecha, LocalTime hora, int personas, Integer zona) {}

    private Consulta leer(Map<String, String> f) {
        try {
            var fecha = LocalDate.parse(f.get("fecha")); var hora = LocalTime.parse(f.get("hora"));
            int personas = Integer.parseInt(f.get("personas"));
            Integer zona = f.get("zona") == null || f.get("zona").isBlank() ? null : Integer.valueOf(f.get("zona"));
            var inicio = LocalDateTime.of(fecha, hora);
            if (personas < 1 || personas > 20) throw new IllegalArgumentException("El número de personas debe estar entre 1 y 20.");
            if (inicio.isBefore(LocalDateTime.now().plusHours(2))) throw new IllegalArgumentException("La reserva requiere al menos 2 horas de anticipación.");  // RN03
            if (inicio.isAfter(LocalDateTime.now().plusDays(60))) throw new IllegalArgumentException("Solo se puede reservar con hasta 60 días de anticipación.");
            return new Consulta(fecha, hora, personas, zona);
        } catch (DateTimeException | NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Fecha, hora o número de personas no válidos.");
        }
    }

    public List<Map<String, Object>> mesasLibres(Map<String, String> f) { return libres(leer(f)); }

    private List<Map<String, Object>> libres(Consulta c) { return libres(c, 0); }

    private List<Map<String, Object>> libres(Consulta c, int excluir) {   // RN01: sin traslapes
        String sql = """
            SELECT m.id_mesa AS id, m.numero, m.capacidad, z.nombre_zona AS zona FROM mesa m JOIN zona z ON z.id_zona = m.id_zona
            WHERE m.capacidad >= ? AND m.estado <> 'Mantenimiento' AND m.id_mesa NOT IN (
              SELECT d.id_mesa FROM detalle_reserva d JOIN reserva r ON r.id_reserva = d.id_reserva
              WHERE r.fecha = ? AND r.estado IN ('Confirmada','Modificada') AND r.hora_inicio < ? AND r.hora_fin > ? AND r.id_reserva <> ?)"""
                + (c.zona() != null ? " AND m.id_zona = ?" : "") + " ORDER BY m.capacidad, m.numero";
        var p = new ArrayList<Object>(List.of(c.personas(), c.fecha(), c.hora().plusMinutes(DURACION), c.hora(), excluir));
        if (c.zona() != null) p.add(c.zona());
        return jdbc.queryForList(sql, p.toArray());
    }

    // ---- Reservas (CU03, CU06, CU08) ----
    @Transactional
    public void crearReserva(Map<String, String> f, String correoUsuario) {
        var c = leer(f);
        int idMesa, idCliente;
        try { idMesa = Integer.parseInt(f.get("idMesa")); idCliente = Integer.parseInt(f.get("idCliente")); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Seleccione un cliente y una mesa disponible."); }
        if (libres(c).stream().noneMatch(m -> ((Number) m.get("id")).intValue() == idMesa))
            throw new IllegalArgumentException("La mesa ya no está disponible en ese horario.");   // revalida en servidor
        Integer idUsuario = jdbc.queryForObject("SELECT id_persona FROM persona WHERE correo=?", Integer.class, correoUsuario);
        String nota = f.getOrDefault("nota", "").trim();
        var kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("INSERT INTO reserva(id_cliente,id_usuario,fecha,hora_inicio,hora_fin,num_personas,nota_especial) VALUES(?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idCliente); ps.setInt(2, idUsuario); ps.setObject(3, c.fecha()); ps.setObject(4, c.hora());
            ps.setObject(5, c.hora().plusMinutes(DURACION)); ps.setInt(6, c.personas());
            ps.setString(7, nota.isEmpty() ? null : nota.substring(0, Math.min(nota.length(), 250))); return ps;
        }, kh);
        int idReserva = kh.getKey().intValue();
        jdbc.update("INSERT INTO detalle_reserva(id_reserva,id_mesa) VALUES(?,?)", idReserva, idMesa);
        bitacora(idUsuario, "Reserva " + idReserva + " creada"); notificar(idReserva, "Comprobante");
    }

    public List<Map<String, Object>> reservasDelDia(LocalDate fecha) {
        return jdbc.queryForList("""
            SELECT r.id_reserva AS id, TIME_FORMAT(r.hora_inicio,'%H:%i') AS inicio, TIME_FORMAT(r.hora_fin,'%H:%i') AS fin,
                   CONCAT(p.nombre,' ',p.apellido) AS cliente, GROUP_CONCAT(m.numero) AS mesa, r.num_personas AS personas, r.estado, r.nota_especial AS nota
            FROM reserva r JOIN persona p ON p.id_persona = r.id_cliente
            JOIN detalle_reserva d ON d.id_reserva = r.id_reserva JOIN mesa m ON m.id_mesa = d.id_mesa
            WHERE r.fecha = ? GROUP BY r.id_reserva, p.nombre, p.apellido ORDER BY r.hora_inicio""", fecha);
    }

    @Transactional
    public void cambiarEstado(int id, String accion, String correoUsuario) {
        var estado = jdbc.queryForList("SELECT estado FROM reserva WHERE id_reserva=?", String.class, id);
        if (estado.isEmpty()) throw new IllegalArgumentException("La reserva no existe.");
        if (!estado.get(0).equals("Confirmada") && !estado.get(0).equals("Modificada")) throw new IllegalArgumentException("La reserva ya no está activa.");
        if (accion.equals("cancelar")) { jdbc.update("UPDATE reserva SET estado='Cancelada' WHERE id_reserva=?", id); notificar(id, "Cancelacion"); }
        else if (accion.equals("llegada")) {
            jdbc.update("UPDATE reserva SET estado='Cumplida' WHERE id_reserva=?", id);
            jdbc.update("UPDATE mesa SET estado='Ocupada' WHERE id_mesa IN (SELECT id_mesa FROM detalle_reserva WHERE id_reserva=?)", id);
        } else throw new IllegalArgumentException("Acción no válida.");
        bitacora(jdbc.queryForObject("SELECT id_persona FROM persona WHERE correo=?", Integer.class, correoUsuario), "Reserva " + id + " " + accion);
    }

    // ---- Mesas (CU09) y panel ----
    public List<Map<String, Object>> mesas() {
        return jdbc.queryForList("SELECT m.id_mesa AS id, m.numero, m.capacidad, m.estado, z.nombre_zona AS zona FROM mesa m JOIN zona z ON z.id_zona=m.id_zona ORDER BY z.id_zona, m.numero");
    }
    public void estadoMesa(int id, String estado) {
        if (!List.of("Disponible", "Ocupada", "Mantenimiento").contains(estado)) throw new IllegalArgumentException("Estado no válido.");
        Integer futuras = jdbc.queryForObject("SELECT COUNT(*) FROM detalle_reserva d JOIN reserva r ON r.id_reserva=d.id_reserva WHERE d.id_mesa=? AND r.estado IN ('Confirmada','Modificada') AND r.fecha>=CURDATE()", Integer.class, id);
        if (estado.equals("Mantenimiento") && futuras != null && futuras > 0) throw new IllegalArgumentException("La mesa tiene reservas futuras activas.");
        jdbc.update("UPDATE mesa SET estado=? WHERE id_mesa=?", estado, id);
    }
    public int ocupacion() {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM mesa WHERE estado<>'Mantenimiento'", Integer.class);
        Integer ocupadas = jdbc.queryForObject("SELECT COUNT(*) FROM mesa WHERE estado='Ocupada'", Integer.class);
        return total == null || total == 0 ? 0 : 100 * ocupadas / total;
    }
    private void bitacora(Integer idUsuario, String accion) { jdbc.update("INSERT INTO bitacora(id_usuario,accion) VALUES(?,?)", idUsuario, accion); }

    // ---- CU05 Modificar reserva ----
    public Map<String, Object> reserva(int id) {
        var l = jdbc.queryForList("""
            SELECT r.id_reserva AS id, r.fecha, TIME_FORMAT(r.hora_inicio,'%H:%i') AS hora, r.num_personas AS personas, r.estado,
                   CONCAT(p.nombre,' ',p.apellido) AS cliente, GROUP_CONCAT(d.id_mesa) AS mesas
            FROM reserva r JOIN persona p ON p.id_persona=r.id_cliente JOIN detalle_reserva d ON d.id_reserva=r.id_reserva
            WHERE r.id_reserva=? GROUP BY r.id_reserva, r.fecha, r.hora_inicio, r.num_personas, r.estado, p.nombre, p.apellido""", id);
        if (l.isEmpty()) throw new IllegalArgumentException("La reserva no existe.");
        return l.get(0);
    }
    public List<Map<String, Object>> mesasParaEditar(int id, Map<String, String> f) { return libres(leer(f), id); }

    @Transactional
    public void modificarReserva(int id, Map<String, String> f, String correo) {
        var r = reserva(id);
        if (!List.of("Confirmada", "Modificada").contains(r.get("estado"))) throw new IllegalArgumentException("La reserva ya no está activa.");
        var actual = LocalDateTime.of(LocalDate.parse(String.valueOf(r.get("fecha"))), LocalTime.parse((String) r.get("hora")));
        if (actual.isBefore(LocalDateTime.now().plusHours(2))) throw new IllegalArgumentException("Ya no se puede modificar: faltan menos de 2 horas.");   // RN05
        var c = leer(f); int idMesa;
        try { idMesa = Integer.parseInt(f.get("idMesa")); } catch (NumberFormatException e) { throw new IllegalArgumentException("Seleccione una mesa disponible."); }
        if (libres(c, id).stream().noneMatch(m -> ((Number) m.get("id")).intValue() == idMesa)) throw new IllegalArgumentException("La mesa ya no está disponible en ese horario.");
        jdbc.update("UPDATE reserva SET fecha=?, hora_inicio=?, hora_fin=?, num_personas=?, estado='Modificada', asistencia='Pendiente' WHERE id_reserva=?",
                c.fecha(), c.hora(), c.hora().plusMinutes(DURACION), c.personas(), id);
        jdbc.update("DELETE FROM detalle_reserva WHERE id_reserva=?", id);
        jdbc.update("INSERT INTO detalle_reserva(id_reserva,id_mesa) VALUES(?,?)", id, idMesa);
        bitacora(jdbc.queryForObject("SELECT id_persona FROM persona WHERE correo=?", Integer.class, correo), "Reserva " + id + " modificada");
        notificar(id, "Modificacion");
    }

    // ---- CU13 Notificaciones (el envío se registra; ver README) ----
    public void notificar(int idReserva, String tipo) { jdbc.update("INSERT INTO notificacion(id_reserva,tipo) VALUES(?,?)", idReserva, tipo); }

    @Scheduled(fixedRate = 3600000)   // cada hora: recordatorio a reservas de las próximas 24 h
    public int enviarRecordatorios() {
        return jdbc.update("""
            INSERT INTO notificacion(id_reserva,tipo) SELECT r.id_reserva,'Recordatorio' FROM reserva r
            WHERE r.estado IN ('Confirmada','Modificada') AND TIMESTAMP(r.fecha,r.hora_inicio) BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL 24 HOUR)
            AND NOT EXISTS (SELECT 1 FROM notificacion n WHERE n.id_reserva=r.id_reserva AND n.tipo='Recordatorio')""");
    }
    public List<Map<String, Object>> notificaciones() {
        return jdbc.queryForList("""
            SELECT n.id_notificacion AS id, n.id_reserva AS reserva, n.tipo, n.canal, DATE_FORMAT(n.fecha_envio,'%d/%m/%Y %H:%i') AS fecha, n.estado, r.token,
                   CONCAT(p.nombre,' ',p.apellido) AS cliente, p.correo
            FROM notificacion n JOIN reserva r ON r.id_reserva=n.id_reserva JOIN persona p ON p.id_persona=r.id_cliente ORDER BY n.id_notificacion DESC LIMIT 50""");
    }

    // ---- CU07 Confirmar asistencia (enlace público con token) ----
    public Map<String, Object> reservaPorToken(String token) {
        var l = jdbc.queryForList("""
            SELECT r.id_reserva AS id, r.fecha, TIME_FORMAT(r.hora_inicio,'%H:%i') AS hora, r.num_personas AS personas, r.estado, r.asistencia,
                   CONCAT(p.nombre,' ',p.apellido) AS cliente FROM reserva r JOIN persona p ON p.id_persona=r.id_cliente WHERE r.token=?""", token);
        if (l.isEmpty()) throw new IllegalArgumentException("Enlace no válido.");
        return l.get(0);
    }
    @Transactional
    public void responderAsistencia(String token, String respuesta) {
        var r = reservaPorToken(token); int id = ((Number) r.get("id")).intValue();
        if (!List.of("Confirmada", "Modificada").contains(r.get("estado"))) throw new IllegalArgumentException("Esta reserva ya no está activa.");
        if (respuesta.equals("confirmo")) jdbc.update("UPDATE reserva SET asistencia='Confirma' WHERE id_reserva=?", id);
        else if (respuesta.equals("cancelo")) { jdbc.update("UPDATE reserva SET asistencia='Cancela', estado='Cancelada' WHERE id_reserva=?", id); notificar(id, "Cancelacion"); }
        else throw new IllegalArgumentException("Respuesta no válida.");
    }

    // ---- CU15 Lista de espera ----
    public List<Map<String, Object>> listaEspera() {
        var l = jdbc.queryForList("""
            SELECT w.id_espera AS id, w.fecha, TIME_FORMAT(w.hora,'%H:%i') AS hora, w.num_personas AS personas, CONCAT(p.nombre,' ',p.apellido) AS cliente, p.telefono
            FROM lista_espera w JOIN persona p ON p.id_persona=w.id_cliente WHERE w.estado='Activa' ORDER BY w.fecha, w.hora""");
        for (var w : l) {
            try { w.put("disponible", !libres(new Consulta(LocalDate.parse(String.valueOf(w.get("fecha"))), LocalTime.parse((String) w.get("hora")), ((Number) w.get("personas")).intValue(), null)).isEmpty()); }
            catch (RuntimeException e) { w.put("disponible", false); }
        }
        return l;
    }
    public void agregarEspera(Map<String, String> f) {
        var c = leer(f); int cli;
        try { cli = Integer.parseInt(f.get("idCliente")); } catch (NumberFormatException e) { throw new IllegalArgumentException("Seleccione un cliente."); }
        jdbc.update("INSERT INTO lista_espera(id_cliente,fecha,hora,num_personas) VALUES(?,?,?,?)", cli, c.fecha(), c.hora(), c.personas());
    }
    public void cerrarEspera(int id) { jdbc.update("UPDATE lista_espera SET estado='Atendida' WHERE id_espera=?", id); }

    // ---- CU16 Perfil de usuario (P03) ----
    public Map<String, Object> perfil(String correo) {
        var l = jdbc.queryForList("""
            SELECT CONCAT(p.nombre,' ',p.apellido) AS nombre, p.correo, p.telefono, r.nombre_rol AS rol, u.estado
            FROM usuario u JOIN persona p ON p.id_persona=u.id_persona JOIN rol r ON r.id_rol=u.id_rol
            WHERE p.correo=?""", correo);
        if (l.isEmpty()) throw new IllegalArgumentException("Usuario no encontrado.");
        return l.get(0);
    }

    @Transactional
    public void cambiarClave(String correo, String actual, String nueva, String repetir) {
        if (nueva == null || nueva.length() < 8 || !nueva.matches(".*[A-Za-z].*") || !nueva.matches(".*\\d.*"))
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres, con letras y números.");
        if (!nueva.equals(repetir)) throw new IllegalArgumentException("La nueva contraseña y su confirmación no coinciden.");
        String hash = jdbc.queryForObject("SELECT u.clave_hash FROM usuario u JOIN persona p ON p.id_persona=u.id_persona WHERE p.correo=?", String.class, correo);
        if (hash == null || !enc.matches(actual, hash)) throw new IllegalArgumentException("La contraseña actual no es correcta.");
        jdbc.update("UPDATE usuario u JOIN persona p ON p.id_persona=u.id_persona SET u.clave_hash=? WHERE p.correo=?", enc.encode(nueva), correo);
        bitacora(jdbc.queryForObject("SELECT id_persona FROM persona WHERE correo=?", Integer.class, correo), "Contraseña actualizada");
    }
}
