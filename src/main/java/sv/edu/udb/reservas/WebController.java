package sv.edu.udb.reservas;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class WebController {
    private final RestauranteService s;
    public WebController(RestauranteService s) { this.s = s; }

    /** Copia los filtros con valores por defecto para que las plantillas nunca lean claves ausentes. */
    private Map<String, String> filtros(Map<String, String> f) {
        var m = new LinkedHashMap<String, String>();
        for (String k : new String[]{"fecha", "hora", "personas", "zona"}) m.put(k, f.getOrDefault(k, ""));
        return m;
    }

    @GetMapping("/login") String login() { return "login"; }                        // CU01

    @GetMapping("/") String inicio(Model m) {
        m.addAttribute("reservas", s.reservasDelDia(LocalDate.now()));
        m.addAttribute("ocupacion", s.ocupacion());
        return "dashboard";
    }

    @GetMapping("/clientes") String clientes(@RequestParam(defaultValue = "") String q, Model m) {   // CU02
        m.addAttribute("clientes", s.clientes(q)); m.addAttribute("q", q); return "clientes";
    }
    @PostMapping("/clientes") String registrar(@RequestParam String nombre, @RequestParam String apellido, @RequestParam String telefono,
            @RequestParam(defaultValue = "") String correo, @RequestParam(defaultValue = "") String restricciones, RedirectAttributes ra) {
        try { s.registrarCliente(nombre, apellido, telefono, correo, restricciones); ra.addFlashAttribute("ok", "Cliente registrado."); }
        catch (IllegalArgumentException e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/clientes";
    }

    @GetMapping("/reservas/nueva") String nueva(@RequestParam Map<String, String> f, Model m) {        // CU03, CU04
        m.addAttribute("zonas", s.zonas()); m.addAttribute("clientes", s.clientes("")); m.addAttribute("f", filtros(f));
        if (f.containsKey("fecha")) {
            try { m.addAttribute("libres", s.mesasLibres(f)); } catch (IllegalArgumentException e) { m.addAttribute("error", e.getMessage()); }
        }
        return "reserva-nueva";
    }
    @PostMapping("/reservas/nueva") String crear(@RequestParam Map<String, String> f, Authentication auth, RedirectAttributes ra) {
        try { s.crearReserva(f, auth.getName()); ra.addFlashAttribute("ok", "Reserva registrada correctamente."); return "redirect:/reservas"; }
        catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            for (String k : new String[]{"fecha", "hora", "personas", "zona"}) ra.addAttribute(k, f.getOrDefault(k, ""));
            return "redirect:/reservas/nueva";
        }
    }

    @GetMapping("/reservas") String reservas(@RequestParam(required = false) String fecha, Model m) {
        LocalDate d; try { d = fecha == null || fecha.isBlank() ? LocalDate.now() : LocalDate.parse(fecha); } catch (Exception e) { d = LocalDate.now(); }
        m.addAttribute("reservas", s.reservasDelDia(d)); m.addAttribute("fecha", d); return "reservas";
    }
    @PostMapping("/reservas/{id}/{accion}") String accion(@PathVariable int id, @PathVariable String accion, Authentication auth, RedirectAttributes ra) {   // CU06, CU08
        try { s.cambiarEstado(id, accion, auth.getName()); ra.addFlashAttribute("ok", accion.equals("cancelar") ? "Reserva cancelada." : "Llegada registrada; mesa ocupada."); }
        catch (IllegalArgumentException e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/reservas";
    }

    @GetMapping("/mesas") String mesas(Model m) { m.addAttribute("mesas", s.mesas()); return "mesas"; }      // CU09
    @PostMapping("/mesas/estado") String estado(@RequestParam int idMesa, @RequestParam String estado, Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));
        if (estado.equals("Mantenimiento") && !admin) throw new AccessDeniedException("Solo el administrador");
        s.estadoMesa(idMesa, estado); return "redirect:/mesas";
    }

    // ---- CU05, CU07, CU13, CU15 ----
    @GetMapping("/reservas/{id}/editar") String editar(@PathVariable int id, @RequestParam Map<String, String> f, Model m) {
        try { m.addAttribute("r", s.reserva(id)); } catch (IllegalArgumentException e) { return "redirect:/reservas"; }
        m.addAttribute("f", filtros(f));
        if (f.containsKey("fecha")) { try { m.addAttribute("libres", s.mesasParaEditar(id, f)); } catch (IllegalArgumentException e) { m.addAttribute("error", e.getMessage()); } }
        return "reserva-editar";
    }
    @PostMapping("/reservas/{id}/editar") String guardar(@PathVariable int id, @RequestParam Map<String, String> f, Authentication auth, RedirectAttributes ra) {
        try { s.modificarReserva(id, f, auth.getName()); ra.addFlashAttribute("ok", "Reserva modificada correctamente."); return "redirect:/reservas"; }
        catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            for (String k : new String[]{"fecha", "hora", "personas", "zona"}) ra.addAttribute(k, f.getOrDefault(k, ""));
            return "redirect:/reservas/" + id + "/editar";
        }
    }
    @GetMapping("/confirmar/{token}") String confirmar(@PathVariable String token, Model m) {
        m.addAttribute("token", token);
        try { m.addAttribute("r", s.reservaPorToken(token)); } catch (IllegalArgumentException e) { m.addAttribute("error", e.getMessage()); }
        return "confirmar";
    }
    @PostMapping("/confirmar/{token}") String responder(@PathVariable String token, @RequestParam String respuesta, RedirectAttributes ra) {
        try { s.responderAsistencia(token, respuesta); ra.addFlashAttribute("ok", respuesta.equals("confirmo") ? "¡Gracias! Su asistencia quedó confirmada." : "Su reserva fue cancelada. ¡Gracias por avisar!"); }
        catch (IllegalArgumentException e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/confirmar/" + token;
    }
    @GetMapping("/notificaciones") String notificaciones(Model m) { m.addAttribute("notificaciones", s.notificaciones()); return "notificaciones"; }
    @PostMapping("/notificaciones/recordatorios") String recordatorios(RedirectAttributes ra) { ra.addFlashAttribute("ok", s.enviarRecordatorios() + " recordatorio(s) enviado(s)."); return "redirect:/notificaciones"; }
    @GetMapping("/espera") String espera(@RequestParam Map<String, String> f, Model m) {
        m.addAttribute("espera", s.listaEspera()); m.addAttribute("clientes", s.clientes("")); m.addAttribute("f", filtros(f)); return "espera";
    }
    @PostMapping("/espera") String agregarEspera(@RequestParam Map<String, String> f, RedirectAttributes ra) {
        try { s.agregarEspera(f); ra.addFlashAttribute("ok", "Cliente agregado a la lista de espera."); } catch (IllegalArgumentException e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/espera";
    }
    @PostMapping("/espera/{id}/cerrar") String cerrarEspera(@PathVariable int id) { s.cerrarEspera(id); return "redirect:/espera"; }

    // ---- CU16 Perfil de usuario (P03) ----
    @GetMapping("/perfil") String perfil(Authentication auth, Model m) {
        m.addAttribute("u", s.perfil(auth.getName()));
        return "perfil";
    }
    @PostMapping("/perfil/clave") String cambiarClave(Authentication auth, @RequestParam String actual,
            @RequestParam String nueva, @RequestParam String repetir, RedirectAttributes ra) {
        try { s.cambiarClave(auth.getName(), actual, nueva, repetir); ra.addFlashAttribute("ok", "Contraseña actualizada correctamente."); }
        catch (IllegalArgumentException e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/perfil";
    }
}
