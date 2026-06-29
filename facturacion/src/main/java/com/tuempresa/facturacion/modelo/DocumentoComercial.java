package com.tuempresa.facturacion.modelo;

import java.math.BigDecimal;
import java.time.*;
import java.util.Collection;
import javax.persistence.*;
import javax.validation.constraints.Digits;

import com.tuempresa.facturacion.calculadores.CalculadorPorcentajeIVA;
import org.openxava.annotations.*;
import org.openxava.calculators.*;
import lombok.*;
import org.openxava.jpa.XPersistence;

@Entity @Getter @Setter
@View(members=
        "anyo, numero, fecha," + // Los miembros para la cabecera en una línea
                "datos {" + // Una pestaña 'datos' para los datos principales del documento
                "cliente;" +
                "detalles;" +
                "observaciones" +
                "}"
)

abstract public class DocumentoComercial extends Eliminable {


    @SearchKey // Añade esta anotación aquí
    @Column(length=4)
    @DefaultValueCalculator(CurrentYearCalculator.class)
    int anyo;

    @SearchKey // Añade esta anotación aquí
    @Column(length=6)
    //@DefaultValueCalculator(value= CalculadorSiguienteNumeroParaAnyo.class,
     //       properties=@PropertyValue(name="anyo") // Para inyectar el valor de anyo de Factura
            // en el calculador antes de llamar a calculate()
    //)
    @ReadOnly
    int numero;

    @Required
    @DefaultValueCalculator(CurrentLocalDateCalculator.class) // Fecha actual
    LocalDate fecha;

    @TextArea
    String observaciones;

    @ManyToOne(fetch=FetchType.LAZY, optional=false) // El cliente es obligatorio
    @ReferenceView("Simple") // La vista llamada 'Simple' se usará para visualizar esta referencia
    Cliente cliente;

    @ElementCollection
    @ListProperties(
            "producto.numero, producto.descripcion, cantidad, precioPorUnidad, " +
                    "importe+[" +
                    "documentoComercial.porcentajeIVA," +
                    "documentoComercial.iva," +
                    "documentoComercial.importeTotal" +
                    "]"
    )
    private Collection<Detalle> detalles;

    @DefaultValueCalculator(CalculadorPorcentajeIVA.class)
    @Digits(integer=2, fraction=0) // Para indicar su tamaño
    BigDecimal porcentajeIVA;

    @ReadOnly
    @Money
    @Calculation("sum(detalles.importe) * porcentajeIVA / 100")
    BigDecimal iva;

    @ReadOnly
    @Money
    @Calculation("sum(detalles.importe) + iva")
    BigDecimal importeTotal;


    @PrePersist // Ejecutado justo antes de grabar el objeto por primera vez
    private void calcularNumero() {
        Query query = XPersistence.getManager().createQuery(
                "select max(f.numero) from " +
                        getClass().getSimpleName() + // De esta forma es válido para Factura y Pedido
                        " f where f.anyo = :anyo");
        query.setParameter("anyo", anyo);
        Integer ultimoNumero = (Integer) query.getSingleResult();
        this.numero = ultimoNumero == null ? 1 : ultimoNumero + 1;
    }

    @org.hibernate.annotations.Formula("IMPORTETOTAL * 0.10") // El cálculo usando SQL
    @Setter(AccessLevel.NONE) // El setter no se genera, sólo necesitamos el getter
    @Money
    BigDecimal beneficioEstimado; // Un campo, como con una propiedad persistente

    public String toString() {
        return anyo + "/" + numero;
    }
}
