package com.pureesencie.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.pureesencie.model.Pedido;
import com.pureesencie.repository.BancoPagoRepository;
import com.pureesencie.repository.CuentaBancariaRepository;
import com.pureesencie.service.PedidoService;

@Controller
public class PedidoController {

    private final PedidoService pedidoService;
    private final CuentaBancariaRepository cuentaBancariaRepository;
    private final BancoPagoRepository bancoPagoRepository;

    public PedidoController(PedidoService pedidoService,
            CuentaBancariaRepository cuentaBancariaRepository,
            BancoPagoRepository bancoPagoRepository) {
        this.pedidoService = pedidoService;
        this.cuentaBancariaRepository = cuentaBancariaRepository;
        this.bancoPagoRepository = bancoPagoRepository;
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
}