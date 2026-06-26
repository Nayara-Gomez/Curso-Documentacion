package com.tuempresa.facturacion.modelo;

import javax.persistence.*;
import lombok.*;
import org.openxava.annotations.Depends;
import org.openxava.annotations.Stereotype;

import java.math.BigDecimal;

@Embeddable @Getter @Setter
public class Detalle {

    int cantidad;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    Producto producto;

    @Stereotype("DINERO")
    @Depends("producto.numero, cantidad") // Cuando usuario cambie producto o cantidad
    public BigDecimal getImporte() { // esta propiedad se recalculará y se redibujará
        if (producto == null || producto.getPrecio() == null) return BigDecimal.ZERO;
        return new BigDecimal(cantidad).multiply(producto.getPrecio());
    }

}
