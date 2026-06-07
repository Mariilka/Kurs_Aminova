package model;

public abstract class Person {
    private String fullName;
    private String phone;
    private String passport;

    public Person(String fullName, String phone, String passport) {
        this.fullName = fullName;
        this.phone = phone;
        this.passport = passport;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassport() { return passport; }
    public void setPassport(String passport) { this.passport = passport; }
}