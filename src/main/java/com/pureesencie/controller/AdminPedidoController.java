package com.pureesencie.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.pureesencie.exception.OperacionNoPermitidaException;
import com.pureesencie.model.EstadoPedido;
import com.pureesencie.model.Pedido;
import com.pureesencie.service.AlmacenamientoComprobantesService;
import com.pureesencie.service.AvisosPedidoService;
import com.pureesencie.service.PedidoService;

@Controller
@RequestMapping("/admin/pedidos")
public class AdminPedidoController {
    private final PedidoService pedidoService;
    private final AvisosPedidoService avisosPedido;
    private final AlmacenamientoComprobantesService comprobantes;

    public AdminPedidoController(PedidoService pedidoService,
            AvisosPedidoService avisosPedido,
            AlmacenamientoComprobantesService comprobantes) {
        this.pedidoService = pedidoService;
        this.avisosPedido = avisosPedido;
        this.comprobantes = comprobantes;
    }

    @ModelAttribute("estados")
    public EstadoPedido[] estados() {
        return EstadoPedido.values();
    }

    @GetMapping
    public String listar(@RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false) String q,
            Model model) {
        model.addAttribute("pedidos", pedidoService.buscar(estado, q));
        model.addAttribute("estadoFiltro", estado);
        model.addAttribute("q", q);
        return "admin/pedidos/lista";
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("pedido", pedidoService.buscarPorId(id));
        return "admin/pedidos/detalle";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
            @RequestParam EstadoPedido estado,
            RedirectAttributes redirect) {
        try {
            EstadoPedido anterior = pedidoService.buscarPorId(id).getEstado();
            Pedido pedido = pedidoService.cambiarEstado(id, estado);
            avisosPedido.estadoCambiado(pedido, anterior);
            redirect.addFlashAttribute("exito", "Pedido #" + id + " → " + estado.getEtiqueta());
        } catch (OperacionNoPermitidaException e) {
            redirect.addFlashAttribute("errorEliminar", e.getMessage());
        }
        return "redirect:/admin/pedidos/" + id;
    }

    @GetMapping("/{id}/comprobante")
    public ResponseEntity<Resource> comprobante(@PathVariable Long id) {
        Pedido pedido = pedidoService.buscarPorId(id);
        if (pedido.getComprobante() == null) {
            return ResponseEntity.notFound().build();
        }
        Path ruta = comprobantes.ruta(pedido.getComprobante());
        if (!Files.exists(ruta)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(comprobantes.tipo(pedido.getComprobante())))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + ruta.getFileName() + "\"")
                .body(new FileSystemResource(ruta));
    }
}
