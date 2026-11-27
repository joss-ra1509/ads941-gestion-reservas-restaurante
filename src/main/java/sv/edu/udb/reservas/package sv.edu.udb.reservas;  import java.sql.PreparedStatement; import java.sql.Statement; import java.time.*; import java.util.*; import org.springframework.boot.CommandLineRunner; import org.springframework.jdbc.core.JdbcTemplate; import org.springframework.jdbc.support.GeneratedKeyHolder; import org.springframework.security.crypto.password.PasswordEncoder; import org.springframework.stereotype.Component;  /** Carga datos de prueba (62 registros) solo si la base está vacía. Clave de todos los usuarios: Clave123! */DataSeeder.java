package sv.edu.udb.reservas;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.*;
import java.util.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Carga datos de prueba (62 registros) solo si la base está vacía. Clave de todos los usuarios: Clave123! */
@Component
public class DataSeeder implements CommandLineRunner {
    private final JdbcTemplate j; private final PasswordEncoder enc;
    public DataSeeder(JdbcTemplate j, PasswordEncoder enc) { this.j = j; this.enc = enc; }

    private int persona(String n, String a, String tel, String correo) {
        var kh = new GeneratedKeyHolder();
        j.update(c -> { PreparedStatement ps = c.prepareStatement("INSERT INTO persona(nombre,apellido,telefono,correo) VALUES(?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, n); ps.setString(2, a); ps.setString(3, tel); ps.setString(4, correo); return ps; }, kh);
        return kh.getKey().intValue();
    }

    @Override public void run(String... args) {
        if (j.queryForObject("SELECT COUNT(*) FROM rol", Integer.class) > 0) return;
        Random rnd = new Random(7);
        for (String r : List.of("Administrador", "Recepcionista", "Mesero")) j.update("INSERT INTO rol(nombre_rol) VALUES(?)", r);
        for (String z : List.of("Terraza", "Interior", "Sal\u00f3n privado")) j.update("INSERT INTO zona(nombre_zona) VALUES(?)", z);
        int[] caps = {2, 2, 2, 4, 4, 4, 4, 4, 6, 6, 6, 8, 8, 10, 12};
        for (int i = 0; i < caps.length; i++)
            j.update("INSERT INTO mesa(numero,capacidad,id_zona,estado) VALUES(?,?,?,?)", i + 1, caps[i], i < 5 ? 1 : i < 12 ? 2 : 3, i == 14 ? "Mantenimiento" : "Disponible");
        String hash = enc.encode("Clave123!");
        String[][] us = {{"Ana", "Admin", "admin@rest.com", "1"}, {"Rosa", "Recepci\u00f3n", "recepcion@rest.com", "2"}, {"Mario", "Mesero", "mesero@rest.com", "3"}};
        int idRecep = 0;
        for (int i = 0; i < us.length; i++) {
            int id = persona(us[i][0], us[i][1], "7000000" + i, us[i][2]);
            j.update("INSERT INTO usuario(id_persona,id_rol,clave_hash) VALUES(?,?,?)", id, Integer.parseInt(us[i][3]), hash);
            if (i == 1) idRecep = id;
        }
        String[] nom = {"Carlos M\u00e9ndez", "Mar\u00eda L\u00f3pez", "Jos\u00e9 Hern\u00e1ndez", "Sof\u00eda Ram\u00edrez", "Luis Mart\u00ednez", "Karla Flores", "Diego Castillo", "Paola Guzm\u00e1n",
                        "Jorge Alvarado", "Daniela P\u00e9rez", "Miguel Rivas", "Fernanda Cruz", "Andr\u00e9s Molina", "Valeria Ortiz", "Ricardo Segura"};
        String[] rest = {null, null, "Alergia a mariscos", "Vegetariano", "Sin gluten"};
        List<Integer> clientes = new ArrayList<>();
        for (int i = 0; i < nom.length; i++) {
            String[] p = nom[i].split(" ");
            int id = persona(p[0], p[1], String.format("7%07d", 1000000 + rnd.nextInt(8000000)), "cliente" + (i + 1) + "@correo.com");
            j.update("INSERT INTO cliente(id_persona,fecha_registro,restricciones_alimentarias) VALUES(?,CURDATE(),?)", id, rest[rnd.nextInt(rest.length)]);
            clientes.add(id);
        }
        String[] horas = {"12:00", "13:30", "19:00", "20:30"}; Set<String> usados = new HashSet<>();
        for (int k = 0; k < 20; k++) {
            LocalDate d; LocalTime h; int mesa; String clave;
            do { d = LocalDate.now().plusDays(rnd.nextInt(8) - 2); h = LocalTime.parse(horas[rnd.nextInt(4)]); mesa = 1 + rnd.nextInt(14); clave = d + "" + h + mesa; } while (!usados.add(clave));
            String estado = d.isBefore(LocalDate.now()) ? "Cumplida" : k % 9 == 0 ? "Cancelada" : "Confirmada";
            var kh = new GeneratedKeyHolder(); final LocalDate fd = d; final LocalTime fh = h; final int pers = 1 + rnd.nextInt(caps[mesa - 1]); final int cli = clientes.get(rnd.nextInt(15)); final int ur = idRecep;
            j.update(c -> { PreparedStatement ps = c.prepareStatement("INSERT INTO reserva(id_cliente,id_usuario,fecha,hora_inicio,hora_fin,num_personas,estado) VALUES(?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, cli); ps.setInt(2, ur); ps.setObject(3, fd); ps.setObject(4, fh); ps.setObject(5, fh.plusMinutes(90)); ps.setInt(6, pers); ps.setString(7, estado); return ps; }, kh);
            j.update("INSERT INTO detalle_reserva(id_reserva,id_mesa) VALUES(?,?)", kh.getKey().intValue(), mesa);
        }
        j.update("INSERT INTO notificacion(id_reserva,tipo) SELECT id_reserva,'Comprobante' FROM reserva");
        for (int i = 0; i < 3; i++) j.update("INSERT INTO lista_espera(id_cliente,fecha,hora,num_personas) VALUES(?,?,?,?)", clientes.get(i), LocalDate.now().plusDays(1 + i), "19:00", 4);
    }
}
