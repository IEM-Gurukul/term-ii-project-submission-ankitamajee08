package com.grocery.dao;

import com.grocery.util.DBConnection;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Generic Base Data Access Object containing common CRUD operations.
 */
public abstract class BaseDAO<T> {

    protected final Class<T> clazz;
    protected final EntityMapper<T> mapper;
    protected final String tableName;

    public BaseDAO(Class<T> clazz) {
        this.clazz = clazz;
        this.mapper = new EntityMapper<>(clazz);
        this.tableName = mapper.getTableName();
    }

    /**
     * Executes a SELECT query mapping to a single Optional object or empty.
     */
    protected Optional<T> getOne(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = createPreparedStatement(conn, sql, params);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return Optional.of(mapper.mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    /**
     * Executes a SELECT query mapped to a List of Entity Objects.
     */
    protected List<T> getList(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = createPreparedStatement(conn, sql, params);
             ResultSet rs = stmt.executeQuery()) {

            return mapper.mapList(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    /**
     * Fetch entity by Primary Key (id)
     */
    public Optional<T> findById(int id) {
        String sql = "SELECT * FROM " + tableName + " WHERE id = ?";
        return getOne(sql, id);
    }

    /**
     * Fetch all entities from table
     */
    public List<T> findAll() {
        String sql = "SELECT * FROM " + tableName;
        return getList(sql);
    }

    /**
     * Saves an entity to database. Inserts if new, effectively saves map of fields.
     */
    public boolean save(T entity) {
        List<String> columnNames = new ArrayList<>();
        List<Object> values = new ArrayList<>();
        List<String> placeholders = new ArrayList<>();

        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                // Determine if it's an ID to skip during auto-increment insertion
                // Only saving Fields annotated with Column for insert
                String colName = mapper.getColumnName(field);
                
                // If it's a mapped column, and NOT the primary key field
                if (colName != null && field.isAnnotationPresent(Column.class) && !field.isAnnotationPresent(Id.class)) {
                    Object value = field.get(entity);
                    columnNames.add(colName);
                    values.add(value);
                    placeholders.add("?");
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
                return false;
            }
        }

        String sql = "INSERT INTO " + tableName + " (" + String.join(", ", columnNames) + ") " +
                     "VALUES (" + String.join(", ", placeholders) + ")";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = createPreparedStatement(conn, sql, values.toArray())) {

            int rowsAffected = stmt.executeUpdate();
            
            // Auto retrieve generated key
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int genId = generatedKeys.getInt(1);
                        // Inject id back to entity using reflection
                        for (Field f : clazz.getDeclaredFields()) {
                            if (f.isAnnotationPresent(Id.class)) {
                                f.setAccessible(true);
                                f.set(entity, genId);
                            }
                        }
                    }
                }
                return true;
            }
        } catch (SQLException | IllegalAccessException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates an existing entity.
     */
    public boolean update(T entity) {
        List<String> setClauses = new ArrayList<>();
        List<Object> values = new ArrayList<>();
        int idValue = -1;

        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                String colName = mapper.getColumnName(field);
                if (field.isAnnotationPresent(Id.class)) {
                    idValue = (int) field.get(entity);
                } else if (colName != null && field.isAnnotationPresent(Column.class)) {
                    Object val = field.get(entity);
                    setClauses.add(colName + " = ?");
                    values.add(val);
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
                return false;
            }
        }

        if (idValue == -1) return false;

        values.add(idValue); // ID is the last parameter for WHERE id = ?
        String sql = "UPDATE " + tableName + " SET " + String.join(", ", setClauses) + " WHERE id = ?";

        return executeUpdate(sql, values.toArray()) > 0;
    }

    /**
     * Delete entity by id
     */
    public boolean deleteById(int id) {
        String sql = "DELETE FROM " + tableName + " WHERE id = ?";
        return executeUpdate(sql, id) > 0;
    }

    /**
     * Executes arbitrary update/insert/delete query.
     */
    protected int executeUpdate(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = createPreparedStatement(conn, sql, params)) {
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Helper mapping objects to PreparedStatement params cleanly.
     */
    private PreparedStatement createPreparedStatement(Connection conn, String sql, Object... params) throws SQLException {
        // Return generated keys is useful for inserts
        PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
        }
        return stmt;
    }
}
