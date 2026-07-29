package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.hbloandeal.annotation.BizAopSlice;
import cn.caijiajia.hbloandeal.aspect.BizScenario;
import cn.caijiajia.hbloandeal.bo.configs.EarlySettleTipBo;
import cn.caijiajia.hbloandeal.bo.repay.RepayAnyAmountDetailBo;
import cn.caijiajia.hbloandeal.common.bo.PoundageInfo;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleTip;
import cn.caijiajia.hbloandeal.common.bo.repay.PopInfo;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayAmountDetailInfo;
import cn.caijiajia.hbloandeal.common.req.RepayCheckReq;
import cn.caijiajia.hbloandeal.common.resp.RepayCheckResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.TradeOrderDelegator;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.service.LandBankRepayTrialService;
import cn.caijiajia.hbloandeal.service.PendingRepaymentService;
import cn.caijiajia.hbloandeal.service.card.SupportSetDefaultCardService;
import cn.caijiajia.hbloandeal.service.impl.LoandealRepayServiceImpl;
import cn.caijiajia.hbloandeal.service.repayment.RepayCheckService;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.loan.common.dto.GetStageOrderDto;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrderInfoResp;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.Resp.OrderInfoResp;
import cn.caijiajia.loanproduct.common.constant.BaseEnum;
import cn.caijiajia.loanproduct.common.constant.LoanProductConstants;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.STAGE_PLAN_NOT_CHECK_CODE;

/**
 * 还款校验
 *
 * @author shehong
 * @date 2019/7/10
 */
@Service
@Slf4j
public class RepaymentCheckService {

    public static final String DETAILS = "DETAILS";

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    @Autowired
    private CommonService commonService;

    @Autowired
    private PendingRepaymentService pendingRepaymentService;

    @Autowired
    private RepayCheckService repayCheckService;

    @Autowired
    private LoandealRepayServiceImpl loandealRepayService;

    @Autowired
    private CommonCheckService commonCheckService;

    @Autowired
    private RepayAnyService repayAnyService;

    @Autowired
    private RepayAmountDetailService repayAmountDetailService;

    @Autowired
    private TradeOrderDelegator tradeOrderDelegator;

    @Autowired
    private EarlySettleService earlySettleService;

    @Autowired
    private Configs configs;

    @Autowired
    private RepayAuditService repayAuditService;

    @Autowired
    private LandBankRepayTrialService repayTrialService;

    @Autowired
    private SupportSetDefaultCardService supportSetDefaultCardService;

    @Autowired
    private RepayDictService repayDictService;

    private static final String SEAMLESS_ORDER_KEY = "SEAMLESS";


    /**
     * 还款校验（借还详情还款校验）
     *
     * @param repayCheckReq
     * @return RepayCheckResp
     */
    @BizAopSlice(scenario = BizScenario.DETAIL_REPAY_CHECK)
    public RepayCheckResp checkRepayment(RepayCheckReq repayCheckReq) {
        checkReq(repayCheckReq);
        String uid = repayCheckReq.getUid();
        List<String> stagePlanNoList = repayCheckReq.getStagePlanNoList();

        //还款校验
        commonCheckService.checkRepay(uid, stagePlanNoList, PendingRepaymentTypeEnum.THIRTY_DAY.name(), DETAILS);
        List<StagePlanResp> stagePlanList = getStagePlanList(stagePlanNoList, uid);
        String orderNo = stagePlanList.get(0).getOrderNo();
        RepayCheckResp repaymentResult = new RepayCheckResp();
        String behaviorId = UUID.randomUUID().toString();
        repaymentResult.setBehaviorId(behaviorId);
        //客服审核预提交
        PopInfo popInfo = repayAuditService.getPopInfoByStageRepay(uid, stagePlanList);
        if (popInfo != null) {
            repaymentResult.setShowDialog(true);
            repaymentResult.setPopInfo(popInfo);
            repaymentResult.setEarlySettleOrderNoList(Lists.newArrayList(orderNo));
            repaymentResult.setEarlySettle(true);
            repaymentResult.setStatus(BaseEnum.SUCCESS.toString());
            return repaymentResult;
        }
        try {
            boolean earlySettleDisplay = earlySettleService.earlySettleDisplaySupported(repayCheckReq.getUid(), repayCheckReq.getStagePlanNoList(), null);
            //大地需要试算
            boolean isLandBank = repayTrialService.landBankRepayTrial(repayCheckReq.getUid(), repayCheckReq.getStagePlanNoList(), null);
            if (earlySettleDisplay || isLandBank) {
                buildCheckResp(repaymentResult, uid, stagePlanNoList, orderNo);
            } else {
                //获取订单信息
                StageOrderInfoResp stageOrder = getStageOrder(orderNo, uid);

                //获取还款金额
                Integer repayAmount = getRepayAmount(stagePlanList);
                setAmount(repaymentResult, stageOrder, stagePlanNoList, repayAmount);
                //随借随还金额处理
                setRepayAnyAmount(repaymentResult, stagePlanNoList, uid);
                //资金方
                String assetBank = stageOrder.getBank();
                repaymentResult.setAssetBank(assetBank);
                setPopInfo(repaymentResult, assetBank);
            }

            repaymentResult.setStatus(BaseEnum.SUCCESS.toString());

        } catch (Exception e) {
            log.warn("uid: " + uid, e);
            repaymentResult.setStatus(BaseEnum.FAILED.toString());
            repaymentResult.setMessage(e.getMessage());
            if (e instanceof CjjClientException) {
                repaymentResult.setStagePlanNoList(stagePlanNoList);
                repaymentResult.setErrorCode(((CjjClientException) e).getCode());
            } else {
                throw e;
            }
        }

        return repaymentResult;
    }


