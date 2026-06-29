package com.tuempresa.facturacion.modelo;

import javax.persistence.*;
import javax.validation.constraints.AssertTrue;

import com.tuempresa.facturacion.acciones.BuscarAlCambiarFactura;
import com.tuempresa.facturacion.acciones.MostrarOcultarCrearFactura;
import lombok.*;
import org.apache.commons.beanutils.BeanUtils;
import org.openxava.annotations.*;
import org.openxava.jpa.XPersistence;
import org.openxava.util.SystemException;
import org.openxava.util.XavaResources;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;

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
    @ReferenceView("SinClienteNiPedidos")
    @OnChange(MostrarOcultarCrearFactura.class)
    @SearchAction("Pedido.buscarFactura") // Define nuestra acción para buscar facturas
    @OnChangeSearch(BuscarAlCambiarFactura.class)
    Factura factura;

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
    @OnChange(MostrarOcultarCrearFactura.class)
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

    public void crearFactura()
            throws CrearFacturaException // Una excepción de aplicación (1)
    {
        if (this.factura != null) { // Si ya tiene una factura no podemos crearla
            throw new CrearFacturaException(
                    "pedido_ya_tiene_factura"); // Admite un id de 18n como argumento
        }
        if (!isEntregado()) { // Si el pedido no está entregado no podemos crear la factura
            throw new CrearFacturaException("pedido_no_entregado");
        }
        try {
            Factura factura = new Factura();
            BeanUtils.copyProperties(factura, this);
            factura.setOid(null);
            factura.setFecha(LocalDate.now());
            factura.setDetalles(new ArrayList<>(getDetalles()));
            XPersistence.getManager().persist(factura);
            this.factura = factura;
        }
        catch (Exception ex) { // Cualquier excepción inesperada (2)
            throw new SystemException( // Se lanza una excepción runtime (3)
                    "imposible_crear_factura", ex);
        }
    }

    public void copiarDetallesAFactura() {
        factura.getDetalles().addAll(getDetalles()); // Copia las líneas
        factura.setIva(factura.getIva().add(getIva())); // Acumula el IVA
        factura.setImporteTotal( // y el importe total
                factura.getImporteTotal().add(getImporteTotal()));
    }

    @AssertTrue(message="cliente_pedido_factura_coincidir")
    private boolean isClienteFacturaCoincide() {
        return factura == null || // factura es opcional
                factura.getCliente().getNumero() == getCliente().getNumero();
    }


}
