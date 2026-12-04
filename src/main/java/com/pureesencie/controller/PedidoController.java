package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pureesencie.exception.ComprobanteInvalidoException;
import com.pureesencie.exception.OperacionNoPermitidaException;
import com.pureesencie.model.Pedido;
import com.pureesencie.repository.BancoPagoRepository;
import com.pureesencie.repository.CuentaBancariaRepository;
import com.pureesencie.service.AlmacenamientoComprobantesService;
import com.pureesencie.service.AvisosPedidoService;
import com.pureesencie.service.PedidoService;

@Controller
public class PedidoController {

    private final PedidoService pedidoService;
    private final CuentaBancariaRepository cuentaBancariaRepository;
    private final BancoPagoRepository bancoPagoRepository;
    private final AvisosPedidoService avisosPedido;
    private final AlmacenamientoComprobantesService comprobantes;

    public PedidoController(PedidoService pedidoService,
            CuentaBancariaRepository cuentaBancariaRepository,
            BancoPagoRepository bancoPagoRepository,
            AvisosPedidoService avisosPedido,
            AlmacenamientoComprobantesService comprobantes) {
        this.pedidoService = pedidoService;
        this.cuentaBancariaRepository = cuentaBancariaRepository;
        this.bancoPagoRepository = bancoPagoRepository;
        this.avisosPedido = avisosPedido;
        this.comprobantes = comprobantes;
    }

    @GetMapping("/pedido/{codigo}")
    public String ver(@PathVariable String codigo, Model model) {
        Pedido pedido = pedidoService.buscarPorCodigo(codigo);
        model.addAttribute("pedido", pedido);

        if (pedido.esperaTransferencia()) {
            model.addAttribute("cuentas", cuentaBancariaRepository.findByActivaTrueOrderByBancoAsc());
            model.addAttribute("bancos", bancoPagoRepository.findByActivoTrueOrderByNombreAsc());
        }
        return "pedido";
    }

    @PostMapping("/pedido/{codigo}/comprobante")
    public String subirComprobante(@PathVariable String codigo,
            @RequestParam("comprobante") MultipartFile archivo,
            RedirectAttributes redirect) {
        try {
            Pedido pedido = pedidoService.informarPago(codigo, archivo);
            avisosPedido.comprobanteRecibido(pedido, comprobantes.ruta(pedido.getComprobante()));
            redirect.addFlashAttribute("comprobanteRecibido", true);
        } catch (ComprobanteInvalidoException | OperacionNoPermitidaException e) {
            redirect.addFlashAttribute("errorComprobante", e.getMessage());
        }
        return "redirect:/pedido/" + codigo;
    }
}