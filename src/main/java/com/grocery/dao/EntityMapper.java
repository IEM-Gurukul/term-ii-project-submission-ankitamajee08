package com.grocery.dao;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Generic ORM Mapper responsible for mapping JDBC ResultSet to POJOs using reflection.
 */
public class EntityMapper<T> {

    private final Class<T> clazz;

    public EntityMapper(Class<T> clazz) {
        this.clazz = clazz;
    }

    /**
     * Maps a single row from ResultSet to an instance of T.
     */
    public T mapRow(ResultSet resultSet) throws SQLException {
        try {
            T instance = clazz.getDeclaredConstructor().newInstance();

            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true);
                
                String columnName = getColumnName(field);
                if (columnName != null) {
                    Object value = resultSet.getObject(columnName);
                    if (value != null) {
                        setFieldValue(instance, field, value);
                    }
                }
            }
            return instance;

        } catch (Exception e) {
            throw new SQLException("Failed to map ResultSet to " + clazz.getSimpleName(), e);
        }
    }

    /**
     * Maps all rows from ResultSet to a List of T.
     */
    public List<T> mapList(ResultSet resultSet) throws SQLException {
        List<T> list = new ArrayList<>();
        while (resultSet.next()) {
            list.add(mapRow(resultSet));
        }
        return list;
    }

    /**
     * Determines the database column name for a given field based on annotations or field name.
     */
    public String getColumnName(Field field) {
        if (field.isAnnotationPresent(Column.class)) {
            return field.getAnnotation(Column.class).name();
        } else if (field.isAnnotationPresent(Id.class)) {
            return "id"; // Default primary key column name
        }
        return null; // Ignore fields without mapping annotations
    }

    /**
     * Extracts the Table name from the class annotation.
     */
    public String getTableName() {
        if (clazz.isAnnotationPresent(Table.class)) {
            return clazz.getAnnotation(Table.class).name();
        }
        throw new RuntimeException("No @Table annotation found on " + clazz.getSimpleName());
    }

    /**
     * Helper to set field value and cast basic SQLite return types to Java types.
     */
    private void setFieldValue(T instance, Field field, Object value) throws IllegalAccessException {
        Class<?> fieldType = field.getType();

        // SQLite JDBC driver can sometimes return Integer for Boolean or Double for Float, etc.
        if (fieldType == Integer.class || fieldType == int.class) {
            value = ((Number) value).intValue();
        } else if (fieldType == Long.class || fieldType == long.class) {
            value = ((Number) value).longValue();
        } else if (fieldType == Double.class || fieldType == double.class) {
            value = ((Number) value).doubleValue();
        } else if (fieldType == Float.class || fieldType == float.class) {
            value = ((Number) value).floatValue();
        } else if (fieldType == Boolean.class || fieldType == boolean.class) {
            if (value instanceof Number) {
                value = ((Number) value).intValue() != 0;
            }
        } else if (fieldType == java.sql.Timestamp.class) {
            if (value instanceof Long) {
                value = new java.sql.Timestamp((Long) value);
            } else if (value instanceof String) {
                try {
                    // SQLite often stores timestamp as string "yyyy-MM-dd HH:mm:ss"
                    value = java.sql.Timestamp.valueOf((String) value);
                } catch (Exception e) {
                    value = null; // graceful fallback
                }
            }
        }
        
        field.set(instance, value);
    }
}
