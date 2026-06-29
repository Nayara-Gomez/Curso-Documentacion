package com.tuempresa.facturacion.modelo;

import java.util.*;
import javax.persistence.*;
import lombok.*;
import org.openxava.annotations.CollectionView;
import org.openxava.annotations.Hidden;
import org.openxava.annotations.Tab;
import org.openxava.annotations.View;

@Entity @Getter @Setter

@View( extendsView="super.DEFAULT", // La vista por defecto
        members="pedidos { pedidos } "
)
@View( name="SinClienteNiPedidos", // Una vista llamada SinClienteNiPedidos
        members=                       // que no incluye cliente ni pedidos
                "anyo, numero, fecha;" +   // Ideal para usarse desde Pedido
                        "detalles;" +
                        "observaciones"
)

@Tab(baseCondition = "${eliminado} = false") // Tab sin nombre, es el de por defecto
@Tab(name="Eliminado", baseCondition = "${eliminado} = true") // Tab con nombre
public class Factura extends DocumentoComercial {

    @OneToMany(mappedBy="factura")
    @CollectionView("SinClienteNiFactura") // Esta vista se usa para visualizar pedidos
    private Collection<Pedido> pedidos;

    //@Hidden // No se mostrará por defecto en las vistas y los tabs
    //@Column(columnDefinition="BOOLEAN DEFAULT FALSE") // Para llenar con falses en lugar de con nulos
    //boolean eliminado;



    public static Factura crearDesdePedidos(Collection<Pedido> pedidos)
            throws CrearFacturaException
    {
        Factura factura = null;
        for (Pedido pedido: pedidos) {
            if (factura == null) { // El primero pedido
                pedido.crearFactura(); // Reutilizamos la lógica para crear una
                // factura desde un pedido
                factura = pedido.getFactura(); // y usamos la factura creada
            }
            else { // Para el resto de los pedidos la factura ya está creada
                pedido.setFactura(factura); // Asigna la factura
                pedido.copiarDetallesAFactura(); // Un método de Pedido para copiar las lineas
            }
        }
        if (factura == null) { // Si no hay pedidos
            throw new CrearFacturaException("pedidos_no_especificados");
        }
        return factura;
    }
}
