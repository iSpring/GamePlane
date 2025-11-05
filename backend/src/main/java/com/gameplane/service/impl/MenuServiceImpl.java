package com.gameplane.service.impl;

import com.gameplane.entity.Menu;
import com.gameplane.repository.MenuRepository;
import com.gameplane.service.MenuService;
import com.gameplane.vo.MenuVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单服务实现类
 * 实现菜单的增删改查、树形结构处理和权限关联等核心业务逻辑
 */
@Slf4j
@Service
@Transactional
public class MenuServiceImpl implements MenuService {
    
    @Autowired
    private MenuRepository menuRepository;
    
    /**
     * 创建菜单
     */
    @Override
    public Menu createMenu(MenuVo menuVo) {
        // 检查菜单名称是否存在
        Assert.isTrue(!existsByMenuName(menuVo.getMenuName()), "菜单名称已存在");
        
        // 检查菜单编码是否存在
        Assert.isTrue(!existsByMenuCode(menuVo.getMenuCode()), "菜单编码已存在");
        
        // 创建菜单对象
        Menu menu = new Menu();
        BeanUtils.copyProperties(menuVo, menu);
        
        // 设置父菜单ID默认值
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        
        // 设置排序默认值
        if (menu.getSortOrder() == null) {
            menu.setSortOrder(0);
        }
        
        // 设置状态默认值
        if (menu.getStatus() == null) {
            menu.setStatus(1);
        }
        
        // 设置可见性默认值
        if (menu.getVisible() == null) {
            menu.setVisible(1);
        }
        
        // 设置类型默认值
        if (menu.getType() == null) {
            menu.setType(1);
        }
        
        // 保存菜单
        return menuRepository.save(menu);
    }
    
    /**
     * 更新菜单
     */
    @Override
    public Menu updateMenu(Long id, MenuVo menuVo) {
        // 根据ID查找菜单
        Menu menu = findMenuById(id);
        Assert.notNull(menu, "菜单不存在");
        
        // 检查菜单名称是否存在（排除当前菜单）
        if (!menu.getMenuName().equals(menuVo.getMenuName()) && existsByMenuName(menuVo.getMenuName())) {
            throw new IllegalArgumentException("菜单名称已存在");
        }
        
        // 检查菜单编码是否存在（排除当前菜单）
        if (!menu.getMenuCode().equals(menuVo.getMenuCode()) && existsByMenuCode(menuVo.getMenuCode())) {
            throw new IllegalArgumentException("菜单编码已存在");
        }
        
        // 检查是否将自己设置为父菜单
        if (id.equals(menuVo.getParentId())) {
            throw new IllegalArgumentException("不能将自己设置为父菜单");
        }
        
        // 更新菜单信息
        BeanUtils.copyProperties(menuVo, menu);
        
        // 保存菜单
        return menuRepository.save(menu);
    }
    
    /**
     * 删除菜单
     */
    @Override
    public boolean deleteMenu(Long id) {
        // 检查菜单是否存在
        Menu menu = findMenuById(id);
        Assert.notNull(menu, "菜单不存在");
        
        // 检查是否有子菜单
        List<Menu> children = findMenusByParentId(id);
        if (!children.isEmpty()) {
            throw new IllegalArgumentException("存在子菜单，不能直接删除");
        }
        
        // 删除菜单
        menuRepository.delete(menu);
        return true;
    }
    
    /**
     * 批量删除菜单
     */
    @Override
    public boolean batchDeleteMenu(List<Long> ids) {
        Assert.notEmpty(ids, "菜单ID列表不能为空");
        
        // 检查每个菜单是否存在及是否有子菜单
        for (Long id : ids) {
            Menu menu = findMenuById(id);
            Assert.notNull(menu, "菜单不存在: " + id);
            
            List<Menu> children = findMenusByParentId(id);
            if (!children.isEmpty()) {
                throw new IllegalArgumentException("菜单存在子菜单，不能直接删除: " + id);
            }
        }
        
        // 批量删除菜单
        menuRepository.deleteAllById(ids);
        return true;
    }
    
    /**
     * 根据ID查找菜单
     */
    @Override
    public Menu findMenuById(Long id) {
        Assert.notNull(id, "菜单ID不能为空");
        return menuRepository.findById(id).orElse(null);
    }
    
    /**
     * 根据编码查找菜单
     */
    @Override
    public Menu findMenuByCode(String menuCode) {
        Assert.notBlank(menuCode, "菜单编码不能为空");
        return menuRepository.findByMenuCode(menuCode).orElse(null);
    }
    
    /**
     * 获取所有菜单列表
     */
    @Override
    public List<Menu> findAllMenus() {
        return menuRepository.findAllByParentIdOrderBySortOrderAsc(0L);
    }
    
