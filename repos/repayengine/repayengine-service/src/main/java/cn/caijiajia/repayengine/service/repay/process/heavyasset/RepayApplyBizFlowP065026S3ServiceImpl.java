package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.client.FacadeBankGateWayClient;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.RepayChannelStrategyInputAssembler;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 蚁盾决策输入项准备
 *
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP065026S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private FacadeBankGateWayClient facadeBankGateWayClient;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private RepayChannelStrategyInputAssembler repayChannelStrategyInputAssembler;

    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P065026S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        try {
            dealInitFacts(processContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "蚁盾决策输入项准备「P065026S3」异常");
            throw e;
        }
    }

    private void dealInitFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();

        //添加还款视图埋点
        repayFlowTraceProxy.repayApplyStrategy(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        List<StagePlanItem> stagePlanItemList = repaymentBill.getStageOrderItemList().stream()
                .map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        RepayTrialBill repayTrialBill = repayTrialService.safetyGetOneByTrialBillNo(repaymentBill.getRepaymentBillNo());
        StagePlanItem stagePlanItem = stagePlanItemList.get(0);
        BankStageOrderBo bankStageOrderBo = getBankStageOrderBo(stagePlanItem.getAssetBank(), stagePlanItem.getAssetId(),stagePlanItem.getStageOrderNo(), repayContext.getUid());
        Map<String, Object> routeFacts = repayChannelStrategyInputAssembler.assembleFacts(repayApplyBo,payToolItemList, stagePlanItemList, repayTrialBill, bankStageOrderBo, repayContext.getStageOrderWrapperList());
        processContext.addFacts(routeFacts);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT);
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }

    private BankStageOrderBo getBankStageOrderBo(BankEnum assetBank, String assetId, String orderNo, String uid) {
        if (assetBank == BankEnum.FOCUS_LOAN) {
            if (configFunctions.focusLoanCore(assetBank, assetId)) {
                Optional<BankStageOrderBo> bankStageOrderBo = facadeBankGateWayClient.getBankStageOrderBo(uid, assetBank, assetId, orderNo);
                return bankStageOrderBo.orElseThrow(() -> REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY));
            }
        }
        GetStageOrderReq getStageOrderReq = GetStageOrderReq.builder()
                .orderNo(orderNo)
                .bank(assetBank.name())
                .uid(uid)
                .build();
        BankStageOrderBo stageOrder = bankGateWayClient.getStageOrder(getStageOrderReq);
        if(Objects.isNull(stageOrder)){
            throw REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
        return stageOrder;
    }
}
