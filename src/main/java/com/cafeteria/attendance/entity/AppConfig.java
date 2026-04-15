package com.cafeteria.attendance.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Configuración del sistema guardada en base de datos.
 * Permite cambiar parámetros (radio, coordenadas del local)
 * sin necesidad de modificar código ni redesplegar.
 *
 * Ejemplos de claves:
 *   "location_lat"     → "-33.437208"
 *   "location_lng"     → "-70.650450"
 *   "allowed_radius_m" → "100"
 */
@Entity
@Table(name = "app_config")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppConfig {

    /** Clave única. Ejemplos: "location_lat", "allowed_radius_m". */
    @Id
    @Column(length = 50)
    private String key;

    @Column(nullable = false)
    private String value;

    @Column
    private String description;
}
