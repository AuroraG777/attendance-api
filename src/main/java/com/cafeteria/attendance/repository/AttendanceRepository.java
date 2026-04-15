package com.cafeteria.attendance.repository;

import com.cafeteria.attendance.entity.Attendance;
import com.cafeteria.attendance.entity.AttendanceType;
import com.cafeteria.attendance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {

    /**
     * Todas las asistencias de hoy para el panel de administración.
     * LEFT JOIN porque marcaciones por QR no tienen usuario en DB.
     */
    @Query("SELECT a FROM Attendance a LEFT JOIN FETCH a.user " +
           "WHERE a.recordedAt BETWEEN :start AND :end " +
           "ORDER BY a.recordedAt DESC")
    List<Attendance> findTodayAttendances(
            @Param("start") LocalDateTime start,
            @Param("end")   LocalDateTime end);

    /**
     * Última marcación de un usuario en el día actual.
     * Sirve para saber si el empleado ya marcó entrada o salida,
     * y evitar dobles marcaciones del mismo tipo.
     */
    @Query("SELECT a FROM Attendance a " +
           "WHERE a.user = :user " +
           "  AND a.recordedAt BETWEEN :start AND :end " +
           "ORDER BY a.recordedAt DESC")
    List<Attendance> findByUserAndDateRange(
            @Param("user")  User user,
            @Param("start") LocalDateTime start,
            @Param("end")   LocalDateTime end);

    /**
     * Marcaciones del día para un empleado por nombre libre (marcación rápida por QR).
     */
    @Query("SELECT a FROM Attendance a " +
           "WHERE a.employeeName = :name " +
           "  AND a.recordedAt BETWEEN :start AND :end " +
           "ORDER BY a.recordedAt DESC")
    List<Attendance> findByEmployeeNameAndDateRange(
            @Param("name")  String name,
            @Param("start") LocalDateTime start,
            @Param("end")   LocalDateTime end);

    /**
     * Busca la primera marcación CHECK_IN del día para un usuario.
     * Usada para calcular atrasos.
     */
    Optional<Attendance> findFirstByUserAndTypeAndRecordedAtBetweenOrderByRecordedAtAsc(
            User user,
            AttendanceType type,
            LocalDateTime start,
            LocalDateTime end);
}
