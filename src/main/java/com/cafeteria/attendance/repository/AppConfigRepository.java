package com.cafeteria.attendance.repository;

import com.cafeteria.attendance.entity.AppConfig;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppConfigRepository extends JpaRepository<AppConfig, String> {
    // findById(key) viene gratis de JpaRepository
    // la clave primaria es el String "key"
}
