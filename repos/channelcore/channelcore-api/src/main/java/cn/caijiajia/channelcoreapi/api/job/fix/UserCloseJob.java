package cn.caijiajia.channelcoreapi.api.job.fix;

import cn.caijiajia.channelcoreapi.common.datafix.IUserCloseService;
import cn.caijiajia.channelcoreapi.common.datafix.bo.UserCloseFixBO;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * <p>
 * Copyright (C) 2025/11/6 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/11/6 18:10
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 存量用户注销任务
 * @datetime 2025/11/6 18:10
 **/
@Slf4j
@JobInfo
public class UserCloseJob extends JobExecutor {
    @Autowired
    private List<IUserCloseService> userCloseServiceList;

    /**
     * <p>
     * 执行任务
     * </p>
     *
     * @param externalData 外部数据
     * @return 任务执行结果
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            UserCloseFixBO userCloseFixBO = JSON.parseObject(externalData, UserCloseFixBO.class);
            validateUserCloseFixBO(userCloseFixBO);
            return doUserClose(userCloseFixBO);
        } catch (Exception e) {
            log.error("用户关闭任务执行失败, externalData: {}", externalData, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "任务执行失败: " + e.getMessage());
        }
    }

    /**
     * <p>
     * 执行任务
     * </p>
     *
     * @param userCloseFixBO 业务参数
     * @return 任务执行结果
     */
    private JobResult doUserClose(UserCloseFixBO userCloseFixBO) {
        for (IUserCloseService userCloseService : userCloseServiceList) {
            if (userCloseService.getBizKey().equals(userCloseFixBO.getBizKey())) {
                userCloseService.doClose(userCloseFixBO);
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }
        }
        log.warn("未找到对应的业务处理器, bizKey: {}", userCloseFixBO.getBizKey());
        return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, "未找到对应的业务处理器");
    }

    /**
     * <p>
     * 参数校验
     * </p>
     *
     * @param userCloseFixBO 业务参数
     */
    private void validateUserCloseFixBO(UserCloseFixBO userCloseFixBO) {
        if (userCloseFixBO == null) {
            throw new IllegalArgumentException("用户关闭参数不能为空");
        }
        if (StringUtils.isBlank(userCloseFixBO.getBizKey())) {
            throw new IllegalArgumentException("业务标识不能为空");
        }
    }
}
