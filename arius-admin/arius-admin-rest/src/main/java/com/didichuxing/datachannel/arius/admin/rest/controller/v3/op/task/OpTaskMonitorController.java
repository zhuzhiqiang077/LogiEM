package com.didichuxing.datachannel.arius.admin.rest.controller.v3.op.task;

import com.didichuxing.datachannel.arius.admin.biz.worktask.WorkTaskManager;
import com.didichuxing.datachannel.arius.admin.client.bean.common.Result;
import com.didichuxing.datachannel.arius.admin.client.bean.vo.task.WorkTaskMonitorVO;
import com.didichuxing.datachannel.arius.admin.client.bean.vo.task.WorkTaskVO;
import com.didichuxing.datachannel.arius.admin.client.constant.task.WorkTaskPriorityEnum;
import com.didichuxing.datachannel.arius.admin.client.constant.task.WorkTaskStatusEnum;
import com.didichuxing.datachannel.arius.admin.common.bean.entity.task.WorkTask;
import com.didichuxing.datachannel.arius.admin.common.util.ConvertUtil;
import com.didiglobal.logi.log.ILog;
import com.didiglobal.logi.log.LogFactory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.didichuxing.datachannel.arius.admin.common.constant.ApiVersion.V3_OP;

/**
 * 任务实时监控控制器
 * 
 * @author system
 * @date 2025-10-24
 */
@Api(tags = "任务实时监控接口(REST)")
@RestController
@RequestMapping(V3_OP + "/worktask/monitor")
public class OpTaskMonitorController {
    private static final ILog LOGGER = LogFactory.getLog(OpTaskMonitorController.class);

    @Autowired
    private WorkTaskManager workTaskManager;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * 获取任务监控统计数据
     */
    @ApiOperation(value = "获取任务监控统计数据", notes = "")
    @GetMapping(value = "/statistics")
    @ResponseBody
    public Result<WorkTaskMonitorVO> getTaskMonitorStatistics() {
        try {
            Result<List<WorkTask>> listResult = workTaskManager.list();
            if (listResult.failed()) {
                return Result.buildFrom(listResult);
            }

            List<WorkTask> tasks = listResult.getData();
            WorkTaskMonitorVO monitorVO = buildMonitorVO(tasks);

            return Result.buildSucc(monitorVO);
        } catch (Exception e) {
            LOGGER.error("class=OpTaskMonitorController||method=getTaskMonitorStatistics||errMsg={}",
                    e.getMessage(), e);
            return Result.buildFail("获取任务监控统计数据失败");
        }
    }

    /**
     * 按优先级获取任务列表
     */
    @ApiOperation(value = "按优先级获取任务列表", notes = "")
    @GetMapping(value = "/tasks-by-priority")
    @ResponseBody
    public Result<Map<String, List<WorkTaskVO>>> getTasksByPriority(
            @ApiParam(value = "优先级: 1-高, 2-中, 3-低") @RequestParam(required = false) Integer priority) {
        try {
            Result<List<WorkTask>> listResult = workTaskManager.list();
            if (listResult.failed()) {
                return Result.buildFrom(listResult);
            }

            List<WorkTask> tasks = listResult.getData();
            Map<String, List<WorkTaskVO>> resultMap = new HashMap<>();

            if (priority != null) {
                // 获取指定优先级的任务
                List<WorkTaskVO> filteredTasks = tasks.stream()
                        .filter(task -> priority.equals(task.getPriority()))
                        .map(task -> ConvertUtil.obj2Obj(task, WorkTaskVO.class))
                        .collect(Collectors.toList());
                resultMap.put(WorkTaskPriorityEnum.valueOfPriority(priority).getMessage(), filteredTasks);
            } else {
                // 获取所有优先级的任务，按优先级分组
                Map<Integer, List<WorkTask>> groupedByPriority = tasks.stream()
                        .collect(Collectors.groupingBy(
                                task -> task.getPriority() != null ? task.getPriority() : WorkTaskPriorityEnum.MEDIUM.getPriority()
                        ));

                for (Map.Entry<Integer, List<WorkTask>> entry : groupedByPriority.entrySet()) {
                    String priorityName = WorkTaskPriorityEnum.valueOfPriority(entry.getKey()).getMessage();
                    List<WorkTaskVO> taskVOList = ConvertUtil.list2List(entry.getValue(), WorkTaskVO.class);
                    resultMap.put(priorityName, taskVOList);
                }
            }

            return Result.buildSucc(resultMap);
        } catch (Exception e) {
            LOGGER.error("class=OpTaskMonitorController||method=getTasksByPriority||errMsg={}",
                    e.getMessage(), e);
            return Result.buildFail("获取任务列表失败");
        }
    }

