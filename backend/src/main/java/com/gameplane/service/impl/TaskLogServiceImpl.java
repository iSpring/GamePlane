package com.gameplane.service.impl;

import com.gameplane.entity.TaskLog;
import com.gameplane.repository.TaskLogRepository;
import com.gameplane.service.TaskLogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 任务日志服务实现类
 * 实现任务日志的业务逻辑方法
 */
@Slf4j
@Service
@Transactional
public class TaskLogServiceImpl implements TaskLogService {
    
    @Autowired
    private TaskLogRepository taskLogRepository;
    
    @Override
    public TaskLog createTaskLog(TaskLog taskLog) {
        log.info("创建任务日志: {}", taskLog.getTaskName());
        return taskLogRepository.save(taskLog);
    }
    
    @Override
    public List<TaskLog> batchCreateTaskLogs(List<TaskLog> taskLogs) {
        log.info("批量创建任务日志，共 {} 条", taskLogs.size());
        return taskLogRepository.saveAll(taskLogs);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TaskLog> getTaskLogById(Long id) {
        log.info("根据ID获取任务日志: {}", id);
        return taskLogRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaskLog> getAllTaskLogs() {
        log.info("获取所有任务日志");
        return taskLogRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TaskLog> getTaskLogsByPage(Pageable pageable) {
        log.info("分页获取任务日志，页码: {}, 每页大小: {}", pageable.getPageNumber(), pageable.getPageSize());
        return taskLogRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TaskLog> getTaskLogsByTaskName(String taskName, Pageable pageable) {
        log.info("根据任务名称查询任务日志: {}", taskName);
        return taskLogRepository.findByTaskNameContaining(taskName, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TaskLog> getTaskLogsByStatus(Integer status, Pageable pageable) {
        log.info("根据执行状态查询任务日志: {}", status);
        return taskLogRepository.findByStatus(status, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TaskLog> getTaskLogsByExecutedBy(String executedBy, Pageable pageable) {
        log.info("根据执行人查询任务日志: {}", executedBy);
        return taskLogRepository.findByExecutedBy(executedBy, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TaskLog> getTaskLogsByTimeRange(Date startTime, Date endTime, Pageable pageable) {
        log.info("根据时间范围查询任务日志: {} 至 {}", startTime, endTime);
        return taskLogRepository.findByStartTimeBetween(startTime, endTime, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TaskLog> getTaskLogsByTaskType(String taskType, Pageable pageable) {
        log.info("根据任务类型查询任务日志: {}", taskType);
        return taskLogRepository.findByTaskType(taskType, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TaskLog> getTaskLogsByConditions(String taskName, String taskType, Integer status, 
                                                 String executedBy, Date startTime, Date endTime, Pageable pageable) {
        log.info("多条件组合查询任务日志");
        return taskLogRepository.findByConditions(taskName, taskType, status, executedBy, startTime, endTime, pageable);
    }
    
    @Override
    public Optional<TaskLog> updateTaskLogStatus(Long id, Integer status) {
        log.info("更新任务日志状态: {}, 状态: {}", id, status);
        Optional<TaskLog> taskLogOptional = taskLogRepository.findById(id);
        if (taskLogOptional.isPresent()) {
            TaskLog taskLog = taskLogOptional.get();
            taskLog.setStatus(status);
            return Optional.of(taskLogRepository.save(taskLog));
        }
        return Optional.empty();
    }
    
    @Override
    public Optional<TaskLog> updateTaskLogResult(Long id, String result) {
        log.info("更新任务日志结果: {}", id);
        Optional<TaskLog> taskLogOptional = taskLogRepository.findById(id);
        if (taskLogOptional.isPresent()) {
            TaskLog taskLog = taskLogOptional.get();
            taskLog.setResult(result);
            return Optional.of(taskLogRepository.save(taskLog));
        }
        return Optional.empty();
    }
    
    @Override
    public Optional<TaskLog> updateTaskLogErrorMessage(Long id, String errorMessage) {
        log.info("更新任务日志异常信息: {}", id);
        Optional<TaskLog> taskLogOptional = taskLogRepository.findById(id);
        if (taskLogOptional.isPresent()) {
            TaskLog taskLog = taskLogOptional.get();
            taskLog.setErrorMessage(errorMessage);
            return Optional.of(taskLogRepository.save(taskLog));
        }
        return Optional.empty();
    }
    
    @Override
    public Optional<TaskLog> updateTaskLogDuration(Long id, Long duration) {
        log.info("更新任务日志执行时长: {}, 时长: {}ms", id, duration);
        Optional<TaskLog> taskLogOptional = taskLogRepository.findById(id);
        if (taskLogOptional.isPresent()) {
            TaskLog taskLog = taskLogOptional.get();
            taskLog.setDuration(duration);
            return Optional.of(taskLogRepository.save(taskLog));
        }
        return Optional.empty();
    }
    
    @Override
    public Optional<TaskLog> completeTaskLog(Long id, Integer status, String result, Long duration) {
        log.info("完成任务日志: {}, 状态: {}, 时长: {}ms", id, status, duration);
        Optional<TaskLog> taskLogOptional = taskLogRepository.findById(id);
        if (taskLogOptional.isPresent()) {
            TaskLog taskLog = taskLogOptional.get();
            taskLog.setStatus(status);
            taskLog.setResult(result);
            taskLog.setDuration(duration);
            taskLog.setEndTime(new Date());
            return Optional.of(taskLogRepository.save(taskLog));
        }
        return Optional.empty();
    }
    
    @Override
    public boolean deleteTaskLog(Long id) {
        log.info("删除任务日志: {}", id);
        if (taskLogRepository.existsById(id)) {
            taskLogRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    @Override
    public void batchDeleteTaskLogs(List<Long> ids) {
        log.info("批量删除任务日志，共 {} 条", ids.size());
        taskLogRepository.deleteAllById(ids);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ByteArrayOutputStream exportTaskLogsToExcel(List<TaskLog> taskLogs) {
        log.info("导出任务日志到Excel，共 {} 条", taskLogs.size());
        
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            
            // 创建工作表
            Sheet sheet = workbook.createSheet("任务日志");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "任务名称", "任务类型", "执行时间", "结束时间", "状态", 
                              "时长(ms)", "执行人", "结果", "错误信息"};
            
            // 设置表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            
            // 创建表头单元格
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.autoSizeColumn(i);
            }
            
            // 设置数据行样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            
            // 填充数据
            int rowNum = 1;
            for (TaskLog taskLog : taskLogs) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(taskLog.getId());
                row.createCell(1).setCellValue(taskLog.getTaskName());
                row.createCell(2).setCellValue(taskLog.getTaskType());
                row.createCell(3).setCellValue(taskLog.getStartTime() != null ? taskLog.getStartTime().toString() : "");
                row.createCell(4).setCellValue(taskLog.getEndTime() != null ? taskLog.getEndTime().toString() : "");
                row.createCell(5).setCellValue(getStatusText(taskLog.getStatus()));
                row.createCell(6).setCellValue(taskLog.getDuration() != null ? taskLog.getDuration() : 0);
                row.createCell(7).setCellValue(taskLog.getExecutedBy());
                row.createCell(8).setCellValue(taskLog.getResult() != null ? taskLog.getResult() : "");
                row.createCell(9).setCellValue(taskLog.getErrorMessage() != null ? taskLog.getErrorMessage() : "");
                
                // 设置数据行样式
                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }
            
            // 调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 写入输出流
            workbook.write(outputStream);
            outputStream.flush();
            
            return outputStream;
            
        } catch (IOException e) {
            log.error("导出任务日志到Excel失败: {}", e.getMessage());
            throw new RuntimeException("导出任务日志失败", e);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public ByteArrayOutputStream exportAllTaskLogsToExcel() {
        log.info("导出所有任务日志到Excel");
        List<TaskLog> taskLogs = taskLogRepository.findAll();
        return exportTaskLogsToExcel(taskLogs);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ByteArrayOutputStream exportTaskLogsToExcelByConditions(String taskName, String taskType, Integer status, 
                                                                  String executedBy, Date startTime, Date endTime) {
        log.info("导出符合条件的任务日志到Excel");
        List<TaskLog> taskLogs = taskLogRepository.findByConditions(taskName, taskType, status, executedBy, startTime, endTime);
        return exportTaskLogsToExcel(taskLogs);
    }
    
    @Override
    @Transactional(readOnly = true)
    public TaskExecutionStats getTaskExecutionStats() {
        log.info("获取任务执行统计信息");
        return calculateTaskExecutionStats(taskLogRepository.findAll());
    }
    
    @Override
    @Transactional(readOnly = true)
    public TaskExecutionStats getTaskExecutionStatsByTimeRange(Date startTime, Date endTime) {
        log.info("获取指定时间范围内的任务执行统计信息: {} 至 {}", startTime, endTime);
        List<TaskLog> taskLogs = taskLogRepository.findByStartTimeBetween(startTime, endTime);
        return calculateTaskExecutionStats(taskLogs);
    }
    
    /**
     * 计算任务执行统计信息
     * @param taskLogs 任务日志列表
     * @return 统计信息
     */
    private TaskExecutionStats calculateTaskExecutionStats(List<TaskLog> taskLogs) {
        long totalTasks = taskLogs.size();
        long successTasks = taskLogs.stream()
                .filter(taskLog -> TaskLog.STATUS_SUCCESS.equals(taskLog.getStatus()))
                .count();
        long failedTasks = taskLogs.stream()
                .filter(taskLog -> TaskLog.STATUS_FAILED.equals(taskLog.getStatus()))
                .count();
        long runningTasks = taskLogs.stream()
                .filter(taskLog -> TaskLog.STATUS_RUNNING.equals(taskLog.getStatus()))
                .count();
        
        // 计算总时长和平均时长
        long totalDuration = taskLogs.stream()
                .filter(taskLog -> taskLog.getDuration() != null)
                .mapToLong(TaskLog::getDuration)
                .sum();
        double averageDuration = totalTasks > 0 ? (double) totalDuration / totalTasks : 0;
        
        return new TaskExecutionStats(totalTasks, successTasks, failedTasks, runningTasks, averageDuration, totalDuration);
    }
    
    /**
     * 获取状态文本
     * @param status 状态码
     * @return 状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case TaskLog.STATUS_RUNNING:
                return "运行中";
            case TaskLog.STATUS_SUCCESS:
                return "成功";
            case TaskLog.STATUS_FAILED:
                return "失败";
            default:
                return "未知";
        }
    }
}
