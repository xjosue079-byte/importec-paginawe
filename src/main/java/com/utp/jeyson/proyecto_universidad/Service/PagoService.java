package com.utp.jeyson.proyecto_universidad.Service;

import com.utp.jeyson.proyecto_universidad.Repository.TarjetaRepository;
import com.utp.jeyson.proyecto_universidad.Tarjeta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PagoService {

    @Autowired
    private TarjetaRepository tarjetaRepository;

    public boolean procesarPago(String numero, String fecha, String cod, double montoTotal) {
        Optional<Tarjeta> tarjetaOpt = tarjetaRepository.findByNumeroAndFechaCaducidadAndCodSeguridad(numero, fecha, cod);
        
        if (tarjetaOpt.isPresent()) {
            Tarjeta tarjeta = tarjetaOpt.get();
            if (tarjeta.getSaldo() >= montoTotal) {
                tarjeta.setSaldo(tarjeta.getSaldo() - montoTotal);
                tarjetaRepository.save(tarjeta); // Actualiza saldo
                return true; // Pago aprobado
            }
        }
        return false; // Datos incorrectos o fondos insuficientes
    }
}



