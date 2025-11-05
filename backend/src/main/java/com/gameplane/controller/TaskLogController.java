package com.gameplane.controller;

import com.gameplane.entity.TaskLog;
import com.gameplane.service.TaskLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 任务日志控制器
 * 处理任务日志的查询、导出、统计等API请求
 */
@Slf4j
@RestController
@RequestMapping("/task-log")
@Api(tags = "任务日志接口")
public class TaskLogController {
    
    @Autowired
    private TaskLogService taskLogService;
    
    /**
     * 创建任务日志
     * @param taskLog 任务日志实体
     * @return 创建结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('task-log:create')")
    @ApiOperation("创建任务日志")
    public ResponseEntity<Map<String, Object>> createTaskLog(
            @ApiParam("任务日志实体") @RequestBody TaskLog taskLog) {
        
        log.info("创建任务日志请求: {}", taskLog.getTaskName());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            TaskLog createdTaskLog = taskLogService.createTaskLog(taskLog);
            
            result.put("success", true);
            result.put("message", "任务日志创建成功");
            result.put("taskLog", createdTaskLog);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("创建任务日志失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }
    
    /**
     * 批量创建任务日志
     * @param taskLogs 任务日志列表
     * @return 创建结果
     */
    @PostMapping("/batch")
    @PreAuthorize("hasAuthority('task-log:create')")
    @ApiOperation("批量创建任务日志")
    public ResponseEntity<Map<String, Object>> batchCreateTaskLogs(
            @ApiParam("任务日志列表") @RequestBody List<TaskLog> taskLogs) {
        
        log.info("批量创建任务日志请求，共 {} 条", taskLogs.size());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<TaskLog> createdTaskLogs = taskLogService.batchCreateTaskLogs(taskLogs);
            
            result.put("success", true);
            result.put("message", "任务日志批量创建成功");
            result.put("taskLogs", createdTaskLogs);
            result.put("count", createdTaskLogs.size());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("批量创建任务日志失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }
    
    /**
     * 获取任务日志详情
     * @param id 任务日志ID
     * @return 任务日志详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('task-log:view')")
    @ApiOperation("获取任务日志详情")
    public ResponseEntity<Map<String, Object>> getTaskLogById(
            @ApiParam("任务日志ID") @PathVariable Long id) {
        
        log.info("获取任务日志详情请求: {}", id);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<TaskLog> taskLogOptional = taskLogService.getTaskLogById(id);
            
            if (taskLogOptional.isPresent()) {
                result.put("success", true);
                result.put("message", "获取任务日志详情成功");
                result.put("taskLog", taskLogOptional.get());
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "任务日志不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
            }
        } catch (Exception e) {
            log.error("获取任务日志详情失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 获取所有任务日志
     * @return 任务日志列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('task-log:view')")
    @ApiOperation("获取所有任务日志")
    public ResponseEntity<Map<String, Object>> getAllTaskLogs() {
        
        log.info("获取所有任务日志请求");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<TaskLog> taskLogs = taskLogService.getAllTaskLogs();
            
            result.put("success", true);
            result.put("message", "获取所有任务日志成功");
            result.put("taskLogs", taskLogs);
            result.put("count", taskLogs.size());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("获取所有任务日志失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 分页获取任务日志
     * @param pageable 分页参数
     * @return 分页后的任务日志
     */
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('task-log:view')")
    @ApiOperation("分页获取任务日志")
    public ResponseEntity<Map<String, Object>> getTaskLogsByPage(Pageable pageable) {
        
        log.info("分页获取任务日志请求");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            org.springframework.data.domain.Page<TaskLog> taskLogPage = taskLogService.getTaskLogsByPage(pageable);
            
            result.put("success", true);
            result.put("message", "分页获取任务日志成功");
            result.put("taskLogs", taskLogPage.getContent());
            result.put("totalElements", taskLogPage.getTotalElements());
            result.put("totalPages", taskLogPage.getTotalPages());
            result.put("currentPage", taskLogPage.getNumber());
            result.put("pageSize", taskLogPage.getSize());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("分页获取任务日志失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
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
    @GetMapping("/search")
    @PreAuthorize("hasAuthority('task-log:view')")
    @ApiOperation("多条件组合查询任务日志")
    public ResponseEntity<Map<String, Object>> searchTaskLogs(
            @ApiParam("任务名称") @RequestParam(required = false) String taskName,
            @ApiParam("任务类型") @RequestParam(required = false) String taskType,
            @ApiParam("执行状态") @RequestParam(required = false) Integer status,
            @ApiParam("执行人") @RequestParam(required = false) String executedBy,
            @ApiParam("开始时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @ApiParam("结束时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime,
            Pageable pageable) {
        
        log.info("多条件组合查询任务日志请求");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            org.springframework.data.domain.Page<TaskLog> taskLogPage = 
                taskLogService.getTaskLogsByConditions(taskName, taskType, status, executedBy, startTime, endTime, pageable);
            
            result.put("success", true);
            result.put("message", "多条件组合查询任务日志成功");
            result.put("taskLogs", taskLogPage.getContent());
            result.put("totalElements", taskLogPage.getTotalElements());
            result.put("totalPages", taskLogPage.getTotalPages());
            result.put("currentPage", taskLogPage.getNumber());
            result.put("pageSize", taskLogPage.getSize());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("多条件组合查询任务日志失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 删除任务日志
     * @param id 任务日志ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('task-log:delete')")
    @ApiOperation("删除任务日志")
    public ResponseEntity<Map<String, Object>> deleteTaskLog(
            @ApiParam("任务日志ID") @PathVariable Long id) {
        
        log.info("删除任务日志请求: {}", id);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean deleted = taskLogService.deleteTaskLog(id);
            
            if (deleted) {
                result.put("success", true);
                result.put("message", "任务日志删除成功");
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "任务日志不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
            }
        } catch (Exception e) {
            log.error("删除任务日志失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }
    
    /**
     * 批量删除任务日志
     * @param ids 任务日志ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('task-log:delete')")
    @ApiOperation("批量删除任务日志")
    public ResponseEntity<Map<String, Object>> batchDeleteTaskLogs(
            @ApiParam("任务日志ID列表") @RequestBody List<Long> ids) {
        
        log.info("批量删除任务日志请求，共 {} 条", ids.size());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            taskLogService.batchDeleteTaskLogs(ids);
            
            result.put("success", true);
            result.put("message", "任务日志批量删除成功");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("批量删除任务日志失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }
    
    /**
     * 导出所有任务日志到Excel
     * @return Excel文件
     */
    @GetMapping("/export/excel")
    @PreAuthorize("hasAuthority('task-log:export')")
    @ApiOperation("导出所有任务日志到Excel")
    public ResponseEntity<byte[]> exportAllTaskLogsToExcel() {
        
        log.info("导出所有任务日志到Excel请求");
        
        try {
            ByteArrayOutputStream outputStream = taskLogService.exportAllTaskLogsToExcel();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "task_logs_" + System.currentTimeMillis() + ".xlsx");
            
            return new ResponseEntity<>(outputStream.toByteArray(), headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("导出所有任务日志到Excel失败: {}", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 导出符合条件的任务日志到Excel
     * @param taskName 任务名称
     * @param taskType 任务类型
     * @param status 执行状态
     * @param executedBy 执行人
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return Excel文件
     */
    @GetMapping("/export/excel/conditions")
    @PreAuthorize("hasAuthority('task-log:export')")
    @ApiOperation("导出符合条件的任务日志到Excel")
    public ResponseEntity<byte[]> exportTaskLogsToExcelByConditions(
            @ApiParam("任务名称") @RequestParam(required = false) String taskName,
            @ApiParam("任务类型") @RequestParam(required = false) String taskType,
            @ApiParam("执行状态") @RequestParam(required = false) Integer status,
            @ApiParam("执行人") @RequestParam(required = false) String executedBy,
            @ApiParam("开始时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @ApiParam("结束时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime) {
        
        log.info("导出符合条件的任务日志到Excel请求");
        
        try {
            ByteArrayOutputStream outputStream = 
                taskLogService.exportTaskLogsToExcelByConditions(taskName, taskType, status, executedBy, startTime, endTime);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "task_logs_" + System.currentTimeMillis() + ".xlsx");
            
            return new ResponseEntity<>(outputStream.toByteArray(), headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("导出符合条件的任务日志到Excel失败: {}", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 获取任务执行统计信息
     * @return 统计信息
     */
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('task-log:view')")
    @ApiOperation("获取任务执行统计信息")
    public ResponseEntity<Map<String, Object>> getTaskExecutionStats() {
        
        log.info("获取任务执行统计信息请求");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            TaskLogService.TaskExecutionStats stats = taskLogService.getTaskExecutionStats();
            
            result.put("success", true);
            result.put("message", "获取任务执行统计信息成功");
            result.put("stats", stats);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("获取任务执行统计信息失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 获取指定时间范围内的任务执行统计信息
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计信息
     */
    @GetMapping("/stats/time-range")
    @PreAuthorize("hasAuthority('task-log:view')")
    @ApiOperation("获取指定时间范围内的任务执行统计信息")
    public ResponseEntity<Map<String, Object>> getTaskExecutionStatsByTimeRange(
            @ApiParam("开始时间") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @ApiParam("结束时间") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime) {
        
        log.info("获取指定时间范围内的任务执行统计信息请求: {} 至 {}", startTime, endTime);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            TaskLogService.TaskExecutionStats stats = taskLogService.getTaskExecutionStatsByTimeRange(startTime, endTime);
            
            result.put("success", true);
            result.put("message", "获取指定时间范围内的任务执行统计信息成功");
            result.put("stats", stats);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("获取指定时间范围内的任务执行统计信息失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 完成任务日志
     * @param id 任务日志ID
     * @param status 执行状态
     * @param result 执行结果
     * @param duration 执行时长（毫秒）
     * @return 完成结果
     */
    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('task-log:update')")
    @ApiOperation("完成任务日志")
    public ResponseEntity<Map<String, Object>> completeTaskLog(
            @ApiParam("任务日志ID") @PathVariable Long id,
            @ApiParam("执行状态") @RequestParam Integer status,
            @ApiParam("执行结果") @RequestParam(required = false) String result,
            @ApiParam("执行时长（毫秒）") @RequestParam Long duration) {
        
        log.info("完成任务日志请求: {}, 状态: {}, 时长: {}ms", id, status, duration);
        
        Map<String, Object> resultMap = new HashMap<>();
        
        try {
            Optional<TaskLog> taskLogOptional = taskLogService.completeTaskLog(id, status, result, duration);
            
            if (taskLogOptional.isPresent()) {
                resultMap.put("success", true);
                resultMap.put("message", "任务日志完成成功");
                resultMap.put("taskLog", taskLogOptional.get());
                return ResponseEntity.ok(resultMap);
            } else {
                resultMap.put("success", false);
                resultMap.put("message", "任务日志不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resultMap);
            }
        } catch (Exception e) {
            log.error("完成任务日志失败: {}", e.getMessage());
            
            resultMap.put("success", false);
            resultMap.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resultMap);
        }
    }
}
