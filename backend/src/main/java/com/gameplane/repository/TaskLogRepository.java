package com.gameplane.repository;

import com.gameplane.entity.TaskLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务日志数据访问接口
 * 继承JpaRepository，提供基本的CRUD操作
 */
@Repository
public interface TaskLogRepository extends JpaRepository<TaskLog, Long> {
    
    /**
     * 根据任务名称模糊查找任务日志
     * @param taskName 任务名称
     * @return 任务日志列表
     */
    List<TaskLog> findByTaskNameContaining(String taskName);
    
    /**
     * 根据任务状态查找任务日志
     * @param status 任务状态（0-待执行，1-成功，2-失败，3-执行中）
     * @return 任务日志列表
     */
    List<TaskLog> findByStatus(Integer status);
    
    /**
     * 根据执行人查找任务日志
     * @param executor 执行人
     * @return 任务日志列表
     */
    List<TaskLog> findByExecutor(String executor);
    
    /**
     * 根据执行时间范围查找任务日志
     * @param start 开始时间
     * @param end 结束时间
     * @return 任务日志列表
     */
    List<TaskLog> findByExecuteTimeBetween(LocalDateTime start, LocalDateTime end);
    
    /**
     * 根据任务名称和状态查找任务日志
     * @param taskName 任务名称
     * @param status 任务状态
     * @return 任务日志列表
     */
    List<TaskLog> findByTaskNameContainingAndStatus(String taskName, Integer status);
    
    /**
     * 根据任务名称和执行人查找任务日志
     * @param taskName 任务名称
     * @param executor 执行人
     * @return 任务日志列表
     */
    List<TaskLog> findByTaskNameContainingAndExecutor(String taskName, String executor);
    
    /**
     * 根据任务状态和执行人查找任务日志
     * @param status 任务状态
     * @param executor 执行人
     * @return 任务日志列表
     */
    List<TaskLog> findByStatusAndExecutor(Integer status, String executor);
    
    /**
     * 根据任务名称、状态和执行人查找任务日志
     * @param taskName 任务名称
     * @param status 任务状态
     * @param executor 执行人
     * @return 任务日志列表
     */
    List<TaskLog> findByTaskNameContainingAndStatusAndExecutor(String taskName, Integer status, String executor);
    
    /**
     * 根据任务名称和执行时间范围查找任务日志
     * @param taskName 任务名称
     * @param start 开始时间
     * @param end 结束时间
     * @return 任务日志列表
     */
    List<TaskLog> findByTaskNameContainingAndExecuteTimeBetween(String taskName, LocalDateTime start, LocalDateTime end);
    
    /**
     * 根据任务状态和执行时间范围查找任务日志
     * @param status 任务状态
     * @param start 开始时间
     * @param end 结束时间
     * @return 任务日志列表
     */
    List<TaskLog> findByStatusAndExecuteTimeBetween(Integer status, LocalDateTime start, LocalDateTime end);
    
    /**
     * 根据执行人和执行时间范围查找任务日志
     * @param executor 执行人
     * @param start 开始时间
     * @param end 结束时间
     * @return 任务日志列表
     */
    List<TaskLog> findByExecutorAndExecuteTimeBetween(String executor, LocalDateTime start, LocalDateTime end);
    
    /**
     * 根据任务名称、状态和执行时间范围查找任务日志
     * @param taskName 任务名称
     * @param status 任务状态
     * @param start 开始时间
     * @param end 结束时间
     * @return 任务日志列表
     */
    List<TaskLog> findByTaskNameContainingAndStatusAndExecuteTimeBetween(String taskName, Integer status, LocalDateTime start, LocalDateTime end);
    
    /**
     * 根据任务名称、执行人和执行时间范围查找任务日志
     * @param taskName 任务名称
     * @param executor 执行人
     * @param start 开始时间
     * @param end 结束时间
     * @return 任务日志列表
     */
    List<TaskLog> findByTaskNameContainingAndExecutorAndExecuteTimeBetween(String taskName, String executor, LocalDateTime start, LocalDateTime end);
    
    /**
     * 根据任务状态、执行人和执行时间范围查找任务日志
     * @param status 任务状态
     * @param executor 执行人
     * @param start 开始时间
     * @param end 结束时间
     * @return 任务日志列表
     */
    List<TaskLog> findByStatusAndExecutorAndExecuteTimeBetween(Integer status, String executor, LocalDateTime start, LocalDateTime end);
    
    /**
     * 根据任务名称、状态、执行人和执行时间范围查找任务日志
     * @param taskName 任务名称
     * @param status 任务状态
     * @param executor 执行人
     * @param start 开始时间
     * @param end 结束时间
     * @return 任务日志列表
     */
    List<TaskLog> findByTaskNameContainingAndStatusAndExecutorAndExecuteTimeBetween(String taskName, Integer status, String executor, LocalDateTime start, LocalDateTime end);
}
