package com.tuempresa.facturacion.modelo;

import javax.persistence.*;
import lombok.*;
import org.openxava.annotations.ReferenceView;
import org.openxava.annotations.View;

@Entity @Getter @Setter

@View( extendsView="super.DEFAULT", // La vista por defecto
        members="factura { factura } "
)
@View( name="SinClienteNiFactura", // Una vista llamada SinClienteNiFactura
        members=                       // que no incluye cliente ni factura
                "anyo, numero, fecha;" +   // Ideal para ser usada desde Factura
                        "detalles;" +
                        "observaciones"
)
public class Pedido extends DocumentoComercial {

    @ManyToOne
    @ReferenceView("SinClienteNiPedidos") // Esta vista se usa para visualizar factura
    private Factura factura;

}
