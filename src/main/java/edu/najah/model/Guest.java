package edu.najah.model;

import java.util.Optional;

public class Guest {

    private final String id;
    private String name;
    private Email email;
    private MembershipLevel membershipLevel;
    private String phoneNumber; // optional

    public Guest(String id, String name, Email email, MembershipLevel membershipLevel) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest ID is required");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest name is required");
        }
        if (email == null) {
            throw new IllegalArgumentException("Guest email is required");
        }
        if (membershipLevel == null) {
            throw new IllegalArgumentException("Membership level is required");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.email = email;
        this.membershipLevel = membershipLevel;
    }

    public Guest(String id, String name, Email email, MembershipLevel membershipLevel, String phoneNumber) {
        this(id, name, email, membershipLevel);
        this.phoneNumber = normalizePhone(phoneNumber);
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

    public MembershipLevel getMembershipLevel() {
        return membershipLevel;
    }

    public void setMembershipLevel(MembershipLevel membershipLevel) {
        if (membershipLevel == null) {
            throw new IllegalArgumentException("Membership level is required");
        }
        this.membershipLevel = membershipLevel;
    }

    public Optional<String> getPhoneNumber() {
        return Optional.ofNullable(phoneNumber);
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = normalizePhone(phoneNumber);
    }

    private static String normalizePhone(String phone) {
        return (phone == null || phone.trim().isEmpty()) ? null : phone.trim();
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
        return id + " - " + name + " (" + membershipLevel + ")";
    }
}