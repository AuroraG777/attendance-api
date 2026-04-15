package com.cafeteria.attendance.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Rutas de páginas HTML (sin extensión en la URL).
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "forward:/index.html";
    }

    /** Página de marcación que se abre al escanear el QR. */
    @GetMapping("/registro")
    public String registro() {
        return "forward:/registro.html";
    }

    /** Pantalla fija del local para mostrar el QR en tablet. */
    @GetMapping("/qr-display")
    public String qrDisplay() {
        return "forward:/qr.html";
    }
}
