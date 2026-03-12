package com.literatureresearch.user;

import org.springframework.stereotype.Service;

/**
 * 用户服务 - 简化版，提供当前用户 ID（可扩展为完整认证）
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 获取当前用户 ID（演示模式使用默认用户）
     */
    public Long getCurrentUserId() {
        return getOrCreateCurrentUser().getId();
    }

    /**
     * 确保用户存在（首次访问时创建默认用户）
     */
    public User getOrCreateCurrentUser() {
        return userRepository.findByUsername("default")
                .orElseGet(() -> userRepository.save(User.builder()
                        .username("default")
                        .displayName("默认用户")
                        .build()));
    }
}
