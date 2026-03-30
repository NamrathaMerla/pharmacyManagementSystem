package com.capg.pharma.authservice.model;

import jakarta.persistence.*;
import java.util.Set;

/*
 * User Class
 *
 * JPA entity representing a registered user in the pharmacy platform.
 * Stored in the users table in auth_db.
 * Roles are stored in a separate user_roles collection table.
 * Passwords are stored as BCrypt hashes — never in plain text.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    private Set<Role> roles;

    /* Method: getId
     * Description: Returns the user's primary key.
     * @return the auto-generated user ID
     */
    public Long getId() { return id; }

    /* Method: setId
     * Description: Sets the user's primary key.
     * @param id - the primary key to set
     */
    public void setId(Long id) { this.id = id; }

    /* Method: getName
     * Description: Returns the user's display name.
     * @return the user's full name
     */
    public String getName() { return name; }

    /* Method: setName
     * Description: Sets the user's display name.
     * @param name - the display name to set
     */
    public void setName(String name) { this.name = name; }

    /* Method: getEmail
     * Description: Returns the user's email address used for login.
     * @return the user's email
     */
    public String getEmail() { return email; }

    /* Method: setEmail
     * Description: Sets the user's email address.
     * @param email - the email address to set
     */
    public void setEmail(String email) { this.email = email; }

    /* Method: getPassword
     * Description: Returns the BCrypt-hashed password.
     * @return the hashed password string
     */
    public String getPassword() { return password; }

    /* Method: setPassword
     * Description: Sets the BCrypt-hashed password.
     * @param password - the hashed password to store
     */
    public void setPassword(String password) { this.password = password; }

    /* Method: getRoles
     * Description: Returns the set of roles assigned to this user.
     * @return set of Role enum values
     */
    public Set<Role> getRoles() { return roles; }

    /* Method: setRoles
     * Description: Sets the roles assigned to this user.
     * @param roles - the roles to assign
     */
    public void setRoles(Set<Role> roles) { this.roles = roles; }
}
