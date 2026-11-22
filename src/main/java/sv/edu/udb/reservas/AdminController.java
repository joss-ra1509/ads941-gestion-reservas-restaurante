package sv.edu.udb.reservas;

import java.time.LocalDate;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdminService a; private final RestauranteService s;
    public AdminController(AdminService a, RestauranteService s) { this.a = a; this.s = s; }

    private String ejecutar(Runnable r, String ok, RedirectAttributes ra, String destino) {
        try { r.run(); ra.addFlashAttribute("ok", ok); } catch (IllegalArgumentException e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:" + destino;
    }

    @GetMapping("/mesas") String mesas(Model m) { m.addAttribute("mesas", s.mesas()); m.addAttribute("zonas", s.zonas()); return "admin-mesas"; }                  // CU10
    @PostMapping("/zonas") String zona(@RequestParam String nombre, RedirectAttributes ra) { return ejecutar(() -> a.agregarZona(nombre), "Zona agregada.", ra, "/admin/mesas"); }
    @PostMapping("/mesas") String mesa(@RequestParam int numero, @RequestParam int capacidad, @RequestParam int idZona, RedirectAttributes ra) {
        return ejecutar(() -> a.agregarMesa(numero, capacidad, idZona), "Mesa agregada.", ra, "/admin/mesas");
    }
    @PostMapping("/mesas/{id}") String editar(@PathVariable int id, @RequestParam int capacidad, @RequestParam int idZona, RedirectAttributes ra) {
        return ejecutar(() -> a.editarMesa(id, capacidad, idZona), "Mesa actualizada.", ra, "/admin/mesas");
    }

    @GetMapping("/usuarios") String usuarios(Model m) { m.addAttribute("usuarios", a.usuarios()); m.addAttribute("roles", a.roles()); return "admin-usuarios"; }   // CU11
    @PostMapping("/usuarios") String crear(@RequestParam String nombre, @RequestParam String apellido, @RequestParam String telefono, @RequestParam String correo,
            @RequestParam int idRol, @RequestParam String clave, RedirectAttributes ra) {
        return ejecutar(() -> a.crearUsuario(nombre, apellido, telefono, correo, idRol, clave), "Usuario creado.", ra, "/admin/usuarios");
    }
    @PostMapping("/usuarios/{id}/estado") String estado(@PathVariable int id, RedirectAttributes ra) { return ejecutar(() -> a.alternarUsuario(id), "Estado actualizado.", ra, "/admin/usuarios"); }

    private LocalDate fecha(String t, LocalDate def) { try { return t == null || t.isBlank() ? def : LocalDate.parse(t); } catch (Exception e) { return def; } }

    @GetMapping("/reportes") String reportes(@RequestParam(required = false) String desde, @RequestParam(required = false) String hasta, Model m) {              // CU12
        var d = fecha(desde, LocalDate.now().minusDays(30)); var h = fecha(hasta, LocalDate.now().plusDays(7));
        m.addAttribute("r", a.reporte(d, h)); m.addAttribute("desde", d); m.addAttribute("hasta", h); return "admin-reportes";
    }
    @GetMapping("/reportes.csv") ResponseEntity<String> csv(@RequestParam(required = false) String desde, @RequestParam(required = false) String hasta) {
        var d = fecha(desde, LocalDate.now().minusDays(30)); var h = fecha(hasta, LocalDate.now().plusDays(7));
        return ResponseEntity.ok().header("Content-Disposition", "attachment; filename=reservas.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8")).body("\uFEFF" + a.csv(d, h));
    }
}
