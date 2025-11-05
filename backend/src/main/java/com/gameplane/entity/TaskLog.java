package com.gameplane.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 任务日志实体类
 * 记录任务执行的完整信息，支持手动和定时任务
 */
@Data
@Entity
@Table(name = "sys_task_log")
@EntityListeners(AuditingEntityListener.class)
public class TaskLog implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 日志ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 任务名称
     */
    @NotBlank(message = "任务名称不能为空")
    @Size(max = 100, message = "任务名称长度不能超过100个字符")
    @Column(name = "task_name")
    private String taskName;

    /**
     * 任务唯一标识符
     */
    @NotBlank(message = "任务ID不能为空")
    @Size(max = 50, message = "任务ID长度不能超过50个字符")
    @Column(name = "task_id")
    private String taskId;

    /**
     * 任务类型：1-手动触发，2-定时任务
     */
    @Column(name = "task_type")
    private Integer taskType = 1;

    /**
     * 执行时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "execute_time")
    private LocalDateTime executeTime;

    /**
     * 执行状态：0-待执行，1-成功，2-失败，3-执行中
     */
    private Integer status = 0;

    /**
     * 执行时长（毫秒）
     */
    private Long duration;

    /**
     * 执行人
     */
    @Size(max = 50, message = "执行人长度不能超过50个字符")
    private String executor;

    /**
     * 执行结果
     */
    @Column(columnDefinition = "TEXT")
    private String result;

    /**
     * 错误信息（异常堆栈）
     */
    @Column(columnDefinition = "TEXT")
    @Size(max = 2000, message = "错误信息长度不能超过2000个字符")
    private String errorInfo;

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
}
