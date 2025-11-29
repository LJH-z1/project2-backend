package ljw.back.controller;

import ljw.back.entity.User;
import ljw.back.service.UserBadgeService;
import ljw.back.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserBadgeService userBadgeService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String firstName = request.get("firstName");
        String lastName = request.get("lastName");
        String email = request.get("email");
        String profileImage = request.get("profileImage");
        
        Map<String, Object> result = userService.register(
            username, password, firstName, lastName, email, profileImage
        );
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        Map<String, Object> result = userService.login(username, password);
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/badges")
    public ResponseEntity<Map<String, Object>> getUserBadges(@PathVariable Long id) {
        try {
            Map<String, Object> result = userBadgeService.getBadgeSummary(id);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException ex) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<Map<String, Object>> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String roleStr = request.get("role");
        User.UserRole role = User.UserRole.valueOf(roleStr.toUpperCase());
        Map<String, Object> result = userService.updateUserRole(id, role);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        Map<String, Object> result = userService.deleteUser(id);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/profile-image")
    public ResponseEntity<Map<String, Object>> updateProfileImage(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String profileImageUrl = request.get("profileImage");
        Map<String, Object> result = userService.updateProfileImage(id, profileImageUrl);
        return ResponseEntity.ok(result);
    }
}

