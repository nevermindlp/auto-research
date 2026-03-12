package com.literatureresearch.user;

import com.literatureresearch.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

/**
 * 用户实体（简化版，支持后续扩展认证）
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Column(unique = true, nullable = false, length = 100)
    private String username;

    @Column(length = 255)
    private String displayName;

    /** 用于匿名/会话用户的标识 */
    @Column(length = 64)
    private String sessionId;
}
