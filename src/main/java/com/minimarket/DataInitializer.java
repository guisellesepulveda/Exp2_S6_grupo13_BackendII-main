package com.minimarket;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;
    private final String cajeroPassword;
    private final String clientePassword;

    public DataInitializer(RolRepository rolRepository,
                           UsuarioRepository usuarioRepository,
                           CategoriaRepository categoriaRepository,
                           ProductoRepository productoRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.seed.admin.password:admin123}") String adminPassword,
                           @Value("${app.seed.cajero.password:cajero123}") String cajeroPassword,
                           @Value("${app.seed.cliente.password:cliente123}") String clientePassword) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
        this.cajeroPassword = cajeroPassword;
        this.clientePassword = clientePassword;
    }

    @Override
    public void run(String... args) {
        cargarRolesYUsuarios();
        cargarDatosEjemplo();
    }

    private void cargarRolesYUsuarios() {
        Rol rolAdmin = rolRepository.findByNombre("ADMIN")
                .orElseGet(() -> rolRepository.save(new Rol("ADMIN")));

        Rol rolCajero = rolRepository.findByNombre("CAJERO")
                .orElseGet(() -> rolRepository.save(new Rol("CAJERO")));

        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseGet(() -> rolRepository.save(new Rol("CLIENTE")));

        crearUsuarioSiNoExiste("admin",   adminPassword,   Set.of(rolAdmin));
        crearUsuarioSiNoExiste("cajero",  cajeroPassword,  Set.of(rolCajero));
        crearUsuarioSiNoExiste("cliente", clientePassword, Set.of(rolCliente));
    }

    private void crearUsuarioSiNoExiste(String username, String password, Set<Rol> roles) {
        if (usuarioRepository.findByUsername(username).isEmpty()) {
            Usuario u = new Usuario();
            u.setUsername(username);
            u.setPassword(passwordEncoder.encode(password));
            u.setRoles(roles);
            usuarioRepository.save(u);
        }
    }

    private void cargarDatosEjemplo() {
        if (categoriaRepository.count() > 0) return;

        Categoria lacteos = new Categoria();
        lacteos.setNombre("Lácteos");
        categoriaRepository.save(lacteos);

        Categoria bebidas = new Categoria();
        bebidas.setNombre("Bebidas");
        categoriaRepository.save(bebidas);

        Producto leche = new Producto();
        leche.setNombre("Leche Entera 1L");
        leche.setPrecio(950.0);
        leche.setStock(100);
        leche.setCategoria(lacteos);
        productoRepository.save(leche);

        Producto pan = new Producto();
        pan.setNombre("Pan Molde");
        pan.setPrecio(1200.0);
        pan.setStock(50);
        pan.setCategoria(lacteos);
        productoRepository.save(pan);

        Producto agua = new Producto();
        agua.setNombre("Agua Mineral 1.5L");
        agua.setPrecio(600.0);
        agua.setStock(200);
        agua.setCategoria(bebidas);
        productoRepository.save(agua);
    }
}
