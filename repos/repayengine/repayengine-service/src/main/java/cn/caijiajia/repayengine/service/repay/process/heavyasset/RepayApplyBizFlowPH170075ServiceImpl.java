package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.rebate.RebateBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.rebate.IRebateService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.httpclient.HttpClientError;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 优惠返现记录
 * @author: wuqingwu
 * @create: 2023/09/13 17:17
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170075)
public class RepayApplyBizFlowPH170075ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Autowired
    private IRebateService rebateService;
    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170075;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //添加还款视图埋点
        repayFlowTraceProxy.repayRebate(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        RepayApplyBo repayContextBo = repayContext.getBo();
        // 1.本次还款的分期
        // 本次还款涉及的订单号
        List<String> stageOrderNoList = repayContextBo.getStagePlanItemList().stream()
                .map(StagePlanItem::getStageOrderNo)
                .distinct()
                .collect(Collectors.toList());
        // 本次还款导致的结清分期号
        List<String> stagePlanNoList = repayContextBo.getStagePlanItemList().stream()
                .filter(stagePlanItem -> StagePlanStatus.PAY_OFF.name().equals(stagePlanItem.getLendStatus()))
                .map(StagePlanItem::getStagePlanNo)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(stagePlanNoList)) {
            return createPausedProcessResult(ErrorCode.STAGE_PLAN_NOT_FOUND_FOR_REBATE_BILL.getMsg());
        }

        List<StageOrderWrapper> stageOrderWrapperList = rebateService.refreshStageOrderWrapperIfPayOff(repayContextBo.getUid(), stageOrderNoList, stagePlanNoList);
        if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
            return createPausedProcessResult(ErrorCode.STAGE_PLAN_NOT_FOUND_FOR_REBATE_BILL.getMsg());
        }
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayContextBo.getCurrentRepaymentBillNo());
        String repayCardNo = deductBillList.stream().filter(item -> PayType.isCard(item.getPayType())).findFirst().orElse(DeductBill.builder().build()).getPayInstrumentNo();

        // 2.构建本次结清分期对应的rebate_bill
        List<RebateBill> rebateBillList = rebateService.buildRebateBillList4StageOrders(repayContextBo.getUid(), repayContextBo.getRepayApplyNo(), stageOrderWrapperList,repayCardNo);
        if (CollectionUtils.isEmpty(rebateBillList)) {
            return createPausedProcessResult(ErrorCode.REPAY_ORDER_NO_NEED_REBATE.getMsg());
        }
        //新增逻辑。卡号或溢缴款账户为空，通知下游。同时置为ABORTED
        List<RebateBill> nonePayNoRebateBillList = rebateBillList.stream().filter(rebateBill -> RebateStatus.INIT.name().equals(rebateBill.getRebateStatus()) && StringUtils.isBlank(rebateBill.getPayNo())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(nonePayNoRebateBillList)){
            try {
                rebateService.notifyRebateInfo2Loan(nonePayNoRebateBillList, RefundIncomeReq.RequestEnum.APPLY_REBATE);
            } catch (HttpClientError | CjjServerException | CjjClientException e) {
                return createPausedProcessResult("优惠返现通知异常");
            }
            rebateBillList.stream().filter(
                    rebateBill -> RebateStatus.INIT.name().equals(rebateBill.getRebateStatus()) && StringUtils.isBlank(rebateBill.getPayNo()))
                    .forEach(rebateBill -> {
                        rebateBill.setRebateStatus(RebateStatus.ABORTED.name());
                        rebateBill.setRebateDesc("已记账,没有可用的退款账户,退款单自动废弃");
                    });
        }
        // 3.生成本次用户还款已结清分期优惠返现事件（批量）
        List<RebateBill> initRebateBills = rebateService.doInitRebateEvent(repayContext.getUid(), rebateBillList);


        if (CollectionUtils.isEmpty(initRebateBills)) {
            return createPausedProcessResult(ErrorCode.REPAY_ORDER_REBATE_BILLS_IS_NULL_NO_NEED_REBATE.getMsg());
        }

        //添加还款视图埋点
        repayFlowTraceProxy.rebateBill(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());



        // 4.通知loan应返现
        try {
            rebateService.notifyRebateInfo2Loan(initRebateBills, RefundIncomeReq.RequestEnum.APPLY_REBATE);
        } catch (HttpClientError | CjjServerException | CjjClientException e) {
            return createPausedProcessResult("优惠返现通知异常");
        }
        return createSuccessProcessResult();
    }
}
