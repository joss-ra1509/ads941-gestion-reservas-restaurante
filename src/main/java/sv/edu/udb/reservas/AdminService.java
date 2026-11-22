package sv.edu.udb.reservas;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CU10 administrar mesas y zonas, CU11 administrar usuarios, CU12 generar reportes (solo Administrador). */
@Service
public class AdminService {
    private final JdbcTemplate jdbc; private final PasswordEncoder enc;
    public AdminService(JdbcTemplate jdbc, PasswordEncoder enc) { this.jdbc = jdbc; this.enc = enc; }

    // ---- CU10 ----
    public void agregarZona(String nombre) {
        if (nombre.trim().length() < 3) throw new IllegalArgumentException("El nombre de la zona debe tener al menos 3 letras.");
        try { jdbc.update("INSERT INTO zona(nombre_zona) VALUES(?)", nombre.trim()); }
        catch (DuplicateKeyException e) { throw new IllegalArgumentException("Esa zona ya existe."); }
    }
    public void agregarMesa(int numero, int capacidad, int idZona) {
        if (numero < 1 || capacidad < 1 || capacidad > 30) throw new IllegalArgumentException("Número o capacidad no válidos (capacidad de 1 a 30).");
        try { jdbc.update("INSERT INTO mesa(numero,capacidad,id_zona) VALUES(?,?,?)", numero, capacidad, idZona); }
        catch (DuplicateKeyException e) { throw new IllegalArgumentException("Ya existe una mesa con ese número."); }
    }
    public void editarMesa(int id, int capacidad, int idZona) {
        if (capacidad < 1 || capacidad > 30) throw new IllegalArgumentException("Capacidad no válida (de 1 a 30).");
        jdbc.update("UPDATE mesa SET capacidad=?, id_zona=? WHERE id_mesa=?", capacidad, idZona, id);
    }

    // ---- CU11 ----
    public List<Map<String, Object>> usuarios() {
        return jdbc.queryForList("""
            SELECT p.id_persona AS id, CONCAT(p.nombre,' ',p.apellido) AS nombre, p.correo, r.nombre_rol AS rol, u.estado
            FROM usuario u JOIN persona p ON p.id_persona=u.id_persona JOIN rol r ON r.id_rol=u.id_rol ORDER BY p.nombre""");
    }
    public List<Map<String, Object>> roles() { return jdbc.queryForList("SELECT id_rol AS id, nombre_rol AS nombre FROM rol"); }

    @Transactional
    public void crearUsuario(String nombre, String apellido, String telefono, String correo, int idRol, String clave) {
        if (nombre.trim().length() < 2 || apellido.trim().length() < 2 || !telefono.matches("\\d{8}") || !correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new IllegalArgumentException("Revise los datos: nombre, apellido, teléfono de 8 dígitos y correo válido.");
        if (clave.length() < 8 || !clave.matches(".*\\d.*") || !clave.matches(".*[A-Za-z].*"))
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres, con letras y números.");
        Integer existe = jdbc.queryForObject("SELECT COUNT(*) FROM persona WHERE correo=?", Integer.class, correo.trim().toLowerCase());
        if (existe != null && existe > 0) throw new IllegalArgumentException("Ya existe una persona registrada con ese correo.");
        var kh = new GeneratedKeyHolder();
        jdbc.update(c -> {
            PreparedStatement ps = c.prepareStatement("INSERT INTO persona(nombre,apellido,telefono,correo) VALUES(?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nombre.trim()); ps.setString(2, apellido.trim()); ps.setString(3, telefono); ps.setString(4, correo.trim().toLowerCase()); return ps;
        }, kh);
        jdbc.update("INSERT INTO usuario(id_persona,id_rol,clave_hash) VALUES(?,?,?)", kh.getKey().intValue(), idRol, enc.encode(clave));
    }

    @Transactional
    public void alternarUsuario(int id) {
        var l = jdbc.queryForList("SELECT u.estado, r.nombre_rol AS rol FROM usuario u JOIN rol r ON r.id_rol=u.id_rol WHERE u.id_persona=?", id);
        if (l.isEmpty()) throw new IllegalArgumentException("El usuario no existe.");
        boolean activo = "Activo".equals(l.get(0).get("estado"));
        if (activo && "Administrador".equals(l.get(0).get("rol"))) {
            Integer admins = jdbc.queryForObject("SELECT COUNT(*) FROM usuario u JOIN rol r ON r.id_rol=u.id_rol WHERE r.nombre_rol='Administrador' AND u.estado='Activo'", Integer.class);
            if (admins != null && admins <= 1) throw new IllegalArgumentException("No se puede desactivar al último administrador.");
        }
        jdbc.update("UPDATE usuario SET estado=? WHERE id_persona=?", activo ? "Inactivo" : "Activo", id);
    }

    // ---- CU12 ----
    public Map<String, Object> reporte(LocalDate d, LocalDate h) {
        var m = new LinkedHashMap<String, Object>();
        m.put("porEstado", jdbc.queryForList("SELECT estado, COUNT(*) AS total FROM reserva WHERE fecha BETWEEN ? AND ? GROUP BY estado ORDER BY total DESC", d, h));
        m.put("porDia", jdbc.queryForList("SELECT fecha AS dia, COUNT(*) AS total, SUM(num_personas) AS personas FROM reserva WHERE fecha BETWEEN ? AND ? AND estado<>'Cancelada' GROUP BY fecha ORDER BY fecha", d, h));
        m.put("porHora", jdbc.queryForList("SELECT TIME_FORMAT(hora_inicio,'%H:%i') AS hora, COUNT(*) AS total FROM reserva WHERE fecha BETWEEN ? AND ? AND estado<>'Cancelada' GROUP BY hora_inicio ORDER BY total DESC", d, h));
        m.put("frecuentes", jdbc.queryForList("""
            SELECT CONCAT(p.nombre,' ',p.apellido) AS cliente, COUNT(*) AS visitas FROM reserva r JOIN persona p ON p.id_persona=r.id_cliente
            WHERE r.fecha BETWEEN ? AND ? AND r.estado IN ('Cumplida','Confirmada','Modificada') GROUP BY r.id_cliente, p.nombre, p.apellido ORDER BY visitas DESC LIMIT 5""", d, h));
        return m;
    }

    /** Exporta las reservas del rango en CSV (se abre en Excel). */
    public String csv(LocalDate d, LocalDate h) {
        var sb = new StringBuilder("id,fecha,hora,cliente,personas,estado\n");
        for (var r : jdbc.queryForList("""
                SELECT r.id_reserva, r.fecha, TIME_FORMAT(r.hora_inicio,'%H:%i') AS hora, CONCAT(p.nombre,' ',p.apellido) AS cliente, r.num_personas, r.estado
                FROM reserva r JOIN persona p ON p.id_persona=r.id_cliente WHERE r.fecha BETWEEN ? AND ? ORDER BY r.fecha, r.hora_inicio""", d, h)) {
            var celdas = new ArrayList<String>();
            for (Object v : r.values()) { String t = String.valueOf(v); if (t.matches("^[=+\\-@].*")) t = "'" + t; celdas.add("\"" + t.replace("\"", "\"\"") + "\""); }
            sb.append(String.join(",", celdas)).append("\n");
        }
        return sb.toString();
    }
}