    /**
     * WebSocket消息处理 - 订阅任务监控
     */
    @MessageMapping("/subscribe")
    @SendTo("/topic/task-monitor")
    public WorkTaskMonitorVO subscribe() {
        Result<List<WorkTask>> listResult = workTaskManager.list();
        if (listResult.success()) {
            return buildMonitorVO(listResult.getData());
        }
        return new WorkTaskMonitorVO();
    }

    /**
     * 推送任务监控数据更新（由定时任务调用）
     */
    public void pushTaskMonitorUpdate() {
        try {
            Result<List<WorkTask>> listResult = workTaskManager.list();
            if (listResult.success()) {
                WorkTaskMonitorVO monitorVO = buildMonitorVO(listResult.getData());
                messagingTemplate.convertAndSend("/topic/task-monitor", monitorVO);
                LOGGER.info("class=OpTaskMonitorController||method=pushTaskMonitorUpdate||success=true");
            }
        } catch (Exception e) {
            LOGGER.error("class=OpTaskMonitorController||method=pushTaskMonitorUpdate||errMsg={}",
                    e.getMessage(), e);
        }
    }

    /**
     * 构建监控VO对象
     */
    private WorkTaskMonitorVO buildMonitorVO(List<WorkTask> tasks) {
        WorkTaskMonitorVO vo = new WorkTaskMonitorVO();
        vo.setTimestamp(System.currentTimeMillis());

        // 初始化所有计数器
        int highTotal = 0, highRunning = 0, highWaiting = 0, highFailed = 0;
        int mediumTotal = 0, mediumRunning = 0, mediumWaiting = 0, mediumFailed = 0;
        int lowTotal = 0, lowRunning = 0, lowWaiting = 0, lowFailed = 0;
        int totalRunning = 0, totalWaiting = 0, totalFailed = 0;

        for (WorkTask task : tasks) {
            if (task.getDeleteFlag() != null && task.getDeleteFlag()) {
                continue;
            }

            Integer priority = task.getPriority() != null ? task.getPriority() : WorkTaskPriorityEnum.MEDIUM.getPriority();
            String status = task.getStatus();

            // 统计各优先级任务
            switch (priority) {
                case 1: // 高优先级
                    highTotal++;
                    if (WorkTaskStatusEnum.RUNNING.getStatus().equals(status)) {
                        highRunning++;
                        totalRunning++;
                    } else if (WorkTaskStatusEnum.WAITING.getStatus().equals(status)) {
                        highWaiting++;
                        totalWaiting++;
                    } else if (WorkTaskStatusEnum.FAILED.getStatus().equals(status)) {
                        highFailed++;
                        totalFailed++;
                    }
                    break;
                case 2: // 中优先级
                    mediumTotal++;
                    if (WorkTaskStatusEnum.RUNNING.getStatus().equals(status)) {
                        mediumRunning++;
                        totalRunning++;
                    } else if (WorkTaskStatusEnum.WAITING.getStatus().equals(status)) {
                        mediumWaiting++;
                        totalWaiting++;
                    } else if (WorkTaskStatusEnum.FAILED.getStatus().equals(status)) {
                        mediumFailed++;
                        totalFailed++;
                    }
                    break;
                case 3: // 低优先级
                    lowTotal++;
                    if (WorkTaskStatusEnum.RUNNING.getStatus().equals(status)) {
                        lowRunning++;
                        totalRunning++;
                    } else if (WorkTaskStatusEnum.WAITING.getStatus().equals(status)) {
                        lowWaiting++;
                        totalWaiting++;
                    } else if (WorkTaskStatusEnum.FAILED.getStatus().equals(status)) {
                        lowFailed++;
                        totalFailed++;
                    }
                    break;
            }
        }

        // 设置高优先级统计
        vo.setHighPriorityTotal(highTotal);
        vo.setHighPriorityRunning(highRunning);
        vo.setHighPriorityWaiting(highWaiting);
        vo.setHighPriorityFailed(highFailed);

        // 设置中优先级统计
        vo.setMediumPriorityTotal(mediumTotal);
        vo.setMediumPriorityRunning(mediumRunning);
        vo.setMediumPriorityWaiting(mediumWaiting);
        vo.setMediumPriorityFailed(mediumFailed);

        // 设置低优先级统计
        vo.setLowPriorityTotal(lowTotal);
        vo.setLowPriorityRunning(lowRunning);
        vo.setLowPriorityWaiting(lowWaiting);
        vo.setLowPriorityFailed(lowFailed);

        // 设置总计
        vo.setTotalTasks(highTotal + mediumTotal + lowTotal);
        vo.setTotalRunning(totalRunning);
        vo.setTotalWaiting(totalWaiting);
        vo.setTotalFailed(totalFailed);

        return vo;
    }
}
