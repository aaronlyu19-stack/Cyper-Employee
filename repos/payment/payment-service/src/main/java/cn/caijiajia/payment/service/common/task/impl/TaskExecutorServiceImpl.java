package cn.caijiajia.payment.service.common.task.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.MerchPayConfigV2;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfigV2;
import cn.caijiajia.payment.common.configuration.entity.WithdrawConfig;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayAsyncTaskContext;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawApplyContext;
import cn.caijiajia.payment.domain.bo.common.task.MerchPayTaskInput;
import cn.caijiajia.payment.domain.bo.common.task.MerchPayTaskOutput;
import cn.caijiajia.payment.domain.bo.common.task.UserPayAsyncTaskInput;
import cn.caijiajia.payment.domain.bo.common.task.UserPayAsyncTaskOutput;
import cn.caijiajia.payment.domain.bo.common.task.UserPayTaskInput;
import cn.caijiajia.payment.domain.bo.common.task.UserPayTaskOutput;
import cn.caijiajia.payment.domain.bo.common.task.WithdrawTaskInput;
import cn.caijiajia.payment.domain.bo.common.task.WithdrawTaskOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayUserInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawTransInfo;
import cn.caijiajia.payment.service.common.bizflow.impl.BizFlowService;
import cn.caijiajia.payment.service.common.task.MerchPayTask;
import cn.caijiajia.payment.service.common.task.TaskExecutorService;
import cn.caijiajia.payment.service.common.task.UserPayAsyncTask;
import cn.caijiajia.payment.service.common.task.UserPayTask;
import cn.caijiajia.payment.service.common.task.WithdrawTask;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.RejectedExecutionException;

@Service
@Slf4j
public class TaskExecutorServiceImpl implements TaskExecutorService {

    @Autowired
    private ThreadPoolTaskExecutor userPayExecutor;

    @Autowired
    private ThreadPoolTaskExecutor userPayAsyncTaskExecutor;

    @Autowired
    private ThreadPoolTaskExecutor merchPayExecutor;

    @Autowired
    private BizFlowClient bizFlowClient;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private BizFlowService bizFlowService;

    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;

    @Override
    public UserPayTaskOutput executeUserPayTask(UserPayTaskInput userPayTaskInput) {

        try {
            UserPayApplyContext userPayApplyContext = userPayTaskInput.getUserPayApplyContext();
            TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
            // 执行 user pay task 代收流程
            UserPayConfigV2.BizFlowConfig bizFlowConfig = paymentConfigs.getUserPayConfigV2().getBizFlowConfig();
            UserPayTask userPayTask = UserPayTask.builder()
                    .bizKey(bizFlowConfig.getBizflowKey())
                    .bizSerial(transInfoBo.getBizSerial())
                    .userPayApplyContext(userPayApplyContext)
                    .bizFlowClient(bizFlowClient)
                    .build();

            UserInfoBo userInfoBo = userPayApplyContext.getUserInfo();
            String bizFlow15Key = bizFlowService.getBizFlow15Key(bizFlowConfig.getBizflowKey(), Objects.isNull(userInfoBo) ? null : userInfoBo.getUid());
            if (!StringUtils.isBlank(bizFlow15Key)) {
                // bizflow 1.5
                userPayTask.setBizKey(bizFlow15Key);
                userPayTask.setBizFlowV15Flag(Boolean.TRUE.booleanValue());
                userPayTask.setBizSystemTriggerService(bizSystemTriggerService);
            }

            userPayExecutor.execute(userPayTask);
        } catch (RejectedExecutionException e) {
            // 线程池满拒绝
            log.warn("Thread pool error", e);
        } catch (Exception e) {
            log.warn("executor error", e);
        }

        return UserPayTaskOutput.builder().build();
    }

