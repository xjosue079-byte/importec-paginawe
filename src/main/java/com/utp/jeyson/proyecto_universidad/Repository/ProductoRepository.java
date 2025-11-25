
package com.utp.jeyson.proyecto_universidad.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.utp.jeyson.proyecto_universidad.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
}

