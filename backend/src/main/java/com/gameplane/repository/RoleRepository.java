package com.gameplane.repository;

import com.gameplane.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 角色数据访问接口
 * 继承JpaRepository，提供基本的CRUD操作
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * 根据角色名称查找角色
     * @param roleName 角色名称
     * @return 角色信息
     */
    Optional<Role> findByRoleName(String roleName);
    
    /**
     * 根据角色编码查找角色
     * @param roleCode 角色编码
     * @return 角色信息
     */
    Optional<Role> findByRoleCode(String roleCode);
    
    /**
     * 检查角色名称是否存在
     * @param roleName 角色名称
     * @return 是否存在
     */
    boolean existsByRoleName(String roleName);
    
    /**
     * 检查角色编码是否存在
     * @param roleCode 角色编码
     * @return 是否存在
     */
    boolean existsByRoleCode(String roleCode);
}