    @Override
    public UserPayAsyncTaskOutput executeUserPayAsyncTask(UserPayAsyncTaskInput userPayAsyncTaskInput) {

        // 参数校验
        if (CollectionUtils.isEmpty(userPayAsyncTaskInput.getBizFlowKeyList())) {
            return UserPayAsyncTaskOutput.builder().build();
        }

        // 将需要执行的任务放到线程池中处理
        List<String> bizFlowKeyList = userPayAsyncTaskInput.getBizFlowKeyList();
        for (String bizFlowKey : bizFlowKeyList) {
            try {
                UserPayAsyncTaskContext userPayAsyncTaskContext = userPayAsyncTaskInput.getUserPayAsyncTaskContext();
                TransInfoBo transInfoBo = userPayAsyncTaskContext.getTransInfo();
                // 执行 user pay 结束后异步任务
                UserPayAsyncTask userPayTask = UserPayAsyncTask.builder()
                        .bizKey(bizFlowKey)
                        .bizSerial(transInfoBo.getBizSerial())
                        .userPayAsyncTaskContext(userPayAsyncTaskContext)
                        .bizFlowClient(bizFlowClient)
                        .build();

                UserInfoBo userInfo = userPayAsyncTaskContext.getUserInfo();
                String bizFlow15Key = bizFlowService.getBizFlow15Key(bizFlowKey, Objects.isNull(userInfo) ? null : userInfo.getUid());
                if (!StringUtils.isBlank(bizFlow15Key)) {
                    // bizflow 1.5
                    userPayTask.setBizKey(bizFlow15Key);
                    userPayTask.setBizFlowV15Flag(Boolean.TRUE.booleanValue());
                    userPayTask.setBizSystemTriggerService(bizSystemTriggerService);
                }

                userPayAsyncTaskExecutor.execute(userPayTask);
            } catch (RejectedExecutionException e) {
                // 线程池满拒绝
                log.warn("Thread pool error", e);
            } catch (Exception e) {
                log.warn("executor error", e);
            }
        }


        return UserPayAsyncTaskOutput.builder().build();
    }

    @Override
    public MerchPayTaskOutput executeMerchPayTask(MerchPayTaskInput merchPayTaskInput) {

        try {
            MerchPayApplyContext merchPayApplyContext = merchPayTaskInput.getMerchPayApplyContext();
            MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
            // 执行 user pay task 代收流程
            MerchPayConfigV2.BizFlowConfig bizFlowConfig = paymentConfigs.getMerchPayConfigV2().getBizFlowConfig();
            MerchPayTask merchPayTask = MerchPayTask.builder()
                    .bizKey(bizFlowConfig.getBizflowKey())
                    .bizSerial(merchPayTransInfo.getBizSerial())
                    .merchPayContext(merchPayApplyContext)
                    .bizFlowClient(bizFlowClient)
                    .build();

            MerchPayUserInfo merchPayUserInfo = merchPayApplyContext.getMerchPayUserInfo();
            String bizFlow15Key = bizFlowService.getBizFlow15Key(bizFlowConfig.getBizflowKey(), Objects.isNull(merchPayUserInfo) ? null : merchPayUserInfo.getUid());
            if (!StringUtils.isBlank(bizFlow15Key)) {
                // bizflow 1.5
                merchPayTask.setBizKey(bizFlow15Key);
                merchPayTask.setBizFlowV15Flag(Boolean.TRUE.booleanValue());
                merchPayTask.setBizSystemTriggerService(bizSystemTriggerService);
            }

            merchPayExecutor.execute(merchPayTask);
        } catch (RejectedExecutionException e) {
            // 线程池满拒绝
            log.warn("Thread pool error", e);
        } catch (Exception e) {
            log.warn("executor error", e);
        }

        return MerchPayTaskOutput.builder().build();
    }

    @Override
    public WithdrawTaskOutput executeWithdrawTask(WithdrawTaskInput withdrawTaskInput) {

        try {
            WithdrawApplyContext withdrawApplyContext = withdrawTaskInput.getWithdrawApplyContext();
            WithdrawTransInfo withdrawTransInfo = withdrawApplyContext.getWithdrawTransInfo();
            WithdrawConfig.BizFlowConfig bizFlowConfig = paymentConfigs.getWithdrawConfig().getBizFlowConfig();
            WithdrawTask withdrawTask = WithdrawTask.builder()
                    .bizKey(bizFlowConfig.getBizflowKey())
                    .bizSerial(withdrawTransInfo.getBizSerial())
                    .withdrawContext(withdrawApplyContext)
                    .bizSystemTriggerService(bizSystemTriggerService)
                    .build();

            merchPayExecutor.execute(withdrawTask);
        } catch (RejectedExecutionException e) {
            // 线程池满拒绝
            log.warn("Thread pool error", e);
        } catch (Exception e) {
            log.warn("executor error", e);
        }

        return WithdrawTaskOutput.builder().build();
    }
}
