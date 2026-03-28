package com.grocery.model;

import com.grocery.dao.Column;
import com.grocery.dao.Id;
import com.grocery.dao.Table;

@Table(name = "categories")
public class Category {

    @Id
    @Column(name = "id")
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "icon_path")
    private String iconPath;

    public Category() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getIconPath() { return iconPath; }
    public void setIconPath(String iconPath) { this.iconPath = iconPath; }
}
