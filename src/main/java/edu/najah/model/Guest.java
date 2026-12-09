package edu.najah.model;

public class Guest {

    private final String id;
    private String name;
    private Email email;
    private boolean vip;

    public Guest(String id, String name, Email email, boolean vip) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest ID is required");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest name is required");
        }
        if (email == null) {
            throw new IllegalArgumentException("Guest email is required");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.email = email;
        this.vip = vip;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest name is required");
        }
        this.name = name.trim();
    }

    public Email getEmail() {
        return email;
    }

    public void setEmail(Email email) {
        if (email == null) {
            throw new IllegalArgumentException("Guest email is required");
        }
        this.email = email;
    }

    public boolean isVip() {
        return vip;
    }

    public void setVip(boolean vip) {
        this.vip = vip;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Guest other = (Guest) o;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + email + ")";
    }
}