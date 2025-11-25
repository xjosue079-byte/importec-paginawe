
package com.utp.jeyson.proyecto_universidad.Repository;

import com.utp.jeyson.proyecto_universidad.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Long> {
}

