package ec.edu.uce.web.auth.application;

import java.util.List;

import ec.edu.uce.web.auth.application.representation.UserRepresentation;
import ec.edu.uce.web.auth.domain.User;
import ec.edu.uce.web.auth.infraestructure.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class UserService {
    @Inject
    UserRepository userRepository;

    // Método para obtener todos los usuarios
    public List<User> findAll() {
        return userRepository.findAll().list();
    }

    // Método para validar las credenciales de un usuario
    public UserRepresentation validateCredentials(String username, String password) {
        User user = userRepository.find("username", username).firstResult();
        if (user != null && user.getPassword().equals(password)) {
            return mapperToUser(user);
        }
        return null; // Retorna null si las credenciales no son válidas
    }

    private UserRepresentation mapperToUser(User user) {
        UserRepresentation userRepresentation = new UserRepresentation();
        userRepresentation.setId(user.getId());
        userRepresentation.setUsername(user.getUsername());
        userRepresentation.setPassword(user.getPassword());
        userRepresentation.setRole(user.getRole());
        return userRepresentation;
    }
}
