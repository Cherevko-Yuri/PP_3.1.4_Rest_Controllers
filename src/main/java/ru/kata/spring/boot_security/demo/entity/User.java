package ru.kata.spring.boot_security.demo.entity;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;

@Entity
@Table(name = "users")
public class User implements UserDetails {

    public User() {
    }

    public User(String name, String surname, int age, @Email String email) {
        this.name = name;
        this.surname = surname;
        this.age = age;
        this.email = email;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name")
    @NotEmpty(message = "Имя не должно быть пустым")
    @Size(min = 2, max = 30, message = "Имя заданно некорректно")
    private String name;

    @Column(name = "surname")
    @NotEmpty(message = "Фамилия не должно быть пустым")
    @Size(min = 2, max = 30, message = "Фамилия заданна некорректно")
    private String surname;

    @Column(name = "email")
    @Email(message = "почта введена некорректно")
    private String email;

    @Column(name = "age")
    @Min(value = 0, message = "Возраст не может быть отрицательным")
    private int age;

    @Column(name = "login", unique = true)
    @NotEmpty
    @Size(min = 2, max = 30)
    private String login;

    @Column(name = "password")
    @NotEmpty
    @Size(min = 4, max = 60)
    private String password;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "users_role", joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn (name = "role_id"))
    private Collection<Role> roles;

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }
    public void setSurname(String surname) {
        this.surname = surname;
    }

    public int getAge() {
        return age;
    }
    public void setAge(int age) {
        this.age = age;
    }

    public @Email String getEmail() {
        return email;
    }
    public void setEmail(@Email String email) {
        this.email = email;
    }

    public Collection<Role> getRoles() {
        return roles;
    }
    public void setRoles(Collection <Role> roles) {
        this.roles = roles;
    }

    public void setPassword (String password) {
        this.password = password;
    }

    public String getLogin() {
        return login;
    }
    public void setLogin(String login) {
        this.login = login;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return login;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public String toString () {
        return "User - [ID: " + id + ", Name: " + name + ", Surname: " + surname + ", Age: " + age + ", Email: " + email + " ]";
    }
}