    /**
     * 根据父ID获取子菜单列表
     */
    @Override
    public List<Menu> findMenusByParentId(Long parentId) {
        if (parentId == null) {
            parentId = 0L;
        }
        return menuRepository.findAllByParentIdOrderBySortOrderAsc(parentId);
    }
    
    /**
     * 获取菜单树形结构
     */
    @Override
    public List<Menu> getMenuTree() {
        return buildMenuTree(0L);
    }
    
    /**
     * 根据父ID获取菜单树形结构
     */
    @Override
    public List<Menu> getMenuTreeByParentId(Long parentId) {
        if (parentId == null) {
            parentId = 0L;
        }
        return buildMenuTree(parentId);
    }
    
    /**
     * 递归构建菜单树形结构
     * @param parentId 父菜单ID
     * @return 菜单树形结构
     */
    private List<Menu> buildMenuTree(Long parentId) {
        // 获取父菜单下的所有子菜单
        List<Menu> menus = menuRepository.findAllByParentIdOrderBySortOrderAsc(parentId);
        
        // 递归处理每个子菜单
        for (Menu menu : menus) {
            // 获取子菜单的子菜单
            List<Menu> children = buildMenuTree(menu.getId());
            if (!children.isEmpty()) {
                menu.setChildren(children);
            }
        }
        
        return menus;
    }
    
    /**
     * 获取用户的菜单权限
     */
    @Override
    public List<Menu> getUserMenus(String username) {
        // TODO: 根据用户名获取用户角色和权限，然后过滤菜单
        // 这里先返回所有菜单，实际开发中需要根据用户权限过滤
        return getMenuTree();
    }
    
    /**
     * 获取用户的菜单权限树形结构
     */
    @Override
    public List<Menu> getUserMenuTree(String username) {
        // TODO: 根据用户名获取用户角色和权限，然后过滤菜单
        // 这里先返回所有菜单树形结构，实际开发中需要根据用户权限过滤
        return getMenuTree();
    }
    
    /**
     * 启用/禁用菜单
     */
    @Override
    public boolean updateMenuStatus(Long id, Integer status) {
        Assert.notNull(id, "菜单ID不能为空");
        Assert.notNull(status, "菜单状态不能为空");
        Assert.isTrue(status == 0 || status == 1, "菜单状态只能是0或1");
        
        // 检查菜单是否存在
        Menu menu = findMenuById(id);
        Assert.notNull(menu, "菜单不存在");
        
        // 更新菜单状态
        menu.setStatus(status);
        menuRepository.save(menu);
        
        // 递归更新子菜单状态
        updateChildrenMenuStatus(id, status);
        
        return true;
    }
    
    /**
     * 递归更新子菜单状态
     * @param parentId 父菜单ID
     * @param status 状态
     */
    private void updateChildrenMenuStatus(Long parentId, Integer status) {
        List<Menu> children = findMenusByParentId(parentId);
        for (Menu child : children) {
            child.setStatus(status);
            menuRepository.save(child);
            updateChildrenMenuStatus(child.getId(), status);
        }
    }
    
    /**
     * 显示/隐藏菜单
     */
    @Override
    public boolean updateMenuVisible(Long id, Integer visible) {
        Assert.notNull(id, "菜单ID不能为空");
        Assert.notNull(visible, "菜单可见性不能为空");
        Assert.isTrue(visible == 0 || visible == 1, "菜单可见性只能是0或1");
        
        // 检查菜单是否存在
        Menu menu = findMenuById(id);
        Assert.notNull(menu, "菜单不存在");
        
        // 更新菜单可见性
        menu.setVisible(visible);
        menuRepository.save(menu);
        
        return true;
    }
    
    /**
     * 检查菜单名称是否存在
     */
    @Override
    public boolean existsByMenuName(String menuName) {
        Assert.notBlank(menuName, "菜单名称不能为空");
        return menuRepository.existsByMenuName(menuName);
    }
    
    /**
     * 检查菜单编码是否存在
     */
    @Override
    public boolean existsByMenuCode(String menuCode) {
        Assert.notBlank(menuCode, "菜单编码不能为空");
        return menuRepository.existsByMenuCode(menuCode);
    }
    
    /**
     * 菜单排序
     */
    @Override
    public boolean sortMenus(Map<Long, Integer> sortMap) {
        Assert.notEmpty(sortMap, "菜单排序信息不能为空");
        
        // 批量更新菜单排序
        sortMap.forEach((id, sortOrder) -> {
            Menu menu = findMenuById(id);
            Assert.notNull(menu, "菜单不存在: " + id);
            menu.setSortOrder(sortOrder);
            menuRepository.save(menu);
        });
        
        return true;
    }
}
