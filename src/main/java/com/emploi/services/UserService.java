package com.emploi.services;

import com.emploi.dao.UserDAO;
import com.emploi.models.User;
import com.emploi.utils.PasswordUtil;
import com.emploi.utils.SessionManager;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Business logic for user management: registration, login, and profile updates.
 */
public class UserService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Registers a new user after validating uniqueness.
     * @throws IllegalArgumentException if username/email already exist or inputs are invalid
     */
    public User register(String username, String email, String password, String fullName)
            throws SQLException {

        // ── Validation ────────────────────────────────────────
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Le nom d'utilisateur est requis.");
        if (email == null || !email.contains("@"))  throw new IllegalArgumentException("Email invalide.");
        if (password == null || password.length() < 6) throw new IllegalArgumentException("Le mot de passe doit faire au moins 6 caractères.");

        if (userDAO.findByUsername(username).isPresent())
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà pris.");
        if (userDAO.findByEmail(email).isPresent())
            throw new IllegalArgumentException("Cette adresse email est déjà utilisée.");

        // ── Build and persist user ────────────────────────────
        User user = new User();
        user.setUsername(username.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setFullName(fullName != null ? fullName.trim() : "");

        return userDAO.save(user);
    }

    /**
     * Authenticates a user by username/email + password.
     * Sets the logged-in user in the SessionManager on success.
     * @return the authenticated User
     * @throws IllegalArgumentException if credentials are wrong
     */
    public User login(String usernameOrEmail, String password) throws SQLException {
        Optional<User> optUser = userDAO.findByUsername(usernameOrEmail);
        if (optUser.isEmpty()) {
            optUser = userDAO.findByEmail(usernameOrEmail);
        }

        User user = optUser.orElseThrow(() ->
                new IllegalArgumentException("Identifiants incorrects."));

        if (!PasswordUtil.verify(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Identifiants incorrects.");
        }

        SessionManager.getInstance().setCurrentUser(user);
        return user;
    }

    /** Logs out the current user. */
    public void logout() {
        SessionManager.getInstance().logout();
    }

    /**
     * Updates profile information of the current user.
     */
    public void updateProfile(User user) throws SQLException {
        if (user.getFullName() == null || user.getFullName().isBlank())
            throw new IllegalArgumentException("Le nom complet est requis.");
        userDAO.updateProfile(user);
        // refresh session
        SessionManager.getInstance().setCurrentUser(user);
    }

    /**
     * Changes the password of the current user.
     */
    public void changePassword(User user, String currentPassword, String newPassword)
            throws SQLException {

        if (!PasswordUtil.verify(currentPassword, user.getPasswordHash()))
            throw new IllegalArgumentException("Mot de passe actuel incorrect.");
        if (newPassword == null || newPassword.length() < 6)
            throw new IllegalArgumentException("Le nouveau mot de passe doit faire au moins 6 caractères.");

        String newHash = PasswordUtil.hash(newPassword);
        userDAO.updatePassword(user.getId(), newHash);
        user.setPasswordHash(newHash);
        SessionManager.getInstance().setCurrentUser(user);
    }
}
