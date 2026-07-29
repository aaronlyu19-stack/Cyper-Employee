package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.req.repay.IncomeTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.constants.RepayOffStatusEnum;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.loan.proxy.LoanRepayFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.client.feign.FeecalculatorClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.constant.RedisConstant;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.msg.DeductProcessMonitorMsg;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.vo.CouponDeductVo;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.adjustment.HeavyAssetAdjustmentService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillHandler;
import cn.caijiajia.repayengine.service.impl.repayapply.RepayApplyServiceImpl;
import cn.caijiajia.repayengine.service.income.IIncomeService;
import cn.caijiajia.repayengine.service.income.LoanIncomeV2Service;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @desc：入账试算与入账确认节点 所有还款 bizflow process 中最"重"的节点，feecalculator-入账试算和loan-入账接口存在严重耦合不便拆开，同时避免额外的存储
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070036S1ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    public static final String INCOME = "INCOME";

    @Autowired
    private LoanClient loanClient;
    @Autowired
    private LoanIncomeV2Service loanIncomeV2Service;
    @Autowired
    private RepayApplyServiceImpl repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private FeecalculatorClient feecalculatorClient;
    @Autowired
    private LoanRepayFeignClientProxy loanRepayFeignClientProxy;
    @Autowired
    private CouponClient couponClient;
    @Autowired
    private IRepayDataService repayDataService;
    @Autowired
    private RepaymentBillHandler repaymentBillHandler;
    @Autowired
    private IIncomeService incomeService;
    @Autowired
    private HeavyAssetAdjustmentService heavyAssetAdjustmentService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private RedisService redisService;

    @Autowired
    private RepayEngineProducer repayEngineProducer;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;


    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070036S1;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        try {
            doBatchRepayIncome(repayContext);
        } catch (CjjServerException | CjjClientException e) {
            return createPausedProcessResult(e.getLocalizedMessage());
        }
        //更新提前结清
        return createSuccessProcessResult();
    }

    private void doBatchRepayIncome(RepayApplyContext repayContext) {
        //添加还款视图埋点
        repayFlowTraceProxy.dealRepayIncome(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        //获取所有待处理的扣款单
        List<BaseDeductBill> deductBillList = deductBillService.getDeductBillList(repayContext.getBo().getRepayApplyNo(), null);

        //扣款失败的扣款单直接置为入账失败
        updateDeductFailedBill(deductBillList);

        //获取当前要入账的扣款单
        List<BaseDeductBill> deductSuccessBillList = fetchDeductSuccessBill(deductBillList);

        //扣款成功，则需要入账，否则直接更新当前扣款单为入账失败
        if (CollectionUtils.isEmpty(deductSuccessBillList)) {
            return;
        }

        IncomeTrialReqV2 incomeTrialReq = loanIncomeV2Service.buildIncomeTrialReqV2(repayContext, deductSuccessBillList, null);
        //埋点场景
        incomeTrialReq.setFlowScene(INCOME);
        incomeTrialReq.setUid(repayContext.getUid());
        IncomeTrialRespV2 incomeTrialResp = feecalculatorClient.incomeTrialV2(incomeTrialReq);
        Map<String, BaseDeductBill> deductBillMap = deductSuccessBillList.stream().collect(Collectors.toMap(BaseDeductBill::getIncomeSerialNo, Function.identity()));
        //还款入账(不支持优惠券)
        //RepayIncomeResp repayIncomeResp = loanIncomeV2Service.repayIncomeV2(repayContext, deductSuccessBillList, incomeTrialResp, null);
        RepayIncomeReq repayIncomeReq = loanIncomeV2Service.buildRepayIncomeReqV2(repayContext, deductSuccessBillList, incomeTrialResp, null, deductBillMap);
        RepayIncomeResp repayIncomeResp = loanRepayFeignClientProxy.repayIncome(repayIncomeReq);

        //入账信息持久化
//        incomeService.insertFromIncomeTrial(repayContext.getBo(), deductBillMap, repayIncomeReq, repayIncomeResp);

        //更新入账
        if (!ObjectUtils.allNotNull(repayIncomeResp, repayIncomeResp.getRepayDetailBos())) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION);
        }

        repayIncomeResp.getRepayDetailBos().stream().forEach(repayDetailBo -> {
            DeductBill deductBill = deductBillService.getByDeductBillNo(repayDetailBo.getIncomeDetail());
            saveDeductProcessResult(repayDetailBo, deductBill, null);
        });


        //结清订单状态更新
        List<StagePlanItem> stagePlanItemList = repayContext.getBo().getStagePlanItemList();
        stagePlanItemList.forEach(stagePlanItem -> {
            if (repayIncomeResp.getSettleOrders().contains(stagePlanItem.getStageOrderNo())) {
                stagePlanItem.setOrderStatus(StageOrderStatus.PAY_OFF.name());
            }
        });
        repayContext.getBo().setStagePlanItemList(stagePlanItemList);
        //更新还款结果扩展域名（减免金额）
        repayApplyService.addExtInfoKV(repayContext.getBo().getRepayApplyNo(), Constant.REPAY_DEDUCTED_AMOUNT, String.valueOf(ObjectUtils.defaultIfNull(repayIncomeResp.getEarlySettleAmount(), 0)));
    }


    /**
     * 从扣款单列表中当前需要入账的扣款单（非优惠券/折扣券类型）
     *
     * @param deductBillList 扣款单列表
     * @return
     */
    private List<BaseDeductBill> fetchDeductSuccessBill(List<BaseDeductBill> deductBillList) {
        return deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus()))
                .filter(item -> !PayType.isCouponPay(item.getPayType()))
                .filter(item -> !PayType.isDeductPay(item.getPayType()))
                //扣款顺序，重要
                .sorted(Comparator.comparing(BaseDeductBill::getDeductSeqNo))
                .collect(Collectors.toList());
    }

    /**
     * 从扣款单列表中当前需要入账的扣款单（非优惠券/折扣券类型）
     *
     * @param deductBillList 扣款单列表
     * @return
     */
    private void updateDeductFailedBill(List<BaseDeductBill> deductBillList) {
        deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_FAILED.equals(item.getDeductStatus()))
                .filter(item -> !PayType.isCouponPay(item.getPayType()))
                .filter(item -> !PayType.isDeductPay(item.getPayType()))
                .forEach(item -> {
                    DeductBill deductBill = deductBillService.getByDeductBillNo(item.getDeductBillNo());
                    repayDataService.repayDeductBillFailure(deductBill);
                });
    }

    /**
     * 入账结果更新
     *
     * @param repayDetailBo    -扣款单入账结果
     * @param repayDeductBill  - 本次入账扣款单
     * @param couponDeductBill -本次入账优惠券，如有，没有传null
     */
    private RepayStatus saveDeductProcessResult(RepayDetailBo repayDetailBo, DeductBill repayDeductBill, DeductBill couponDeductBill) {

        if (repayDetailBo != null) {
            List<RepayDetailBo.RepayDetailPlan> repayDetails = repayDetailBo.getRepayDetailPlanList();
            repayDetails = repayDetails.stream().filter(repayDetail -> repayDetail.getRealRepayAmount() > 0).collect(Collectors.toList());
            repayDeductBill.getExtInfo().setRepayDetailList(repayDetails);
        }
        if (RepayOffStatusEnum.PARTIAL_REPAYING.equals(repayDetailBo.getRepayStatus())
                || RepayOffStatusEnum.PARTIAL_REPAID.equals(repayDetailBo.getRepayStatus())
                || RepayOffStatusEnum.REPAID.equals(repayDetailBo.getRepayStatus())) {
            repayDeductBill.setDeductStatus(DeductStatus.RECORD_SUCCESS);
        } else {
            repayDeductBill.setDeductStatus(DeductStatus.RECORD_FAILED);
        }

        switch (repayDeductBill.getDeductStatus()) {
            case RECORD_SUCCESS:
                if (ObjectUtils.allNotNull(couponDeductBill)) {
                    couponDeductBill.setDeductStatus(DeductStatus.RECORD_SUCCESS);
                    deductBillService.updateSuccessAmountAndStatusAndExtInfo(couponDeductBill.getDeductBillNo(), couponDeductBill.getDeductAmount(), couponDeductBill.getRealDeductAmount(), couponDeductBill.getDeductStatus(), couponDeductBill.fetchExtInfo());
                }
                return repayDataService.repayDeductBillSuccessful(repayDeductBill);
            case RECORD_FAILED:
                //如果入账失败，优惠券已使用金额不变化
            default:
                if (ObjectUtils.allNotNull(couponDeductBill)) {
                    couponDeductBill.setDeductStatus(DeductStatus.RECORD_FAILED);
                    deductBillService.updateFailureAmountAndStatusAndExtInfo(couponDeductBill.getDeductBillNo(), couponDeductBill.getDeductStatus(), couponDeductBill.fetchExtInfo());
                }
                return repayDataService.repayDeductBillFailure(repayDeductBill);
        }


    }

    @Override
    public void postMonitor(RepayApplyContext repayContext) {
        try {
            // 发送扣款入账消息
            if (repayEngineProducer.canSenderMsg(repayContext.getBo().getRepayWay().name())) {
                List<BaseDeductBill> deductBillList = deductBillService.getDeductBillList(repayContext.getBo().getRepayApplyNo(), null);

                deductBillList.stream()
                        .filter(deductBill -> DeductStatus.RECORD_SUCCESS.equals(deductBill.getDeductStatus())
                                || DeductStatus.RECORD_FAILED.equals(deductBill.getDeductStatus()))
                        .forEach(deductBill -> {
                            String deductEndTimekey = RedisConstant.REPAYENGNE_REPAY_DEDUCTBILL_END_TIME + "_" + deductBill.getDeductBillNo();
                        });
            }
        } catch (Exception e) {
            log.warn("还款监控消息发送异常,repayApplyNo=" + repayContext.getBo().getRepayApplyNo(), e);
        }
    }
}
