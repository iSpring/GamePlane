package com.gameplane.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜单实体类
 * 实现无限层级的树形菜单结构
 */
@Data
@Entity
@Table(name = "sys_menu")
@EntityListeners(AuditingEntityListener.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Menu implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 菜单ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 父菜单ID
     */
    @Column(name = "parent_id")
    private Long parentId = 0L;

    /**
     * 菜单名称
     */
    @NotBlank(message = "菜单名称不能为空")
    @Size(min = 2, max = 50, message = "菜单名称长度必须在2-50个字符之间")
    @Column(name = "menu_name")
    private String menuName;

    /**
     * 菜单编码
     */
    @NotBlank(message = "菜单编码不能为空")
    @Size(min = 2, max = 100, message = "菜单编码长度必须在2-100个字符之间")
    @Column(name = "menu_code")
    private String menuCode;

    /**
     * 菜单路径
     */
    private String path;

    /**
     * 菜单组件
     */
    private String component;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 菜单排序
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    /**
     * 菜单状态：0-禁用，1-启用
     */
    private Integer status = 1;

    /**
     * 菜单是否可见：0-隐藏，1-显示
     */
    private Integer visible = 1;

    /**
     * 菜单类型：1-目录，2-菜单，3-按钮
     */
    private Integer type = 1;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 创建时间
     */
    @CreatedDate
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @LastModifiedDate
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 子菜单列表（非数据库字段，用于树形结构展示）
     */
    @Transient
    private List<Menu> children = new ArrayList<>();

    /**
     * 菜单关联的权限列表
     */
    @OneToMany(mappedBy = "menu", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Permission> permissions = new ArrayList<>();

    /**
     * 添加子菜单
     */
    public void addChild(Menu child) {
        if (children == null) {
            children = new ArrayList<>();
        }
        children.add(child);
    }
}
