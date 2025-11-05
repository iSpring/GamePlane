package com.gameplane.controller;

import com.gameplane.entity.Menu;
import com.gameplane.service.MenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单管理控制器
 * 处理菜单的增删改查、树形结构展示等API请求
 */
@Slf4j
@RestController
@RequestMapping("/menu")
@Api(tags = "菜单管理接口")
public class MenuController {
    
    @Autowired
    private MenuService menuService;
    
    /**
     * 创建菜单
     * @param menu 菜单信息
     * @return 创建结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('menu:create')")
    @ApiOperation("创建菜单")
    public ResponseEntity<Map<String, Object>> createMenu(
            @ApiParam("菜单信息") @Valid @RequestBody Menu menu) {
        
        log.info("创建菜单请求: {}", menu.getName());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            Menu createdMenu = menuService.createMenu(menu);
            
            result.put("success", true);
            result.put("message", "菜单创建成功");
            result.put("menu", createdMenu);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("创建菜单失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }
    
    /**
     * 更新菜单
     * @param id 菜单ID
     * @param menu 菜单信息
     * @return 更新结果
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('menu:update')")
    @ApiOperation("更新菜单")
    public ResponseEntity<Map<String, Object>> updateMenu(
            @ApiParam("菜单ID") @PathVariable Long id,
            @ApiParam("菜单信息") @Valid @RequestBody Menu menu) {
        
        log.info("更新菜单请求: {}, {}", id, menu.getName());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            Menu updatedMenu = menuService.updateMenu(id, menu);
            
            if (updatedMenu != null) {
                result.put("success", true);
                result.put("message", "菜单更新成功");
                result.put("menu", updatedMenu);
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "菜单不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
            }
        } catch (Exception e) {
            log.error("更新菜单失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }
    
    /**
     * 删除菜单
     * @param id 菜单ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('menu:delete')")
    @ApiOperation("删除菜单")
    public ResponseEntity<Map<String, Object>> deleteMenu(
            @ApiParam("菜单ID") @PathVariable Long id) {
        
        log.info("删除菜单请求: {}", id);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean deleted = menuService.deleteMenu(id);
            
            if (deleted) {
                result.put("success", true);
                result.put("message", "菜单删除成功");
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "菜单不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
            }
        } catch (Exception e) {
            log.error("删除菜单失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }
    
    /**
     * 批量删除菜单
     * @param ids 菜单ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('menu:delete')")
    @ApiOperation("批量删除菜单")
    public ResponseEntity<Map<String, Object>> batchDeleteMenus(
            @ApiParam("菜单ID列表") @RequestBody List<Long> ids) {
        
        log.info("批量删除菜单请求: {}", ids);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            menuService.batchDeleteMenus(ids);
            
            result.put("success", true);
            result.put("message", "菜单批量删除成功");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("批量删除菜单失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }
    
    /**
     * 获取菜单详情
     * @param id 菜单ID
     * @return 菜单详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('menu:view')")
    @ApiOperation("获取菜单详情")
    public ResponseEntity<Map<String, Object>> getMenuById(
            @ApiParam("菜单ID") @PathVariable Long id) {
        
        log.info("获取菜单详情请求: {}", id);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            Menu menu = menuService.getMenuById(id);
            
            if (menu != null) {
                result.put("success", true);
                result.put("message", "获取菜单详情成功");
                result.put("menu", menu);
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "菜单不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
            }
        } catch (Exception e) {
            log.error("获取菜单详情失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 获取所有菜单列表
     * @return 菜单列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('menu:view')")
    @ApiOperation("获取所有菜单列表")
    public ResponseEntity<Map<String, Object>> getAllMenus() {
        
        log.info("获取所有菜单列表请求");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Menu> menus = menuService.getAllMenus();
            
            result.put("success", true);
            result.put("message", "获取所有菜单列表成功");
            result.put("menus", menus);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("获取所有菜单列表失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 获取菜单树形结构
     * @return 菜单树形结构
     */
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('menu:view')")
    @ApiOperation("获取菜单树形结构")
    public ResponseEntity<Map<String, Object>> getMenuTree() {
        
        log.info("获取菜单树形结构请求");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Menu> menuTree = menuService.getMenuTree();
            
            result.put("success", true);
            result.put("message", "获取菜单树形结构成功");
            result.put("menuTree", menuTree);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("获取菜单树形结构失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 获取当前用户的菜单树形结构
     * @return 当前用户的菜单树形结构
     */
    @GetMapping("/current-user/tree")
    @ApiOperation("获取当前用户的菜单树形结构")
    public ResponseEntity<Map<String, Object>> getCurrentUserMenuTree() {
        
        log.info("获取当前用户的菜单树形结构请求");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Menu> menuTree = menuService.getCurrentUserMenuTree();
            
            result.put("success", true);
            result.put("message", "获取当前用户的菜单树形结构成功");
            result.put("menuTree", menuTree);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("获取当前用户的菜单树形结构失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 更新菜单状态
     * @param id 菜单ID
     * @param status 状态
     * @return 更新结果
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('menu:update')")
    @ApiOperation("更新菜单状态")
    public ResponseEntity<Map<String, Object>> updateMenuStatus(
            @ApiParam("菜单ID") @PathVariable Long id,
            @ApiParam("状态") @RequestParam Integer status) {
        
        log.info("更新菜单状态请求: {}, {}", id, status);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            Menu updatedMenu = menuService.updateMenuStatus(id, status);
            
            if (updatedMenu != null) {
                result.put("success", true);
                result.put("message", "菜单状态更新成功");
                result.put("menu", updatedMenu);
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "菜单不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
            }
        } catch (Exception e) {
            log.error("更新菜单状态失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }
    
    /**
     * 更新菜单显示状态
     * @param id 菜单ID
     * @param visible 显示状态
     * @return 更新结果
     */
    @PutMapping("/{id}/visible")
    @PreAuthorize("hasAuthority('menu:update')")
    @ApiOperation("更新菜单显示状态")
    public ResponseEntity<Map<String, Object>> updateMenuVisible(
            @ApiParam("菜单ID") @PathVariable Long id,
            @ApiParam("显示状态") @RequestParam Boolean visible) {
        
        log.info("更新菜单显示状态请求: {}, {}", id, visible);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            Menu updatedMenu = menuService.updateMenuVisible(id, visible);
            
            if (updatedMenu != null) {
                result.put("success", true);
                result.put("message", "菜单显示状态更新成功");
                result.put("menu", updatedMenu);
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "菜单不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
            }
        } catch (Exception e) {
            log.error("更新菜单显示状态失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }
}
