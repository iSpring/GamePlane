package com.gameplane.service;

import com.gameplane.entity.TaskLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.ByteArrayOutputStream;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 任务日志服务接口
 * 定义任务日志的业务逻辑方法
 */
public interface TaskLogService {
    
    /**
     * 创建任务日志
     * @param taskLog 任务日志实体
     * @return 创建的任务日志
     */
    TaskLog createTaskLog(TaskLog taskLog);
    
    /**
     * 批量创建任务日志
     * @param taskLogs 任务日志列表
     * @return 创建的任务日志列表
     */
    List<TaskLog> batchCreateTaskLogs(List<TaskLog> taskLogs);
    
    /**
     * 根据ID获取任务日志
     * @param id 任务日志ID
     * @return 任务日志
     */
    Optional<TaskLog> getTaskLogById(Long id);
    
    /**
     * 获取所有任务日志
     * @return 任务日志列表
     */
    List<TaskLog> getAllTaskLogs();
    
    /**
     * 分页获取任务日志
     * @param pageable 分页参数
     * @return 分页后的任务日志
     */
    Page<TaskLog> getTaskLogsByPage(Pageable pageable);
    
    /**
     * 根据任务名称查询任务日志
     * @param taskName 任务名称
     * @param pageable 分页参数
     * @return 分页后的任务日志
     */
    Page<TaskLog> getTaskLogsByTaskName(String taskName, Pageable pageable);
    
    /**
     * 根据执行状态查询任务日志
     * @param status 执行状态
     * @param pageable 分页参数
     * @return 分页后的任务日志
     */
    Page<TaskLog> getTaskLogsByStatus(Integer status, Pageable pageable);
    
    /**
     * 根据执行人查询任务日志
     * @param executedBy 执行人
     * @param pageable 分页参数
     * @return 分页后的任务日志
     */
    Page<TaskLog> getTaskLogsByExecutedBy(String executedBy, Pageable pageable);
    
    /**
     * 根据时间范围查询任务日志
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 分页后的任务日志
     */
    Page<TaskLog> getTaskLogsByTimeRange(Date startTime, Date endTime, Pageable pageable);
    
    /**
     * 根据任务类型查询任务日志
     * @param taskType 任务类型
     * @param pageable 分页参数
     * @return 分页后的任务日志
     */
    Page<TaskLog> getTaskLogsByTaskType(String taskType, Pageable pageable);
    
    /**
     * 多条件组合查询任务日志
     * @param taskName 任务名称
     * @param taskType 任务类型
     * @param status 执行状态
     * @param executedBy 执行人
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 分页后的任务日志
     */
    Page<TaskLog> getTaskLogsByConditions(String taskName, String taskType, Integer status, 
                                          String executedBy, Date startTime, Date endTime, Pageable pageable);
    
    /**
     * 更新任务日志状态
     * @param id 任务日志ID
     * @param status 执行状态
     * @return 更新后的任务日志
     */
    Optional<TaskLog> updateTaskLogStatus(Long id, Integer status);
    
    /**
     * 更新任务日志结果
     * @param id 任务日志ID
     * @param result 执行结果
     * @return 更新后的任务日志
     */
    Optional<TaskLog> updateTaskLogResult(Long id, String result);
    
    /**
     * 更新任务日志异常信息
     * @param id 任务日志ID
     * @param errorMessage 异常信息
     * @return 更新后的任务日志
     */
    Optional<TaskLog> updateTaskLogErrorMessage(Long id, String errorMessage);
    
    /**
     * 更新任务日志执行时长
     * @param id 任务日志ID
     * @param duration 执行时长（毫秒）
     * @return 更新后的任务日志
     */
    Optional<TaskLog> updateTaskLogDuration(Long id, Long duration);
    
    /**
     * 完成任务日志（更新状态、结果、时长）
     * @param id 任务日志ID
     * @param status 执行状态
     * @param result 执行结果
     * @param duration 执行时长（毫秒）
     * @return 更新后的任务日志
     */
    Optional<TaskLog> completeTaskLog(Long id, Integer status, String result, Long duration);
    
    /**
     * 删除任务日志
     * @param id 任务日志ID
     * @return 是否删除成功
     */
    boolean deleteTaskLog(Long id);
    
    /**
     * 批量删除任务日志
     * @param ids 任务日志ID列表
     */
    void batchDeleteTaskLogs(List<Long> ids);
    
    /**
     * 导出任务日志到Excel
     * @param taskLogs 任务日志列表
     * @return Excel文件的字节数组
     */
    ByteArrayOutputStream exportTaskLogsToExcel(List<TaskLog> taskLogs);
    
    /**
     * 导出所有任务日志到Excel
     * @return Excel文件的字节数组
     */
    ByteArrayOutputStream exportAllTaskLogsToExcel();
    
    /**
     * 导出符合条件的任务日志到Excel
     * @param taskName 任务名称
     * @param taskType 任务类型
     * @param status 执行状态
     * @param executedBy 执行人
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return Excel文件的字节数组
     */
    ByteArrayOutputStream exportTaskLogsToExcelByConditions(String taskName, String taskType, Integer status, 
                                                           String executedBy, Date startTime, Date endTime);
    
    /**
     * 获取任务执行统计信息
     * @return 统计信息Map
     */
    TaskExecutionStats getTaskExecutionStats();
    
    /**
     * 获取指定时间范围内的任务执行统计信息
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计信息Map
     */
    TaskExecutionStats getTaskExecutionStatsByTimeRange(Date startTime, Date endTime);
    
    /**
     * 任务执行统计信息类
     */
    class TaskExecutionStats {
        private long totalTasks;
        private long successTasks;
        private long failedTasks;
        private long runningTasks;
        private double averageDuration;
        private long totalDuration;
        
        // 构造方法、getter和setter
        public TaskExecutionStats() {
        }
        
        public TaskExecutionStats(long totalTasks, long successTasks, long failedTasks, 
                                 long runningTasks, double averageDuration, long totalDuration) {
            this.totalTasks = totalTasks;
            this.successTasks = successTasks;
            this.failedTasks = failedTasks;
            this.runningTasks = runningTasks;
            this.averageDuration = averageDuration;
            this.totalDuration = totalDuration;
        }
        
        // getter和setter方法
        public long getTotalTasks() {
            return totalTasks;
        }
        
        public void setTotalTasks(long totalTasks) {
            this.totalTasks = totalTasks;
        }
        
        public long getSuccessTasks() {
            return successTasks;
        }
        
        public void setSuccessTasks(long successTasks) {
            this.successTasks = successTasks;
        }
        
        public long getFailedTasks() {
            return failedTasks;
        }
        
        public void setFailedTasks(long failedTasks) {
            this.failedTasks = failedTasks;
        }
        
        public long getRunningTasks() {
            return runningTasks;
        }
        
        public void setRunningTasks(long runningTasks) {
            this.runningTasks = runningTasks;
        }
        
        public double getAverageDuration() {
            return averageDuration;
        }
        
        public void setAverageDuration(double averageDuration) {
            this.averageDuration = averageDuration;
        }
        
        public long getTotalDuration() {
            return totalDuration;
        }
        
        public void setTotalDuration(long totalDuration) {
            this.totalDuration = totalDuration;
        }
    }
}
