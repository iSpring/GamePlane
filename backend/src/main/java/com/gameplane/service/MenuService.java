package com.gameplane.service;

import com.gameplane.entity.Menu;
import com.gameplane.vo.MenuVo;

import java.util.List;
import java.util.Map;

/**
 * 菜单服务接口
 * 定义菜单的增删改查、树形结构处理和权限关联等核心业务逻辑
 */
public interface MenuService {
    
    /**
     * 创建菜单
     * @param menuVo 菜单信息
     * @return 菜单信息
     */
    Menu createMenu(MenuVo menuVo);
    
    /**
     * 更新菜单
     * @param id 菜单ID
     * @param menuVo 菜单信息
     * @return 菜单信息
     */
    Menu updateMenu(Long id, MenuVo menuVo);
    
    /**
     * 删除菜单
     * @param id 菜单ID
     * @return 是否删除成功
     */
    boolean deleteMenu(Long id);
    
    /**
     * 批量删除菜单
     * @param ids 菜单ID列表
     * @return 是否删除成功
     */
    boolean batchDeleteMenu(List<Long> ids);
    
    /**
     * 根据ID查找菜单
     * @param id 菜单ID
     * @return 菜单信息
     */
    Menu findMenuById(Long id);
    
    /**
     * 根据编码查找菜单
     * @param menuCode 菜单编码
     * @return 菜单信息
     */
    Menu findMenuByCode(String menuCode);
    
    /**
     * 获取所有菜单列表
     * @return 菜单列表
     */
    List<Menu> findAllMenus();
    
    /**
     * 根据父ID获取子菜单列表
     * @param parentId 父菜单ID
     * @return 子菜单列表
     */
    List<Menu> findMenusByParentId(Long parentId);
    
    /**
     * 获取菜单树形结构
     * @return 菜单树形结构
     */
    List<Menu> getMenuTree();
    
    /**
     * 根据父ID获取菜单树形结构
     * @param parentId 父菜单ID
     * @return 菜单树形结构
     */
    List<Menu> getMenuTreeByParentId(Long parentId);
    
    /**
     * 获取用户的菜单权限
     * @param username 用户名
     * @return 用户菜单列表
     */
    List<Menu> getUserMenus(String username);
    
    /**
     * 获取用户的菜单权限树形结构
     * @param username 用户名
     * @return 用户菜单树形结构
     */
    List<Menu> getUserMenuTree(String username);
    
    /**
     * 启用/禁用菜单
     * @param id 菜单ID
     * @param status 状态（0-禁用，1-启用）
     * @return 是否操作成功
     */
    boolean updateMenuStatus(Long id, Integer status);
    
    /**
     * 显示/隐藏菜单
     * @param id 菜单ID
     * @param visible 可见性（0-隐藏，1-显示）
     * @return 是否操作成功
     */
    boolean updateMenuVisible(Long id, Integer visible);
    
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
     * 菜单排序
     * @param sortMap 菜单ID和排序值的映射
     * @return 是否排序成功
     */
    boolean sortMenus(Map<Long, Integer> sortMap);
}