    private Integer getRepayAmount(List<StagePlanResp> stagePlanList) {
        int repayAmount = 0;
        if (!stagePlanList.isEmpty()) {
            repayAmount = stagePlanList.stream().mapToInt(StagePlanResp::getLeftAmount).sum();
        }
        return repayAmount;
    }


    public List<StagePlanResp> getStagePlanList(List<String> stagePlanNoList, String uid) {
        QueryPlanListReq queryPlanListDto = new QueryPlanListReq();
        queryPlanListDto.setPlanNoList(stagePlanNoList);
        queryPlanListDto.setUid(uid);
        return loanOrderFeignClient.getPlanInfo(queryPlanListDto);
    }

    public StageOrderInfoResp getStageOrder(String orderNo, String uid) {
        GetStageOrderDto getStageOrderDto = new GetStageOrderDto();
        getStageOrderDto.setOrderNo(orderNo);
        getStageOrderDto.setUid(uid);
        return loanOrderFeignClient.getStageOrder(getStageOrderDto.getOrderNo(), getStageOrderDto.getUid());
    }


    private void setAmount(RepayCheckResp repaymentResult, StageOrderInfoResp stageOrder, List<String> stagePlanNoList, Integer totalRepayAmount) {
        if (commonService.isSeamless(stageOrder.getBank())) {
            BankStageOrderBo bankStageOrderBo = pendingRepaymentService.getStageOrderFromBankGateway(stageOrder.getBank(), stageOrder.getOrderNo());
            //计算还款金额
            Integer actualRepayAmount = 0;
            Integer earlySettleFee = 0;
            Boolean isAllClear = false;
            for (String planNo : stagePlanNoList) {
                StagePlanResp stagePlanResp = loanOrderFeignClient.getRepayInfoStagePlan(planNo);
                BankStagePlanBo stagePlan = pendingRepaymentService.getSamePlanByStageNo(stagePlanResp.getStageNo(), bankStageOrderBo.getStagePlans());
                if (stagePlan != null) {
                    actualRepayAmount += stagePlan.getTotalAmount();
                    if (bankStageOrderBo.getTotalStage().equals(stagePlan.getStageNo())) {
                        isAllClear = true;
                        earlySettleFee = LPUtils.nvl(bankStageOrderBo.getEarlySettleFee(), 0);
                        actualRepayAmount = bankStageOrderBo.getAmount();
                        break;
                    }
                }
            }

            Integer repayAmount = actualRepayAmount - earlySettleFee;
            repaymentResult.setRepayAmount(repayAmount);
            repaymentResult.setRepayAmountStr(MoneyUtil.decimalFormatWithYuan(MoneyUtil.fenInteger2YuanBigDecimal(repayAmount).doubleValue()));
            repaymentResult.setActualRepayAmountStr(MoneyUtil.decimalFormatWithYuan(MoneyUtil.fenInteger2YuanBigDecimal(actualRepayAmount).doubleValue()));
            repaymentResult.setActualRepayAmount(actualRepayAmount);

            if (isAllClear) {
                Map<String, List<OrderInfoResp>> earlyRepayOrderMap = Maps.newHashMap();
                List<OrderInfoResp> orderInfoRespList = Lists.newArrayList();
                OrderInfoResp orderInfoResp = new OrderInfoResp();
                orderInfoResp.setPrincipal(bankStageOrderBo.getPrincipal());
                orderInfoResp.setLendTime(bankStageOrderBo.getCreatedAt());
                orderInfoRespList.add(orderInfoResp);
                earlyRepayOrderMap.put(SEAMLESS_ORDER_KEY, orderInfoRespList);
                String prepayTipMessage = loandealRepayService.packagePrepayTipMessage(earlyRepayOrderMap);
                PoundageInfo poundageInfo = PoundageInfo.builder().prepayTipMessage(prepayTipMessage).build();
                if (earlySettleFee > 0) {
                    poundageInfo.setDiscountAmount(earlySettleFee);
                    poundageInfo.setDiscountAmountStr(MoneyUtil.decimalFormatWithYuan(MoneyUtil.fenInteger2YuanBigDecimal(earlySettleFee).doubleValue()));
                }
                repaymentResult.setPoundageInfo(poundageInfo);
            }
        } else {
            repaymentResult.setActualRepayAmount(totalRepayAmount);
            repaymentResult.setActualRepayAmountStr(MoneyUtil.decimalFormatWithYuan(MoneyUtil.fenInteger2YuanBigDecimal(totalRepayAmount).doubleValue()));
            repaymentResult.setRepayAmount(totalRepayAmount);
            repaymentResult.setRepayAmountStr(MoneyUtil.decimalFormatWithYuan(MoneyUtil.fenInteger2YuanBigDecimal(totalRepayAmount).doubleValue()));
        }
    }

