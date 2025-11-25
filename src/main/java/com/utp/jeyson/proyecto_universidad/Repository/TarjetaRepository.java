package com.utp.jeyson.proyecto_universidad.Repository;

import com.utp.jeyson.proyecto_universidad.Tarjeta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TarjetaRepository extends JpaRepository<Tarjeta, Integer> {
    Optional<Tarjeta> findByNumeroAndFechaCaducidadAndCodSeguridad(String numero, String fecha, String codSeguridad);
}
