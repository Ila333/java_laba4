package com.ila333;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class Department {
    private static final AtomicInteger idGenerator = new AtomicInteger(1);
    private final int id;
    private String name;

    public Department(String name) {
        this.id = idGenerator.getAndIncrement();
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Department{id=" + id + ", name='" + name + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Department that = (Department) o;
        return id == that.id && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}