    private void setRepayAnyAmount(RepayCheckResp repaymentResult, List<String> stagePlanNoList, String uid) {
        RepayAnyAmountDetailBo repayAnyAmountDetailBo = repayAnyService.getSingleOrderRepayAnyAmountDetail(stagePlanNoList, uid);
        if (repayAnyAmountDetailBo != null && repayAnyAmountDetailBo.getAmount() > 0) {
            repaymentResult.setRepayAmountComponent(loandealRepayService.getRepayAmountComponent(repayAnyAmountDetailBo));
            repaymentResult.setRepayAmount(repayAnyAmountDetailBo.getAmount());
            repaymentResult.setRepayAmountStr(TradeUtils.decimalFormatFromFen(repayAnyAmountDetailBo.getAmount()));
            repaymentResult.setActualRepayAmount(repayAnyAmountDetailBo.getAmount());
            repaymentResult.setActualRepayAmountStr(TradeUtils.decimalFormatFromFen(repayAnyAmountDetailBo.getAmount()));
        }
    }

    private void setPopInfo(RepayCheckResp repaymentResult, String bank) {
        if (repayCheckService.isOut(bank)) {
            repaymentResult.setNeedPop(true);
            repaymentResult.setPopMsg(LoanProductConstants.POP_MSG);
            repaymentResult.setSwitchMsg(LoanProductConstants.SWITCH_MSG);
        }
    }

    private void checkReq(RepayCheckReq repayCheckReq) {
        if (CollectionUtils.isEmpty(repayCheckReq.getStagePlanNoList())) {
            throw new cn.caijiajia.mvc.exceptions.CjjClientException(STAGE_PLAN_NOT_CHECK_CODE,
                    repayDictService.getRepayCheckDictItem(STAGE_PLAN_NOT_CHECK_CODE));
        }
    }

