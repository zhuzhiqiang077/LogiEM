package com.didichuxing.datachannel.arius.admin.task.monitor;

import com.didichuxing.datachannel.arius.admin.rest.controller.v3.op.task.OpTaskMonitorController;
import com.didiglobal.logi.job.annotation.Task;
import com.didiglobal.logi.job.common.TaskResult;
import com.didiglobal.logi.job.core.consensual.ConsensualEnum;
import com.didiglobal.logi.log.ILog;
import com.didiglobal.logi.log.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 任务监控数据推送定时任务
 * 每30秒推送一次任务监控数据
 * 
 * @author system
 * @date 2025-10-24
 */
@Task(name = "taskMonitorPushTask", 
      description = "任务监控数据推送", 
      cron = "0/30 * * * * ? *",
      autoRegister = true,
      consensual = ConsensualEnum.BROADCAST)
public class TaskMonitorPushTask {
    private static final ILog LOGGER = LogFactory.getLog(TaskMonitorPushTask.class);

    @Autowired
    private OpTaskMonitorController opTaskMonitorController;

    public TaskResult execute() {
        LOGGER.info("class=TaskMonitorPushTask||method=execute||msg=start push task monitor data");
        
        try {
            opTaskMonitorController.pushTaskMonitorUpdate();
            LOGGER.info("class=TaskMonitorPushTask||method=execute||msg=push task monitor data success");
            return TaskResult.buildSuccess();
        } catch (Exception e) {
            LOGGER.error("class=TaskMonitorPushTask||method=execute||errMsg={}", e.getMessage(), e);
            return TaskResult.buildFail();
        }
    }
}
