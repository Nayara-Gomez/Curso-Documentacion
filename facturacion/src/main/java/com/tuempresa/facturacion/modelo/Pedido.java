package com.tuempresa.facturacion.modelo;

import javax.persistence.*;
import javax.validation.constraints.AssertTrue;

import lombok.*;
import org.openxava.annotations.*;
import org.openxava.util.XavaResources;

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

//@RemoveValidator(com.tuempresa.facturacion.validadores.ValidadorBorrarPedido.class)


@Tab(baseCondition = "${eliminado} = false")
@Tab(name="Eliminado", baseCondition = "${eliminado} = true")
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


    /*Validación con metodo de retrollamada
    @PrePersist @PreUpdate // Antes de crear o modificar
    private void validar() throws Exception {
        if (factura != null && !isEntregado()) { // La lógica de validación
            // La excepción de validación del entorno Bean Validation
            throw new javax.validation.ValidationException(
                    XavaResources.getString( // Para leer un mensaje i18n
                            "pedido_debe_estar_entregado",
                            getAnyo(),
                            getNumero())
            );
        }
    }*/


    /*Validación con setter
    public void setFactura(Factura factura) {
        if (factura != null && !isEntregado()) { // La lógica de validación
            // La excepción de validación del entorno Bean Validation
            throw new javax.validation.ValidationException(
                    XavaResources.getString( // Para leer un mensaje i18n
                            "pedido_debe_estar_entregado",
                            getAnyo(),
                            getNumero())
            );
        }
        this.factura = factura; // La asignación típica del setter
    }*/


    @AssertTrue(  // Antes de grabar confirma que el método devuelve true, si no lanza una excepción
            message="pedido_debe_estar_entregado" // Mensaje de error en caso retorne false
    )
    private boolean isEntregadoParaEstarEnFactura() { // ...
        return factura == null || isEntregado(); // La lógica de validación
    }

    @PreRemove
    private void validarPreBorrar() {
        if (factura != null) { // La lógica de validación
            throw new javax.validation.ValidationException( // Lanza una excepción runtime
                    XavaResources.getString( // Para obtener un mensaje de texto
                            "no_puede_borrar_pedido_con_factura"));
        }
    }

    public void setEliminado(boolean eliminado) {
        if (eliminado) validarPreBorrar(); // Llamamos a la validación explícitamente
        super.setEliminado(eliminado);
    }
}
