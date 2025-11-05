package com.gameplane.repository;

import com.gameplane.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 菜单数据访问接口
 * 继承JpaRepository，提供基本的CRUD操作
 */
@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {
    
    /**
     * 根据父菜单ID查找子菜单
     * @param parentId 父菜单ID
     * @return 子菜单列表
     */
    List<Menu> findByParentId(Long parentId);
    
    /**
     * 根据父菜单ID查找子菜单，并按排序顺序升序排列
     * @param parentId 父菜单ID
     * @return 排序后的子菜单列表
     */
    List<Menu> findAllByParentIdOrderBySortOrderAsc(Long parentId);
    
    /**
     * 根据菜单编码查找菜单
     * @param menuCode 菜单编码
     * @return 菜单信息
     */
    Optional<Menu> findByMenuCode(String menuCode);
    
    /**
     * 检查菜单名称是否存在
     * @param menuName 菜单名称
     * @return 是否存在
     */
    boolean existsByMenuName(String menuName);
    
    /**
     * 检查菜单编码是否存在
     * @param menuCode 菜单编码
     * @return 是否存在
     */
    boolean existsByMenuCode(String menuCode);
    
    /**
     * 根据菜单状态查找菜单
     * @param status 菜单状态（0-禁用，1-启用）
     * @return 菜单列表
     */
    List<Menu> findByStatus(Integer status);
    
    /**
     * 根据菜单可见性查找菜单
     * @param visible 菜单可见性（0-隐藏，1-显示）
     * @return 菜单列表
     */
    List<Menu> findByVisible(Integer visible);
}
