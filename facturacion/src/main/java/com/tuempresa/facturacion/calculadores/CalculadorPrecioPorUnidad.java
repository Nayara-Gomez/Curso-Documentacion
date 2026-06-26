package com.tuempresa.facturacion.calculadores; // En el paquete calculadores

import org.openxava.calculators.*;
import com.tuempresa.facturacion.modelo.*;
import lombok.*;

import static org.openxava.jpa.XPersistence.*; //Para usar getManager()

public class CalculadorPrecioPorUnidad implements ICalculator {

    @Getter @Setter
    int numeroProducto;

    @Override
    public Object calculate() throws Exception {
        Producto producto = getManager() // getManager() de XPersistence
                .find(Producto.class, numeroProducto); // Busca el producto
        return producto.getPrecio();    // Retorna su precio
    }

}