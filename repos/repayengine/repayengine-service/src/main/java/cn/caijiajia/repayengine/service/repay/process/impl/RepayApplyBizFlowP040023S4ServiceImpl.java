package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.accountingconfig.AccountingConfigProvider;
import cn.caijiajia.bankgateway.rpc.BankgatewayRpc;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feeclearing.rpc.feign.SettleCalculateFeignClient;
import cn.caijiajia.feeclearing.rpc.feign.SplitProfitsTrialFeignClient;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillSplitter;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 应还本息费初始化节点
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040023S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepaymentBillSplitter repaymentBillSplitter;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Autowired
    private SplitProfitsTrialFeignClient splitProfitsTrialFeignClient;

    @Autowired
    private SettleCalculateFeignClient settleCalculateFeignClient;

    @Autowired
    private BankgatewayRpc bankgatewayRpc;

    @Autowired
    private AccountingConfigProvider accountingConfigProvider;

    @Autowired
    private IClearingService clearingService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040023S4;

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
    }

    @Override
    public void destroy() {

    }

    /**
     * 本息费信息初始化
     */
    @Override
    public ProcessResult process(RepayApplyContext repayApplyContext) {

        RepayApplyBo repayApplyBo = repayApplyContext.getBo();

        try {
            List<BaseRepaymentBill> repaymentBillList = repayApplyBo.getRepaymentBillList();

            repaymentBillList.forEach(repaymentBillItem -> {
                if (repaymentBillItem.getRepaymentBillNo().equals(repayApplyBo.getCurrentRepaymentBillNo()) && BooleanUtils.isFalse(repaymentBillItem.getDecisionRoute())) {
                    repaymentBillItem.setDecisionRoute(Boolean.TRUE);
                }
            });
        } catch (Exception e) {
            RE_LOG.suppressWarn(e, LogPayLoad.of("应还本息费初始化发生异常", null));
            return createErrorProcessResult(e.getMessage());
        }

        return createSuccessProcessResult();
    }

}