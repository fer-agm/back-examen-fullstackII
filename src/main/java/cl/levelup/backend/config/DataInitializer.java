package cl.levelup.backend.config;

import cl.levelup.backend.model.*;
import cl.levelup.backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Carga datos iniciales (categorías, productos y un usuario por rol) solo si las tablas están vacías. */
@Configuration
public class DataInitializer {

    private static final String REGION = "Región Metropolitana de Santiago";

    private static Usuario usuario(String run, String nombre, String apellidos, String correo, String clave, Rol rol,
                                   int puntos, boolean duoc, LocalDate nacimiento, String comuna, String direccion, PasswordEncoder enc) {
        return Usuario.builder().run(run).nombre(nombre).apellidos(apellidos).correo(correo).password(enc.encode(clave))
                .rol(rol).puntos(puntos).duoc(duoc).fechaNacimiento(nacimiento).region(REGION).comuna(comuna).direccion(direccion).build();
    }

    @Bean
    CommandLineRunner seed(UsuarioRepository usuarios, CategoriaRepository categorias, ProductoRepository productos, PasswordEncoder enc) {
        return args -> {
            if (usuarios.count() == 0) {
                // Los correos usan los dominios permitidos por el requisito (@duoc.cl, @profesor.duoc.cl, @gmail.com)
                usuarios.saveAll(List.of(
                    usuario("111111111", "Administrador", "Principal", "admin.levelup@gmail.com", "admin", Rol.ADMIN, 1000, false, LocalDate.of(1990, 3, 12), "Santiago", "Av. Libertador Bernardo O'Higgins 1000", enc),
                    usuario("123456785", "Vendedor", "Demo", "vendedor.levelup@gmail.com", "vendedor", Rol.VENDEDOR, 0, false, LocalDate.of(1995, 7, 21), "Providencia", "Av. Providencia 1234", enc),
                    usuario("201234565", "Estudiante", "Duoc", "estudiante@duoc.cl", "1234", Rol.CLIENTE, 100, true, LocalDate.of(2003, 5, 10), "Maipú", "Camino a Rinconada 500", enc),
                    usuario("167890121", "Cliente", "Demo", "cliente.levelup@gmail.com", "cliente", Rol.CLIENTE, 0, false, LocalDate.of(1998, 11, 2), "Ñuñoa", "Av. Irarrázaval 2000", enc)
                ));
            }
            if (categorias.count() == 0) {
                List.of("Juegos de Mesa", "Accesorios", "Consolas", "Computadores Gamers", "Sillas Gamers", "Mouse", "Mousepad", "Poleras Personalizadas")
                    .forEach(n -> categorias.save(Categoria.builder().nombre(n).build()));
            }
            if (productos.count() == 0) {
                Map<String, Categoria> cat = new HashMap<>();
                categorias.findAll().forEach(c -> cat.put(c.getNombre(), c));
                // codigo, categoria, nombre, precio, oferta, origen, descripcion, imagen, stock, stockCritico
                Object[][] datos = {
                    {"JM001", "Juegos de Mesa", "Catan", 29990, 24990, "Devir / Alemania", "Un clásico juego de estrategia donde los jugadores compiten por colonizar la isla de Catan.", "catan.jpg", 12, null},
                    {"JM002", "Juegos de Mesa", "Carcassonne", 24990, null, "Hans im Glück / Alemania", "Un juego de colocación de fichas donde los jugadores construyen el paisaje medieval.", "placeholder.jpg", 3, 3},
                    {"AC001", "Accesorios", "Controlador Inalámbrico Xbox Series X", 59990, null, "Microsoft", "Ofrece una experiencia de juego cómoda con botones mapeables y respuesta táctil.", "placeholder.jpg", 25, null},
                    {"AC002", "Accesorios", "Auriculares Gamer HyperX Cloud II", 79990, 64990, "HyperX", "Sonido envolvente de calidad con micrófono desmontable y comodidad prolongada.", "placeholder.jpg", 4, null},
                    {"CO001", "Consolas", "PlayStation 5", 549990, null, "Sony", "Gráficos impresionantes y tiempos de carga ultrarrápidos para experiencia inmersiva.", "placeholder.jpg", 2, 2},
                    {"CG001", "Computadores Gamers", "PC Gamer ASUS ROG Strix", 1299990, null, "ASUS", "Potente equipo equipado con componentes de alto rendimiento.", "placeholder.jpg", 6, null},
                    {"SG001", "Sillas Gamers", "Silla Gamer Secretlab Titan", 349990, null, "Secretlab", "Diseñada para máximo confort con soporte ergonómico.", "placeholder.jpg", 8, null},
                    {"MS001", "Mouse", "Mouse Gamer Logitech G502 HERO", 49990, 39990, "Logitech", "Sensor de alta precisión y botones personalizables.", "placeholder.jpg", 15, null},
                    {"MP001", "Mousepad", "Mousepad Razer Goliathus Extended Chroma", 29990, null, "Razer", "Área de juego amplia con iluminación RGB personalizable.", "placeholder.jpg", 5, null},
                    {"PP001", "Poleras Personalizadas", "Polera Gamer Personalizada Level-Up", 14990, 11990, "Level-Up Chile", "Camiseta cómoda con posibilidad de personalizar tu gamer tag.", "placeholder.jpg", 40, null},
                };
                for (Object[] d : datos) {
                    productos.save(Producto.builder().codigo((String) d[0]).categoria(cat.get((String) d[1])).nombre((String) d[2])
                        .precio(BigDecimal.valueOf((Integer) d[3]))
                        .precioOferta(d[4] == null ? null : BigDecimal.valueOf((Integer) d[4]))
                        .origen((String) d[5]).descripcion((String) d[6]).imagen((String) d[7]).stock((Integer) d[8])
                        .stockCritico((Integer) d[9]).build());
                }
            }
        };
    }
}
