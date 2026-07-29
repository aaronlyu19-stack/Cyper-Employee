package cn.caijiajia.fundcore.service.fundcore.repay.message;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.fundcore.enums.StatusEnum.*;

/**
 * 批扣业务流控制 Service
 *
 * @author liuchenglong
 * @date 2022/08/18/15:22
 */
@Slf4j
@Service
public class BatchDeductProcessControlService {

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private Configs configs;
    private static final Long RE_SEND_MQ_DIFF_MINUTES = 30L;

    /**
     * 校验还款批扣执行状态
     * <p>
     * return 为PROCESS，表示该校验之后，该类逻辑继续向下执行，分为两种情况:
     * ①第一次执行，trans_log结果为INIT
     * ②不是第一次执行，且距离上一次执行时间超过指定的RE_SEND_MQ_DIFF_MINUTES时间，需要重新执行
     * <p>
     * return 不为PROCESS
     * ①为UNKNOWN，表示trans_log结果还未成功，且距离上一次执行时间未超过RE_SEND_MQ_DIFF_MINUTES时间，表示该校验之后，当前类需要暂停等待
     * ②为SUCCESS，表示trans_log结果已经成功，无需继续执行，当前类直接返回SUCCESS。
     * ③为FAILED，表示trans_log结果为失败，无需继续执行，当前类直接返回SUCCESS。
     * <p>
     * return null 表示没有查询到批扣纪录，属于非正常情况
     *
     * @param repayResult 还款参数
     * @return {@link StatusEnum}
     */
    public StatusEnum checkProcessResult(RepayResult repayResult) {
        TransLogExample batchDeductExample = new TransLogExample();
        TransLogExample.Criteria criteria = batchDeductExample.createCriteria();
        criteria.andSerialNoEqualTo(repayResult.getRepayNo())
                .andTransTypeEqualTo(TransType.BATCH_DEDUCT.name());
        if (StringUtils.isNotBlank(repayResult.getOrderNo())) {
            criteria.andStageOrderNoEqualTo(repayResult.getOrderNo());
        }
        List<TransLog> batchDeductList = transLogService.selectTransLogs(batchDeductExample);
        log.info("checkProcessResult batchDeductList:{}", JSON.toJSONString(batchDeductList));
        if (CollectionUtils.isEmpty(batchDeductList)) {
            return null;
        }
        boolean isUnknown = batchDeductList.stream().anyMatch(v -> Objects.equals(v.getResult(), StatusEnum.UNKNOWN.name()));
        if (isUnknown) {
            String redisKey = getRedisKey(repayResult);
            return Objects.isNull(redisSerivce.get(redisKey)) ? PROCESS : UNKNOWN;
        }
        boolean isSuccess = batchDeductList.stream().anyMatch(v -> Objects.equals(v.getResult(), SUCCESS.name()));
        if (isSuccess) {
            return SUCCESS;
        }
        boolean isFailed = batchDeductList.stream().anyMatch(v -> Objects.equals(v.getResult(), FAILED.name()));
        return isFailed ? FAILED : PROCESS;
    }

    public void updateInitToUnknown(RepayResult repayResult) {
        TransLogExample batchDeductExample = new TransLogExample();
        TransLogExample.Criteria criteria = batchDeductExample.createCriteria();
        criteria.andSerialNoEqualTo(repayResult.getRepayNo())
                .andTransTypeEqualTo(TransType.BATCH_DEDUCT.name())
                .andResultIn(Lists.newArrayList(StatusEnum.INIT.name()));
        if (StringUtils.isNotBlank(repayResult.getOrderNo())) {
            criteria.andStageOrderNoEqualTo(repayResult.getOrderNo());
        }
        List<TransLog> batchDeductList = transLogService.selectTransLogs(batchDeductExample);
        log.info("updateInitToUnknown batchDeductList:{}", JSON.toJSONString(batchDeductList));
        if (CollectionUtils.isEmpty(batchDeductList)) {
            return;
        }
        TransLog updateTransLog = batchDeductList.get(0);
        updateTransLog.setResult(StatusEnum.UNKNOWN.name());
        transLogService.updateByPrimaryKeySelective(updateTransLog);
    }

    public void setWaitTime(RepayResult repayResult) {
        redisSerivce.set(getRedisKey(repayResult), BizFlowStatus.PAUSED.name(), getWaitTime(repayResult.getBank()), TimeUnit.MINUTES);
    }

    public String getRedisKey(RepayResult repayResult) {
        return repayResult.getBank() + "-" + repayResult.getRepayNo() + "_" + repayResult.getOrderNo();
    }

    public static ProcessResult createPausedProcessResult(String pauseMessage, Boolean isSaveProcessInfo) {
        return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).message(pauseMessage).isSaveProcessInfo(isSaveProcessInfo).build();
    }

    public static ProcessResult createSuccessProcessResult() {
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).isSaveProcessInfo(true).build();
    }

    private long getWaitTime(String bank) {
        Map<String, Map<String, Object>> bankProperties = configs.getBankProperties();
        if (MapUtils.isEmpty(bankProperties)) {
            return RE_SEND_MQ_DIFF_MINUTES;
        }
        Map<String, Object> bankMap = bankProperties.get(bank);
        if (MapUtils.isEmpty(bankMap)) {
            return RE_SEND_MQ_DIFF_MINUTES;
        }
        Integer retryMinutes = (Integer) bankMap.get("batchDeductMqRetryMinutes");
        return Objects.isNull(retryMinutes) ? RE_SEND_MQ_DIFF_MINUTES : retryMinutes;
    }

}
