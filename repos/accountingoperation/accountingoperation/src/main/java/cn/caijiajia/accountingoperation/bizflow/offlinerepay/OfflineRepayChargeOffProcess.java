package cn.caijiajia.accountingoperation.bizflow.offlinerepay;


import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.service.repayreserve.ChargeOffProcessService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 销账
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/30
 */
@Service("offlineRepayChargeOffProcess")
@Slf4j
public class OfflineRepayChargeOffProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {

    @Autowired
    private ChargeOffProcessService chargeOffProcessService;
    @Autowired
    private DistributedLock distributedLock;

    @Override
    public ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext,
                                    OfflineRepayReserveContext reserveProcess) {
        log.info("offlineRepayChargeOffProcess start {} ", reserveProcess.getReserveNo());
        String redisKey = Constants.OFFLINE_REPAY_CHARGEOFF_LOCK + reserveProcess.getRepayReserveProcess().getUid();
        try {
            distributedLock.lock(redisKey);
            chargeOffProcessService.process(processContext, reserveProcess, ChargeSubTypeEnum.OFFLINE_REPAY_ORDER);
        } catch (Exception e) {
            log.warn("offlineRepayChargeOffProcess {} = ", reserveProcess.getReserveNo(), e);
            throw Checker.bizFlowRetryException(reserveProcess.getReserveNo()+":重试销账节点");
        } finally {
            distributedLock.unlock(redisKey);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "销账";
    }
}
