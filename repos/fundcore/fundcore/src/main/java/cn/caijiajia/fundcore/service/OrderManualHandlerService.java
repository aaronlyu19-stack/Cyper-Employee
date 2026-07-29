package cn.caijiajia.fundcore.service;

import cn.caijiajia.fundcore.constant.flow.BizFlowConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 订单人工处理服务类
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class OrderManualHandlerService {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private DistributedLock distributedLock;

    private static final String REPAY_FAIL_MESSAGE = "订单处理超时，系统自动置失败";

    private static final String REPAY_FAIL_CODE = "FAIL_0000";

    /**
     * 业务流置上下文置失败
     * 1、业务流创建时间距离当前时间超过一定时间，可配置，没有按默认配置
     * 2、状态返回处理中
     * 3、在10分钟前还有执行过业务流查询
     * 4、资方在灰度配置中
     */
    @Transactional(rollbackFor = Exception.class)
    public void setRepayResultFailed(String bizSerial, String failReason) {
        failReason = StringUtils.isBlank(failReason) ? REPAY_FAIL_MESSAGE : failReason;
        String lockKey = String.format(BizFlowConstant.FLOW_LOCK_PREFIX, bizSerial);
        boolean isLocked = distributedLock.tryLock(lockKey);
        if (!isLocked) {
            log.warn("卡单置失败,分布式锁获取失败，执行出错,lockKey={}", lockKey);
            return;
        }
        try {
            TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
            if (transLog == null || !TransResultStatus.UNKNOWN.toString().equals(transLog.getResult())) {
                return;
            }
            log.info("bizSerial开始执行更新操作{}", bizSerial);
            // 更新trans_log,状态失败
            transLogService.updateTransLogFail(bizSerial, failReason, REPAY_FAIL_CODE, RejectPhaseEnum.REPAY_FAILED_IN.name());
            // 更新业务流2张表
            bfFlowService.updateFlowStatusToSuc(Lists.newArrayList(bizSerial));
        } finally {
            distributedLock.unlock(lockKey);
        }

    }

}
