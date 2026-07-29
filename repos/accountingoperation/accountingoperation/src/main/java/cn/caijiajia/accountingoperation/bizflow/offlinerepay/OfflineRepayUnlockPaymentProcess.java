package cn.caijiajia.accountingoperation.bizflow.offlinerepay;


import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.service.PostLoanService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayEndProcessService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;


/**
 * <pre>
 * 解锁挂账
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/30
 */
@Service("offlineRepayUnlockPaymentProcess")
@Slf4j
public class OfflineRepayUnlockPaymentProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {

    @Autowired
    private OfflineRepayEndProcessService offlineRepayEndProcessService;

    @Autowired
    private PostLoanService postLoanService;


    @Override
    protected ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext,
                                    OfflineRepayReserveContext context) {
        log.info("offlineRepayEndProcess start {} ", context.getReserveNo());
        OfflineRepayReserveProcess repayReserveProcess = context.getRepayReserveProcess();
        String matchBankSerial = repayReserveProcess.getMatchBankSerial();
        String reserveNo = repayReserveProcess.getReserveNo();
        if (StringUtils.isBlank(matchBankSerial)) {
            return createErrorProcessResult(context.getReserveNo()+":没有关联的挂帐流水号");
        }
        // 更新预约状态为失败，并释放挂帐流水的冻结金额
        offlineRepayEndProcessService.process(processContext, context);
        // 清除贷后金额查询缓存
        String uid = context.getRepayReserveProcess().getUid();
        postLoanService.deletePostLoanQueryCache(Collections.singletonList(uid));
        // 线下还款工单状态置为失败
        offlineRepayEndProcessService.updateOfflineRepayWorkOrder(reserveNo);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "线下解锁挂账";
    }
}
