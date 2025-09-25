/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.controller;

/**
 *
 * @author Admin
 */

import com.enmer.fitmanager.config.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class DataSeeder {

    private static final String AGENCIA_CENTRAL = "Sucursal Central";
    private static final String AGENCIA_NORTE   = "Sucursal Norte";
    private static final String AGENCIA_SUR     = "Sucursal Sur";
    private static final String AGENCIA_BODEGA  = "Bodega Central";

    private static final int MACH_CENTRAL = 50;
    private static final int MACH_NORTE   = 30;
    private static final int MACH_SUR     = 20;
    private static final int MACH_BODEGA  = 50;

    private static final int ENTRENADORES_CENTRAL = 25;
    private static final int RECEP_CENTRAL        = 3;

    private static final int ENTRENADORES_NORTE   = 10;
    private static final int RECEP_NORTE          = 2;

    private static final int ENTRENADORES_SUR     = 10;
    private static final int RECEP_SUR            = 2;

    private static final int INVENTARIO_BODEGA    = 5; 

    private static final int CLIENTES_CENTRAL = 70;
    private static final int CLIENTES_NORTE   = 40;
    private static final int CLIENTES_SUR     = 40;

    private static final int PAGOS_MIN = 1, PAGOS_MAX = 2;      
    private static final int ASIS_MIN  = 2, ASIS_MAX  = 8;      
    private static final int RUT_MIN   = 1, RUT_MAX   = 2;      

    private static final String DEFAULT_HASH = "demo_hash";
    private static final String DEFAULT_SALT = "demo_salt";


    private final Random rnd = new Random();

    public static void run() throws Exception {
        new DataSeeder().seedAll();
    }

    private void seedAll() throws Exception {
        try (Connection con = DBConnection.getConnection()) {
            Objects.requireNonNull(con, "DBConnection.getConnection() devolvió null");
            con.setAutoCommit(false);

            Map<String, Long> agencias = loadAgencias(con);
            ensureRoles(con); 
            Map<String, Short> roles = loadRoles(con);
            Map<String, Long> planes = loadPlanes(con);       
            List<Integer> metodosPago = loadMetodosPago(con); 

            Map<String, Long> maquinasTipos = ensureMaquinasBase(con); 
            seedMaquinasAgencia(con, agencias.get(AGENCIA_CENTRAL), MACH_CENTRAL, maquinasTipos);
            seedMaquinasAgencia(con, agencias.get(AGENCIA_NORTE),   MACH_NORTE,   maquinasTipos);
            seedMaquinasAgencia(con, agencias.get(AGENCIA_SUR),     MACH_SUR,     maquinasTipos);
            seedMaquinasAgencia(con, agencias.get(AGENCIA_BODEGA),  MACH_BODEGA,  maquinasTipos);

            List<Long> entrenadoresCentral = seedPersonal(con, agencias.get(AGENCIA_CENTRAL),
                    ENTRENADORES_CENTRAL, RECEP_CENTRAL, 0, roles);
            List<Long> entrenadoresNorte = seedPersonal(con, agencias.get(AGENCIA_NORTE),
                    ENTRENADORES_NORTE, RECEP_NORTE, 0, roles);
            List<Long> entrenadoresSur = seedPersonal(con, agencias.get(AGENCIA_SUR),
                    ENTRENADORES_SUR, RECEP_SUR, 0, roles);

            seedPersonal(con, agencias.get(AGENCIA_BODEGA), 0, 0, INVENTARIO_BODEGA, roles);

            List<Long> clientesCentral = seedClientes(con, agencias.get(AGENCIA_CENTRAL), CLIENTES_CENTRAL);
            List<Long> clientesNorte   = seedClientes(con, agencias.get(AGENCIA_NORTE),   CLIENTES_NORTE);
            List<Long> clientesSur     = seedClientes(con, agencias.get(AGENCIA_SUR),     CLIENTES_SUR);

            asignarEntrenadores(con, clientesCentral, entrenadoresCentral);
            asignarEntrenadores(con, clientesNorte,   entrenadoresNorte);
            asignarEntrenadores(con, clientesSur,     entrenadoresSur);

            seedPagos(con, clientesCentral, agencias.get(AGENCIA_CENTRAL), planes, metodosPago);
            seedPagos(con, clientesNorte,   agencias.get(AGENCIA_NORTE),   planes, metodosPago);
            seedPagos(con, clientesSur,     agencias.get(AGENCIA_SUR),     planes, metodosPago);

            seedRutinas(con, clientesCentral);
            seedRutinas(con, clientesNorte);
            seedRutinas(con, clientesSur);

            seedAsistencias(con, clientesCentral, agencias.get(AGENCIA_CENTRAL));
            seedAsistencias(con, clientesNorte,   agencias.get(AGENCIA_NORTE));
            seedAsistencias(con, clientesSur,     agencias.get(AGENCIA_SUR));

            con.commit();
            System.out.println("Seed completado con éxito.");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    
    private Map<String, Long> loadAgencias(Connection con) throws SQLException {
        String sql = "SELECT id_agencia, nombre FROM agencia WHERE nombre IN (?,?,?,?)";
        Map<String, Long> map = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, AGENCIA_CENTRAL);
            ps.setString(2, AGENCIA_NORTE);
            ps.setString(3, AGENCIA_SUR);
            ps.setString(4, AGENCIA_BODEGA);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("nombre"), rs.getLong("id_agencia"));
                }
            }
        }
        if (!map.keySet().containsAll(Arrays.asList(AGENCIA_CENTRAL, AGENCIA_NORTE, AGENCIA_SUR, AGENCIA_BODEGA)))
            throw new SQLException("Faltan agencias esperadas. Verifica nombres en tabla 'agencia'.");
        return map;
    }

    private void ensureRoles(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO tipo_rol(nombre) " +
                "SELECT 'INVENTARIO' WHERE NOT EXISTS (SELECT 1 FROM tipo_rol WHERE nombre='INVENTARIO')")) {
            ps.executeUpdate();
        }
    }

    private Map<String, Short> loadRoles(Connection con) throws SQLException {
        Map<String, Short> roles = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement("SELECT id_rol, nombre FROM tipo_rol");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) roles.put(rs.getString("nombre"), rs.getShort("id_rol"));
        }
        if (!roles.containsKey("ENTRENADOR") || !roles.containsKey("RECEPCIONISTA") || !roles.containsKey("INVENTARIO"))
            throw new SQLException("Faltan roles requeridos (ENTRENADOR, RECEPCIONISTA, INVENTARIO).");
        return roles;
    }

    private Map<String, Long> loadPlanes(Connection con) throws SQLException {
        Map<String, Long> planes = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement("SELECT id_plan, nombre FROM plan_membresia");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) planes.put(rs.getString("nombre"), rs.getLong("id_plan"));
        }
        if (planes.isEmpty()) throw new SQLException("No hay planes en plan_membresia.");
        return planes;
    }

    private List<Integer> loadMetodosPago(Connection con) throws SQLException {
        List<Integer> list = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement("SELECT id_metodo FROM cat_metodo_pago WHERE activo=true");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getInt(1));
        }
        if (list.isEmpty()) throw new SQLException("No hay métodos de pago activos.");
        return list;
    }

   
    private Map<String, Long> ensureMaquinasBase(Connection con) throws SQLException {
        String[][] base = {
                {"Caminadora", "Cardio"},
                {"Bicicleta Estática", "Cardio"},
                {"Elíptica", "Cardio"},
                {"Prensa de Piernas", "Fuerza"},
                {"Pectoral Fly", "Fuerza"},
                {"Polea Alta", "Fuerza"},
                {"Remo Bajo", "Fuerza"},
                {"Banco Plano", "Libre"},
                {"Mancuernas Set", "Libre"},
                {"Barra Olímpica", "Libre"}
        };
        Map<String, Long> out = new LinkedHashMap<>();

        try (PreparedStatement ins = con.prepareStatement(
                "INSERT INTO maquina(nombre, categoria, id_estado) " +
                "SELECT ?, ?, get_estado_id('ACTIVO') " +
                "WHERE NOT EXISTS (SELECT 1 FROM maquina WHERE nombre = ?) " +
                "RETURNING id_maquina");
             PreparedStatement sel = con.prepareStatement("SELECT id_maquina FROM maquina WHERE nombre = ?")) {

            for (String[] m : base) {
                String nombre = m[0], cat = m[1];
                Long id = null;
                ins.setString(1, nombre);
                ins.setString(2, cat);
                ins.setString(3, nombre);
                try (ResultSet rs = ins.executeQuery()) {
                    if (rs.next()) id = rs.getLong(1);
                }
                if (id == null) {
                    sel.setString(1, nombre);
                    try (ResultSet rs2 = sel.executeQuery()) {
                        if (rs2.next()) id = rs2.getLong(1);
                    }
                }
                out.put(nombre, id);
            }
        }
        return out;
    }

    private void seedMaquinasAgencia(Connection con, long idAgencia, int totalUnidades, Map<String, Long> tipos) throws SQLException {
        List<Long> tipoIds = new ArrayList<>(tipos.values());
        int remaining = totalUnidades;

        try (PreparedStatement upsert = con.prepareStatement(
                "INSERT INTO maquinas_agencia(id_agencia, id_maquina, cantidad, id_estado) " +
                "VALUES (?, ?, ?, get_estado_id('ACTIVO')) " +
                "ON CONFLICT (id_agencia, id_maquina) DO UPDATE SET cantidad = maquinas_agencia.cantidad + EXCLUDED.cantidad")) {
            while (remaining > 0) {
                int chunk = Math.min(remaining, 1 + rnd.nextInt(5)); // 1..5 por iteración
                long idMaquina = tipoIds.get(rnd.nextInt(tipoIds.size()));
                upsert.setLong(1, idAgencia);
                upsert.setLong(2, idMaquina);
                upsert.setInt(3, chunk);
                upsert.addBatch();
                remaining -= chunk;
            }
            upsert.executeBatch();
        }
    }

    
    private List<Long> seedPersonal(Connection con, long idAgencia,
                                    int nEntrenadores, int nRecep, int nInventario,
                                    Map<String, Short> roles) throws SQLException {
        List<Long> entrenadoresIds = new ArrayList<>();
        try (PreparedStatement ins = con.prepareStatement(
                "INSERT INTO usuario (cui, nombre, apellidos, telefono, username, password_hash, id_agencia, id_estado, salt, id_rol) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, get_estado_id('ACTIVO'), ?, ?) RETURNING id_usuario")) {

            for (int i = 0; i < nEntrenadores; i++) {
                String nombre = fakerNombre();
                String ap = fakerApellido();
                String username = ("ent_" + idAgencia + "_" + i).toLowerCase();
                ins.setString(1, fakerCui());
                ins.setString(2, nombre);
                ins.setString(3, ap);
                ins.setString(4, fakerTelefono());
                ins.setString(5, username);
                ins.setString(6, DEFAULT_HASH);
                ins.setLong(7, idAgencia);
                ins.setString(8, DEFAULT_SALT);
                ins.setShort(9, roles.get("ENTRENADOR"));
                try (ResultSet rs = ins.executeQuery()) {
                    if (rs.next()) entrenadoresIds.add(rs.getLong(1));
                }
            }

            for (int i = 0; i < nRecep; i++) {
                String nombre = fakerNombre();
                String ap = fakerApellido();
                String username = ("rec_" + idAgencia + "_" + i).toLowerCase();
                ins.setString(1, fakerCui());
                ins.setString(2, nombre);
                ins.setString(3, ap);
                ins.setString(4, fakerTelefono());
                ins.setString(5, username);
                ins.setString(6, DEFAULT_HASH);
                ins.setLong(7, idAgencia);
                ins.setString(8, DEFAULT_SALT);
                ins.setShort(9, roles.get("RECEPCIONISTA"));
                ins.executeQuery().close();
            }

            for (int i = 0; i < nInventario; i++) {
                String nombre = fakerNombre();
                String ap = fakerApellido();
                String username = ("inv_" + idAgencia + "_" + i).toLowerCase();
                ins.setString(1, fakerCui());
                ins.setString(2, nombre);
                ins.setString(3, ap);
                ins.setString(4, fakerTelefono());
                ins.setString(5, username);
                ins.setString(6, DEFAULT_HASH);
                ins.setLong(7, idAgencia);
                ins.setString(8, DEFAULT_SALT);
                ins.setShort(9, roles.get("INVENTARIO"));
                ins.executeQuery().close();
            }
        }
        return entrenadoresIds;
    }

    
    private List<Long> seedClientes(Connection con, long idAgencia, int cantidad) throws SQLException {
        List<Long> ids = new ArrayList<>();
        String sql = "INSERT INTO cliente(cui, nombre, telefono, email, fecha_registro, id_estado) " +
                     "VALUES (?, ?, ?, ?, CURRENT_DATE, get_estado_id('ACTIVO')) RETURNING id_cliente";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < cantidad; i++) {
                String nombre = fakerNombre() + " " + fakerApellido();
                ps.setString(1, fakerCui());
                ps.setString(2, nombre);
                ps.setString(3, fakerTelefono());
                ps.setString(4, nombre.replace(" ", ".").toLowerCase() + "@fitdemo.com");
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) ids.add(rs.getLong(1));
                }
            }
        }
        return ids;
    }

    private void asignarEntrenadores(Connection con, List<Long> clientes, List<Long> entrenadores) throws SQLException {
        if (entrenadores.isEmpty()) return;
        String sql = "INSERT INTO entrenador_cliente (id_trainer, id_cliente, fecha_asignacion) VALUES (?, ?, CURRENT_DATE)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Long idCli : clientes) {
                long idTrainer = entrenadores.get(rnd.nextInt(entrenadores.size()));
                ps.setLong(1, idTrainer);
                ps.setLong(2, idCli);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    
    private void seedPagos(Connection con, List<Long> clientes, long idAgencia,
                           Map<String, Long> planes, List<Integer> metodos) throws SQLException {

        List<Long> idPlanes = new ArrayList<>(planes.values());

        String sql = "INSERT INTO pago_membresia " +
                "(id_cliente, id_plan, meses, id_metodo, id_agencia, id_usuario, referencia) " +
                "VALUES (?, ?, ?, ?, ?, NULL, ?)"; // id_usuario NULL si no quieres atar a alguien

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Long idCli : clientes) {
                int pagos = randBetween(PAGOS_MIN, PAGOS_MAX);
                for (int p = 0; p < pagos; p++) {
                    long idPlan = idPlanes.get(rnd.nextInt(idPlanes.size()));
                    int meses = randBetween(1, 6);
                    int idMetodo = metodos.get(rnd.nextInt(metodos.size()));
                    ps.setLong(1, idCli);
                    ps.setLong(2, idPlan);
                    ps.setInt(3, meses);
                    ps.setInt(4, idMetodo);
                    ps.setLong(5, idAgencia);
                    ps.setString(6, "Seed pago");
                    ps.addBatch();
                }
            }
            ps.executeBatch();
        }
       
    }

    
    private void seedRutinas(Connection con, List<Long> clientes) throws SQLException {
        String sqlUltTrainer = """
            SELECT ec.id_trainer
            FROM entrenador_cliente ec
            WHERE ec.id_cliente = ?
            ORDER BY ec.fecha_asignacion DESC, ec.id_asignacion DESC
            LIMIT 1
            """;
        String ins = """
            INSERT INTO rutina (id_cliente, id_trainer, cuerpo_muscular, nombre_objetivo, numero_series, explicaciones, duracion_min)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement psT = con.prepareStatement(sqlUltTrainer);
             PreparedStatement psR = con.prepareStatement(ins)) {

            for (Long idCli : clientes) {
                Long idTrainer = null;
                psT.setLong(1, idCli);
                try (ResultSet rs = psT.executeQuery()) {
                    if (rs.next()) idTrainer = rs.getLong(1);
                }
                if (idTrainer == null) continue;

                int n = randBetween(RUT_MIN, RUT_MAX);
                for (int i = 0; i < n; i++) {
                    psR.setLong(1, idCli);
                    psR.setLong(2, idTrainer);
                    psR.setString(3, pick(new String[]{"Pecho", "Espalda", "Piernas", "Hombros", "Brazos", "Full-Body"}));
                    psR.setString(4, pick(new String[]{"Hipertrofia", "Resistencia", "Fuerza", "Pérdida de grasa"}));
                    psR.setInt(5, randBetween(3, 5));
                    psR.setString(6, "Rutina generada por seed");
                    psR.setInt(7, randBetween(30, 75));
                    psR.addBatch();
                }
            }
            psR.executeBatch();
        }
    }

   
    private void seedAsistencias(Connection con, List<Long> clientes, long idAgencia) throws SQLException {
        String sqlUltTrainer = """
            SELECT ec.id_trainer
            FROM entrenador_cliente ec
            WHERE ec.id_cliente = ?
            ORDER BY ec.fecha_asignacion DESC, ec.id_asignacion DESC
            LIMIT 1
            """;
        String ins = "INSERT INTO asistencia (id_cliente, id_agencia, id_trainer, fecha_hora) VALUES (?, ?, ?, ?)";

        try (PreparedStatement psT = con.prepareStatement(sqlUltTrainer);
             PreparedStatement psA = con.prepareStatement(ins)) {

            for (Long idCli : clientes) {
                Long idTrainer = null;
                psT.setLong(1, idCli);
                try (ResultSet rs = psT.executeQuery()) {
                    if (rs.next()) idTrainer = rs.getLong(1);
                }

                int n = randBetween(ASIS_MIN, ASIS_MAX);
                for (int i = 0; i < n; i++) {
                    LocalDateTime fh = LocalDate.now().minusDays(rnd.nextInt(60))
                            .atTime(randBetween(6, 21), randBetween(0, 59), randBetween(0, 59));
                    psA.setLong(1, idCli);
                    psA.setLong(2, idAgencia);
                    if (idTrainer == null) psA.setNull(3, Types.BIGINT);
                    else psA.setLong(3, idTrainer);
                    psA.setTimestamp(4, Timestamp.valueOf(fh));
                    psA.addBatch();
                }
            }
            psA.executeBatch();
        }
    }

    
    private String fakerNombre() {
        String[] n = {"Luis","Juan","Carlos","María","Ana","Lucía","David","Jorge","Paola","Sofía","Pedro","Diego","Elena","Gabriela","Brenda","Andrea","Esteban","Karina","Raúl","Fernando"};
        return n[rnd.nextInt(n.length)];
    }

    private String fakerApellido() {
        String[] a = {"López","García","Hernández","Martínez","González","Pérez","Rodríguez","Ramírez","Sánchez","Torres","Flores","Díaz","Vásquez","Castillo","Cruz","Ramos","Guzmán","Mendoza","Morales","Romero"};
        return a[rnd.nextInt(a.length)];
    }

    private String fakerTelefono() {
        return String.format("%04d-%04d", rnd.nextInt(9000)+1000, rnd.nextInt(9000)+1000);
       
    }

    private String fakerCui() {
        long base = (long)(1_000_000_000L + rnd.nextInt(900_000_000));
        return String.valueOf(base);
    }

    private int randBetween(int a, int b) {
        if (a == b) return a;
        return a + rnd.nextInt(b - a + 1);
    }

    private <T> T pick(T[] arr) {
        return arr[rnd.nextInt(arr.length)];
    }

    public static void main(String[] args) throws Exception {
        run();
    }
}
