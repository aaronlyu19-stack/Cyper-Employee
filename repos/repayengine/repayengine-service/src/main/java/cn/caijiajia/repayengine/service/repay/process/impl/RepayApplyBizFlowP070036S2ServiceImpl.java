package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeDetailByDeduct;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.constants.RepayOffStatusEnum;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loan.proxy.LoanRepayFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.client.feign.FeecalculatorClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.constant.RedisConstant;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.msg.DeductProcessMonitorMsg;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.adjustment.HeavyAssetAdjustmentService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillUtils;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.bo.StagePlanStatus;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillHandler;
import cn.caijiajia.repayengine.service.impl.repayapply.RepayApplyServiceImpl;
import cn.caijiajia.repayengine.service.income.IIncomeService;
import cn.caijiajia.repayengine.service.income.LoanIncomeV2Service;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.sunline.feignclient.model.tfc.IncomeBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.RepayIncomeReqFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @desc：入账 <p>直接使用loancore入账接口</p>
 * @date：2021-03-10
 * @author：baizhaojun
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070036S2ServiceImpl extends AbstractRepayBizFlowServiceImpl {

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
    private LoanCoreRepayService loanCoreRepayService;

    @Autowired
    private LoanCoreQueryServiceImpl loanCoreQueryService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private RedisService redisService;

    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;

    @Autowired
    private RepayEngineProducer repayEngineProducer;


    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070036S2;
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
        return createSuccessProcessResult();
    }

    private void doBatchRepayIncome(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        //获取所有待处理的扣款单
        List<DeductBill> currentDeductBillList = repayApplyBo.getCurrentDeductBillList();
        if (CollectionUtils.isEmpty(currentDeductBillList)) {
            currentDeductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
            currentDeductBillList = currentDeductBillList.stream().filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus())).sorted(Comparator.comparing(BaseDeductBill::getDeductSeqNo)).collect(Collectors.toList());
        }

        //扣款成功，则需要入账，否则直接更新当前扣款单为入账失败
        if (CollectionUtils.isEmpty(currentDeductBillList)) {
            return;
        }
        DeductBillUtils.arrangeDeductSeqNo(currentDeductBillList);
        RepayIncomeReqFeign feign = buildRepayIncomeReqFeign(repayApplyBo, currentDeductBillList);
        List<StageOrderWrapper> stageOrderWrapperList = repayContext.getStageOrderWrapperList();

        List<String> stageOrderNoList = calcOrderList(repayContext.getReq().getStageRepayApplyList());
        List<String> stagePlanNoList = calcPlanList(repayContext.getReq().getStageRepayApplyList());
        if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
            stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayContext.getUid(), stageOrderNoList,
                    stagePlanNoList, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
            checkStageOrderWrapper(Sets.newHashSet(stageOrderNoList), stageOrderWrapperList);
        }
        IncomeTrialRespV2 incomeTrialResp = buildIncomeTrialResp(repayApplyBo);
        Map<String, BaseDeductBill> baseDeductBillMap = currentDeductBillList.stream().peek(o -> o.setDeductBillExtInfo(o.getExtInfo())).collect(Collectors.toMap(BaseDeductBill::getIncomeSerialNo, Function.identity()));
        RepayIncomeReq repayIncomeReq = loanIncomeV2Service.buildRepayIncomeReqV2(repayContext, null, incomeTrialResp, null, baseDeductBillMap);
        RepayIncomeResp repayIncomeResp = loanRepayFeignClientProxy.repayIncome(repayIncomeReq);
        // RepayIncomeResp repayIncomeResp = loanCoreRepayService.repayIncomeV2(feign, stageOrderWrapperList);
        //入账信息持久化
        Map<String, DeductBill> deductBillMap = currentDeductBillList.stream().collect(Collectors.toMap(DeductBill::getIncomeSerialNo, Function.identity()));
        incomeService.insertFromIncomeTrialV3(repayContext.getBo(), deductBillMap, feign, repayIncomeResp);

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
            if (repayIncomeResp.getSettlePlans().contains(stagePlanItem.getStagePlanNo())) {
                stagePlanItem.setLendStatus(StagePlanStatus.PAY_OFF.name());
            }
        });
        repayContext.getBo().setStagePlanItemList(stagePlanItemList);
        //更新还款结果扩展域名（减免金额）
        repayApplyService.addExtInfoKV(repayContext.getBo().getRepayApplyNo(), Constant.REPAY_DEDUCTED_AMOUNT, String.valueOf(ObjectUtils.defaultIfNull(repayIncomeResp.getEarlySettleAmount(), 0)));

    }

    private IncomeTrialRespV2 buildIncomeTrialResp(RepayApplyBo repayApplyBo) {
        List<IncomeDetailByDeduct> incomeDetailByDeductList = Lists.newArrayList();
        repayApplyBo.getRepaymentDetailByDeducts().forEach(repaymentDetailByDeduct -> {
            IncomeDetailByDeduct incomeDetailByDeduct = IncomeDetailByDeduct.builder()
                    .bizSerial(repaymentDetailByDeduct.getBizSerial())
                    .incomeSerial(repaymentDetailByDeduct.getBizSerial())
                    .couponUseAmount(repaymentDetailByDeduct.getCouponUseAmount())
                    .incomeOrder(repaymentDetailByDeduct.getIncomeOrder())
                    .incomeOrderTrials(repayTrialV3Tool.convert2IncomeOrderTrialList(repaymentDetailByDeduct.getRepaymentOrderInfos()))
                    .build();
            incomeDetailByDeductList.add(incomeDetailByDeduct);
        });

        return IncomeTrialRespV2.builder()
                .incomeDetailByDeducts(incomeDetailByDeductList)
                .reduceValue(null)
                .repayDate(DateUtil.toDate(repayApplyBo.getRepayApplyDate()))
                .build();
    }

    private List<String> calcOrderList(List<RepayApplyReq.StageRepayApply> stageRepayApplyList) {
        return stageRepayApplyList.stream().map(RepayApplyReq.StageRepayApply::getStageOrderNo).distinct().collect(Collectors.toList());
    }

    private List<String> calcPlanList(List<RepayApplyReq.StageRepayApply> stageRepayApplyList) {
        return stageRepayApplyList.stream().map(RepayApplyReq.StageRepayApply::getStagePlanNo).distinct().collect(Collectors.toList());
    }

    private void checkStageOrderWrapper(Set<String> stageOrderNoSet, List<StageOrderWrapper> stageOrderWrapperList) {
        if (CollectionUtils.isEmpty(stageOrderWrapperList) || stageOrderNoSet.size() != stageOrderWrapperList.size()) {
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
        for (StageOrderWrapper stageOrderWrapper : stageOrderWrapperList) {
            stageOrderNoSet.remove(stageOrderWrapper.getStageOrderNo());
        }
        if (CollectionUtils.isNotEmpty(stageOrderNoSet)) {
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
    }

    /**
     * 注意：新核心入账时，incomeNo必须大于0，程序已做兼容
     */
    private RepayIncomeReqFeign buildRepayIncomeReqFeign(RepayApplyBo repayApplyBo, List<DeductBill> deductSuccessBillList) {
        Map<String, DeductBill> deductBillMapByDeductBillNo = deductSuccessBillList.stream().collect(Collectors.toMap(DeductBill::getDeductBillNo, Function.identity()));
        List<RepaymentDetailByDeduct> repaymentDetailByDeducts = repayApplyBo.getRepaymentDetailByDeducts();
        List<IncomeBoFeign> incomeBoFeignList = repaymentDetailByDeducts.stream()
                .map(repaymentDetailByDeduct -> buildIncomeBoFeign(repaymentDetailByDeduct, deductBillMapByDeductBillNo.get(repaymentDetailByDeduct.getBizSerial())))
                .collect(Collectors.toList());
        RepayIncomeReqFeign feign = new RepayIncomeReqFeign();
        feign.setUid(repayApplyBo.getUid());
        feign.setOrigExtBizOrderId(repayApplyBo.getRepayApplyNo());
        feign.setRepayDate(DateUtil.toDate(repayApplyBo.getRepayApplyDate()));
        feign.setBillNoList(calcIncomeStageOrderNo(repaymentDetailByDeducts));
        feign.setTotalAmount(deductSuccessBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum());
        feign.setRepayIncomeBos(incomeBoFeignList);
        return feign;
    }

    private List<String> calcIncomeStageOrderNo(List<RepaymentDetailByDeduct> repaymentDetailByDeducts) {
        return repaymentDetailByDeducts.stream()
                .map(RepaymentDetailByDeduct::getRepaymentOrderInfos)
                .flatMap(Collection::stream)
                .map(IncomeOrderTrialFeign::getBillNo)
                .distinct()
                .collect(Collectors.toList());
    }

    private IncomeBoFeign buildIncomeBoFeign(RepaymentDetailByDeduct repaymentDetailByDeduct, DeductBill deductBill) {
        IncomeBoFeign feign = new IncomeBoFeign();
        feign.setExtBizOrderId(repaymentDetailByDeduct.getBizSerial());
        feign.setAmount(deductBill.getRealDeductAmount());
        feign.setChannel(PayType.isWechatPay(deductBill.getPayType()) ? deductBill.fetchExtInfo().getWeChatSubAppPayChannel() : deductBill.fetchExtInfo().getRepayChannel());
        feign.setIncomeNo(deductBill.getDeductSeqNo());
        feign.setIncomeOrderTrialList(repaymentDetailByDeduct.getRepaymentOrderInfos());
        return feign;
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
    }

}
