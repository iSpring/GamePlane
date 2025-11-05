package com.gameplane.repository;

import com.gameplane.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 权限数据访问接口
 * 继承JpaRepository，提供基本的CRUD操作
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    
    /**
     * 根据权限编码查找权限
     * @param permissionCode 权限编码
     * @return 权限信息
     */
    Optional<Permission> findByPermissionCode(String permissionCode);
    
    /**
     * 检查权限编码是否存在
     * @param permissionCode 权限编码
     * @return 是否存在
     */
    boolean existsByPermissionCode(String permissionCode);
    
    /**
     * 根据菜单ID查找权限
     * @param menuId 菜单ID
     * @return 权限列表
     */
    List<Permission> findByMenuId(Long menuId);
    
    /**
     * 根据权限类型查找权限
     * @param type 权限类型（1-菜单权限，2-按钮权限）
     * @return 权限列表
     */
    List<Permission> findByType(Integer type);
}