    /**
     * 组装返参
     *
     * @param repayCheckResp
     * @param uid
     * @param repaymentList
     * @param orderNo
     */
    private void buildCheckResp(RepayCheckResp repayCheckResp, String uid, List<String> repaymentList, String orderNo) {
        //todo 获取订单资金方的接口
        List<StagePlanDom> stagePlanDoms = tradeOrderDelegator.queryStagePlan(StagePlanQueryReq.builder().fetchPendingPlan(true).orderNo(orderNo).uid(uid).build());
        RepayAmountDetailInfo repayAmountDetailInfo = repayAmountDetailService.buildRepayAmountDetailInfo(uid, repaymentList, null);
        Integer totalAmount = repayAmountDetailInfo.getTotalAmount();
        Integer amount = repayAmountDetailInfo.getAmount();
        repayCheckResp.setRepayAmount(totalAmount);
        repayCheckResp.setRepayAmountStr(TradeUtils.decimalFormatFromFen(totalAmount));
        repayCheckResp.setActualRepayAmount(amount);
        repayCheckResp.setActualRepayAmountStr(TradeUtils.decimalFormatFromFen(amount));
        repayCheckResp.setEarlySettle(repayAmountDetailInfo.isEarlySettle());
        if (repayAmountDetailInfo.isRepayAny()) {
            repayCheckResp.setRepayAmountComponent(repayAmountDetailService.getRepayAmountComponent(repayAmountDetailInfo));
        } else {
            if (repayAmountDetailInfo.isEarlySettle()) {
                if (!repayAmountDetailInfo.isSeamless()) {
                    repayCheckResp.setRepayAmountComponent(repayAmountDetailService.getRepayAmountComponent(repayAmountDetailInfo));
                }
                Map<String, EarlySettleTipBo> earlySettleTipConfig = configs.getEarlySettleTipConfig();
                EarlySettleTipBo lightEarlySettleTip = earlySettleTipConfig.get("LIGHT");
                EarlySettleTipBo heavyEarlySettleTip = earlySettleTipConfig.get("HEAVY");
                EarlySettleTipBo heavyActualEarlySettleTip = earlySettleTipConfig.get("HEAVY_ACTUAL");
                if (repayAmountDetailInfo.isSeamless() && !totalAmount.equals(amount) && lightEarlySettleTip != null) {
                    repayCheckResp.setEarlySettleTip(EarlySettleTip.builder()
                            .tipMarkDown(lightEarlySettleTip.getTipMarkDown())
                            .backgroundColor(lightEarlySettleTip.getBackgroundColor())
                            .trackName(lightEarlySettleTip.getTrackName())
                            .build());
                } else if (!repayAmountDetailInfo.isSeamless() && LPUtils.nvl(repayAmountDetailInfo.getCouponLoseAmount(), 0) > 0 && heavyEarlySettleTip != null) {
                    repayCheckResp.setEarlySettleTip(EarlySettleTip.builder()
                            .tipMarkDown(heavyEarlySettleTip.getTipMarkDown())
                            .backgroundColor(heavyEarlySettleTip.getBackgroundColor())
                            .trackName(heavyEarlySettleTip.getTrackName())
                            .build());
                } else if (!repayAmountDetailInfo.isSeamless() && !repayAmountDetailInfo.isRepayAny() && configs.getShowActualAmountSwitch() != null && configs.getShowActualAmountSwitch() == 1 && heavyActualEarlySettleTip != null && amount - totalAmount > 0) {
                    repayCheckResp.setActualRepayAmount(totalAmount);
                    repayCheckResp.setActualRepayAmountStr(TradeUtils.decimalFormatFromFen(totalAmount));
                    repayCheckResp.setEarlySettleTip(EarlySettleTip.builder()
                            .tipMarkDown(heavyActualEarlySettleTip.getTipMarkDown())
                            .backgroundColor(heavyActualEarlySettleTip.getBackgroundColor())
                            .trackName(heavyActualEarlySettleTip.getTrackName())
                            .build());
                }
            }
        }
        String assetBank = stagePlanDoms.get(0).getAssetBank();
        String assetId = stagePlanDoms.get(0).getAssetProductId();
        repayCheckResp.setAssetBank(assetBank);
        if (supportSetDefaultCardService.isOutDefaultCard(assetBank, assetId)) {
            repayCheckResp.setNeedPop(true);
            repayCheckResp.setPopMsg(LoanProductConstants.POP_MSG);
            repayCheckResp.setSwitchMsg(LoanProductConstants.SWITCH_MSG);
        }
    }
}
