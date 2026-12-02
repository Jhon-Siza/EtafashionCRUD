package com.etafashion.etafashioncrud;

import com.etafashion.modelo.*;
import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

public class EtafashionCRUD {

    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("EtafashionPU");
        EntityManager em = emf.createEntityManager();

        try {
            // =========================================================
            // 1. POBLACIÓN AUTOMÁTICA DE DATOS (SI ESTÁ VACÍO)
            // =========================================================
            Long totalCategorias = em.createQuery("SELECT COUNT(c) FROM Categoria c", Long.class).getSingleResult();

            if (totalCategorias == 0) {
                em.getTransaction().begin();

                Categoria catRopa = new Categoria("Ropa Casual");
                Categoria catCalzado = new Categoria("Calzado");
                Categoria catAccesorios = new Categoria("Accesorios");
                em.persist(catRopa);
                em.persist(catCalzado);
                em.persist(catAccesorios);

                Cliente cli1 = new Cliente("Carlos Mendoza", "carlos.mendoza@correo.com");
                Cliente cli2 = new Cliente("Valeria Paredes", "valeria.paredes@correo.com");
                em.persist(cli1);
                em.persist(cli2);

                ProductoEtafashion p1 = new ProductoEtafashion("Camiseta Oversize", 18.50, 25, catRopa);
                ProductoEtafashion p2 = new ProductoEtafashion("Chaqueta Denim", 49.90, 12, catRopa);
                ProductoEtafashion p3 = new ProductoEtafashion("Zapatillas Urbanas", 65.00, 18, catCalzado);
                ProductoEtafashion p4 = new ProductoEtafashion("Botines Cuero", 78.00, 8, catCalzado);
                ProductoEtafashion p5 = new ProductoEtafashion("Mochila Urbana", 34.00, 15, catAccesorios);
                ProductoEtafashion p6 = new ProductoEtafashion("Gorra Bordada", 14.00, 0, catAccesorios);
                em.persist(p1);
                em.persist(p2);
                em.persist(p3);
                em.persist(p4);
                em.persist(p5);
                em.persist(p6);

                Pedido ped1 = new Pedido(new Date(), cli1);
                Pedido ped2 = new Pedido(new Date(), cli1);
                Pedido ped3 = new Pedido(new Date(), cli2);
                em.persist(ped1);
                em.persist(ped2);
                em.persist(ped3);

                em.persist(new DetallePedido(2, 18.50, ped1, p1));
                em.persist(new DetallePedido(1, 49.90, ped1, p2));
                em.persist(new DetallePedido(3, 65.00, ped2, p3));
                em.persist(new DetallePedido(1, 78.00, ped3, p4));
                em.persist(new DetallePedido(4, 34.00, ped3, p5));

                em.getTransaction().commit();
                System.out.println(">>> Datos iniciales insertados correctamente en MySQL.");
            }

            // =========================================================
            // 2. OPERACIONES CRUD (CAPTURA 1)
            // =========================================================
            System.out.println("\n=========================================");
            System.out.println("=== OPERACIONES CRUD - ETAFASHION ===");
            System.out.println("=========================================");

            // CREATE
            em.getTransaction().begin();
            Categoria catTemporal = new Categoria("Temporada Invierno");
            em.persist(catTemporal);
            em.getTransaction().commit();
            System.out.println("[CREATE] Categoria creada con ID: " + catTemporal.getId() + " | Nombre: " + catTemporal.getNombre());

            // READ
            Categoria categoriaLeida = em.find(Categoria.class, catTemporal.getId());
            System.out.println("[READ] Categoria encontrada: ID=" + categoriaLeida.getId() + " | Nombre=" + categoriaLeida.getNombre());

            // UPDATE
            em.getTransaction().begin();
            categoriaLeida.setNombre("Temporada Invierno Actualizada");
            Categoria categoriaActualizada = em.merge(categoriaLeida);
            em.getTransaction().commit();
            System.out.println("[UPDATE] Categoria actualizada: ID=" + categoriaActualizada.getId() + " | Nuevo nombre=" + categoriaActualizada.getNombre());

            // DELETE
            em.getTransaction().begin();
            Categoria paraEliminar = em.find(Categoria.class, categoriaActualizada.getId());
            if (paraEliminar != null) {
                em.remove(paraEliminar);
            }
            em.getTransaction().commit();
            System.out.println("[DELETE] Categoria eliminada con ID: " + categoriaActualizada.getId());

            // =========================================================
            // 3. CONSULTAS JPQL (CAPTURAS 2 Y 3)
            // =========================================================
            System.out.println("\n=========================================");
            System.out.println("=== CONSULTAS JPQL - ETAFASHION ===");
            System.out.println("=========================================");

            // CONSULTA 1: Filtro (stock > 0), Ordenamiento (precio DESC) y Paginación (0 a 5)
            String jpql1 = "SELECT p FROM ProductoEtafashion p WHERE p.stock > 0 ORDER BY p.precio DESC";
            TypedQuery<ProductoEtafashion> query1 = em.createQuery(jpql1, ProductoEtafashion.class);
            query1.setFirstResult(0);
            query1.setMaxResults(5);
            List<ProductoEtafashion> lista1 = query1.getResultList();
            System.out.println("Consulta 1 (WHERE stock > 0, ORDER BY precio DESC, Paginación 0..5) -> Resultados: " + lista1.size());
            for (ProductoEtafashion p : lista1) {
                System.out.println("   - " + p.getNombre() + " | Precio: $" + p.getPrecio() + " | Stock: " + p.getStock());
            }

            // CONSULTA 2: Pedidos de un cliente ordenados por fecha descendente
            String jpql2 = "SELECT ped FROM Pedido ped WHERE ped.cliente.id = :idCliente ORDER BY ped.fecha DESC, ped.id DESC";
            TypedQuery<Pedido> query2 = em.createQuery(jpql2, Pedido.class);
            query2.setParameter("idCliente", 1L);
            query2.setMaxResults(10);
            List<Pedido> lista2 = query2.getResultList();
            System.out.println("Consulta 2 (Pedidos cliente ID=1 ordenados por fecha) -> Resultados: " + lista2.size());
            for (Pedido ped : lista2) {
                System.out.println("   - Pedido ID: " + ped.getId() + " | Fecha: " + ped.getFecha() + " | Cliente: " + ped.getCliente().getNombre());
            }

            // CONSULTA 3: Detalles de compra donde el precioUnitario > valor, ordenado por cantidad DESC
            String jpql3 = "SELECT d FROM DetallePedido d WHERE d.precioUnitario > :precioMin ORDER BY d.cantidad DESC";
            TypedQuery<DetallePedido> query3 = em.createQuery(jpql3, DetallePedido.class);
            query3.setParameter("precioMin", 20.0);
            query3.setMaxResults(5);
            List<DetallePedido> lista3 = query3.getResultList();
            System.out.println("Consulta 3 (Detalles precioUnitario > 20.0, ORDER BY cantidad DESC) -> Resultados: " + lista3.size());
            for (DetallePedido d : lista3) {
                System.out.println("   - Detalle ID: " + d.getId() + " | Producto: " + d.getProducto().getNombre()
                        + " | Cantidad: " + d.getCantidad() + " | Precio Unit.: $" + d.getPrecioUnitario());
            }

            System.out.println("\n=========================================");
            System.out.println("¡Proceso finalizado correctamente!");
            System.out.println("=========================================");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("Error durante la ejecución:");
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }
}