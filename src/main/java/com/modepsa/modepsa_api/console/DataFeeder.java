package com.modepsa.modepsa_api.console;

import java.math.BigDecimal;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.modepsa.modepsa_api.models.Articulo;
import com.modepsa.modepsa_api.models.Cliente;
import com.modepsa.modepsa_api.models.Estado;
import com.modepsa.modepsa_api.models.Inventario;
import com.modepsa.modepsa_api.models.Rol;
import com.modepsa.modepsa_api.models.TipoDocumento;
import com.modepsa.modepsa_api.models.Transporte;
import com.modepsa.modepsa_api.models.Usuario;
import com.modepsa.modepsa_api.models.enums.TipoArticulo;
import com.modepsa.modepsa_api.models.enums.TipoMovimientoInventario;
import com.modepsa.modepsa_api.repository.ArticuloRepository;
import com.modepsa.modepsa_api.repository.ClienteRepository;
import com.modepsa.modepsa_api.repository.InventarioRepository;
import com.modepsa.modepsa_api.repository.TransporteRepository;
import com.modepsa.modepsa_api.repository.UsuarioRepository;
import com.modepsa.modepsa_api.services.InventarioService;

@Component
@Order(2)
public class DataFeeder implements CommandLineRunner {
    private final ClienteRepository clienteRepository;
    private final ArticuloRepository articuloRepository;
    private final TransporteRepository transporteRepository;
    private final InventarioRepository inventarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final InventarioService inventarioService;
    private final boolean datosPrueba;

    public DataFeeder(ClienteRepository clienteRepository, ArticuloRepository articuloRepository,
            TransporteRepository transporteRepository, InventarioRepository inventarioRepository,
            UsuarioRepository usuarioRepository, InventarioService inventarioService,
            @Value("${modepsa.datos-prueba:false}") boolean datosPrueba) {
        this.clienteRepository = clienteRepository;
        this.articuloRepository = articuloRepository;
        this.transporteRepository = transporteRepository;
        this.inventarioRepository = inventarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.inventarioService = inventarioService;
        this.datosPrueba = datosPrueba;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (!datosPrueba) {
            return;
        }
        System.out.println("###### Inicia la carga de datos de prueba");

        if (clienteRepository.count() == 0) {
            clienteRepository.save(new Cliente(TipoDocumento.RUC, "20547896321", null, null,
                    "Constructora Andina del Perú S.A.C.", null, null, "Av. Argentina 2450, Callao", Estado.ACTIVO));
            clienteRepository.save(new Cliente(TipoDocumento.DNI, "45891236", "Carlos Alberto", "Quispe Mamani",
                    null, null, "987654321", "Av. Los Incas 420, Lima", Estado.ACTIVO));
        }

        if (articuloRepository.count() == 0) {
            articuloRepository.save(producto("PER-001", "Perno hexagonal 1/2\" x 2\" galvanizado", "45.50"));
            articuloRepository.save(producto("TUE-001", "Tuerca hexagonal 1/2\" galvanizada", "18.90"));
            articuloRepository.save(producto("ARA-001", "Arandela plana 1/2\" zincada", "9.50"));
            articuloRepository.save(producto("PER-002", "Perno coche 3/8\" x 3\" zincado", "38.00"));
        }

        if (transporteRepository.count() == 0) {
            transporteRepository.save(transporte("BXK-482", "Furgoneta"));
            transporteRepository.save(transporte("ERT-153", "Camión"));
        }

        // El stock inicial necesita un responsable: el administrador inicial
        Usuario admin = usuarioRepository.findAll().stream()
                .filter(usuario -> usuario.getRol() == Rol.ADMINISTRADOR && usuario.getSucursal() != null)
                .findFirst().orElse(null);
        if (inventarioRepository.count() == 0 && admin != null) {
            Map<String, Articulo> articulos = articuloRepository.findAll().stream()
                    .collect(Collectors.toMap(Articulo::getCodigo, Function.identity()));
            inventario(articulos.get("PER-001"), 50, 10, admin);
            inventario(articulos.get("TUE-001"), 120, 20, admin);
            inventario(articulos.get("ARA-001"), 8, 15, admin);
            inventario(articulos.get("PER-002"), 0, 5, admin);
        }

        System.out.println("###### Finaliza la carga de datos de prueba");
    }

    private Articulo producto(String codigo, String nombre, String precio) {
        Articulo articulo = new Articulo();
        articulo.setCodigo(codigo);
        articulo.setNombre(nombre);
        articulo.setTipo(TipoArticulo.PRODUCTO_TERMINADO);
        articulo.setUnidadMedida("CTO");
        articulo.setPrecioUnitario(new BigDecimal(precio));
        articulo.setEstado(Estado.ACTIVO);
        return articulo;
    }

    private Transporte transporte(String placa, String tipo) {
        Transporte transporte = new Transporte();
        transporte.setPlaca(placa);
        transporte.setTipo(tipo);
        transporte.setEstado(Estado.ACTIVO);
        return transporte;
    }

    private void inventario(Articulo articulo, int fisico, int minimo, Usuario admin) {
        if (articulo == null) {
            return;
        }
        BigDecimal stock = BigDecimal.valueOf(fisico).setScale(3);
        Inventario inventario = new Inventario();
        inventario.setSucursal(admin.getSucursal());
        inventario.setArticulo(articulo);
        inventario.setStockFisico(stock);
        inventario.setStockReservado(BigDecimal.ZERO.setScale(3));
        inventario.setStockMinimo(BigDecimal.valueOf(minimo).setScale(3));
        inventario = inventarioRepository.save(inventario);
        if (fisico > 0) {
            inventarioService.registrarMovimientoInterno(inventario, TipoMovimientoInventario.SALDO_INICIAL, stock,
                    "Saldo inicial", admin, BigDecimal.ZERO, BigDecimal.ZERO, stock, BigDecimal.ZERO);
        }
    }
}
