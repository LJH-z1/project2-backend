package ljw.back.service;

import ljw.back.entity.User;
import ljw.back.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public Map<String, Object> register(String username, String password, String firstName, 
                                       String lastName, String email, String profileImage) {
        Map<String, Object> result = new HashMap<>();
        
        if (userRepository.existsByUsername(username)) {
            result.put("success", false);
            result.put("message", "Username already exists");
            return result;
        }
        
        if (userRepository.existsByEmail(email)) {
            result.put("success", false);
            result.put("message", "Email already registered");
            return result;
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // 实际项目中应该加密
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        // 如果没有提供头像，使用默认头像
        if (profileImage == null || profileImage.trim().isEmpty()) {
            profileImage = "https://ui-avatars.com/api/?name=" + firstName + "+" + lastName + "&background=277ce7&color=fff&size=200";
        }
        user.setProfileImage(profileImage);
        user.setRole(User.UserRole.READER); // 默认角色为READER
        userRepository.save(user);
        
        result.put("success", true);
        result.put("message", "Registration successful");
        return result;
    }

    public Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getPassword().equals(password)) {
                result.put("success", true);
                result.put("message", "Login successful");
                result.put("username", username);
                result.put("userId", user.getId());
                result.put("role", user.getRole().name());
                result.put("firstName", user.getFirstName());
                result.put("lastName", user.getLastName());
                result.put("email", user.getEmail());
                result.put("profileImage", user.getProfileImage());
            } else {
                result.put("success", false);
                result.put("message", "Invalid username or password");
            }
        } else {
            result.put("success", false);
            result.put("message", "Invalid username or password");
        }
        
        return result;
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Map<String, Object> updateUserRole(Long userId, User.UserRole newRole) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setRole(newRole);
            userRepository.save(user);
            result.put("success", true);
            result.put("message", "User role updated successfully");
        } else {
            result.put("success", false);
            result.put("message", "User not found");
        }
        
        return result;
    }

    public Map<String, Object> deleteUser(Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // 防止删除管理员账号（可选：可以允许删除，但至少保留一个管理员）
            // 这里暂时允许删除任何用户，包括管理员
            userRepository.delete(user);
            result.put("success", true);
            result.put("message", "User deleted successfully");
        } else {
            result.put("success", false);
            result.put("message", "User not found");
        }
        
        return result;
    }

    public Map<String, Object> updateProfileImage(Long userId, String profileImageUrl) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setProfileImage(profileImageUrl);
            userRepository.save(user);
            result.put("success", true);
            result.put("message", "Profile image updated successfully");
            result.put("profileImage", profileImageUrl);
        } else {
            result.put("success", false);
            result.put("message", "User not found");
        }
        
        return result;
    }
}

