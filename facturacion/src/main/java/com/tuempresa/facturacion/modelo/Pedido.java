package com.tuempresa.facturacion.modelo;

import javax.persistence.*;
import lombok.*;
import org.openxava.annotations.*;

import java.time.DayOfWeek;

@Entity @Getter @Setter

@View(extendsView="super.DEFAULT",
        members=
                "diasEntregaEstimados, entregado, " + // Añade entregado
                        "factura { factura }"
)
@View( name="SinClienteNiFactura", // Una vista llamada SinClienteNiFactura
        members=                       // que no incluye cliente ni factura
                "anyo, numero, fecha;" +   // Ideal para ser usada desde Factura
                        "detalles;" +
                        "observaciones"
)


@EntityValidator(
        value=com.tuempresa.facturacion.validadores.ValidadorEntregadoParaEstarEnFactura.class, // Clase con la lógica de validación
        properties= {
                @PropertyValue(name="anyo"), // El contenido de estas propiedades
                @PropertyValue(name="numero"), // se mueve desde la entidad 'Pedido'
                @PropertyValue(name="factura"), // al validador antes de
                @PropertyValue(name="entregado") // ejecutar la validación
        })

public class Pedido extends DocumentoComercial {

    @ManyToOne
    @ReferenceView("SinClienteNiPedidos") // Esta vista se usa para visualizar factura
    private Factura factura;

    @Depends("fecha")
    public int getDiasEntregaEstimados() {
        if (getFecha().getDayOfYear() < 15) {
            return 20 - getFecha().getDayOfYear();
        }
        if (getFecha().getDayOfWeek() == DayOfWeek.SUNDAY) return 2;
        if (getFecha().getDayOfWeek() == DayOfWeek.SATURDAY) return 3;
        return 1;
    }
    @Column(columnDefinition="INTEGER DEFAULT 1")
    int diasEntrega;

    @PrePersist @PreUpdate
    private void recalcularDiasEntrega() {
        setDiasEntrega(getDiasEntregaEstimados());
    }

    @Column(columnDefinition="BOOLEAN DEFAULT FALSE")
    boolean entregado;
}
