package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.util.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BaseBankGateWayRepayPerformer {
    @Autowired
    private LoanClient loanClient;
    @Autowired
    private IDeductBillService deductBillService;

    /**
     * 组装调用资方的请求参数
     *
     * @param baseDeductBill       扣款单信息
     * @param stageOrderNoList - 还款涉及的订单号列表
     * @param stagePlanNoList  - 还款涉及的分期号列表
     * @return RepayReq -资方请求对象
     */
    protected RepayReq buildRepayReqForBG(BaseDeductBill baseDeductBill, List<String> stageOrderNoList, List<String> stagePlanNoList) {
        BaseDeductBill deductBill = deductBillService.getDeductBillByDeductBillNo(baseDeductBill.getDeductBillNo());
        JSONObject ext = new JSONObject();
        RepayReq repayReq = RepayReq.builder()
                .bank(deductBill.getAssetBank().name())
                .bizSerial(deductBill.getIncomeSerialNo())
                .cardNo(deductBill.getPayToolItem().getPayInstrumentNo())
                .repayTotal(deductBill.getDeductAmount())
                .repayTypeEnum(RepayTypeEnum.ONLINE)
                .uid(deductBill.getUid())
                .waitResult(true)
                //提前结清利息
                .earlySettleInterest(ObjectUtils.allNotNull(deductBill.getDeductBillExtInfo()) ? ObjectUtils.defaultIfNull(deductBill.getDeductBillExtInfo().getFeeAmount(), null) : null)
                //提前结清违约金
                .earlySettleDamages(ObjectUtils.allNotNull(deductBill.getDeductBillExtInfo()) ? ObjectUtils.defaultIfNull(deductBill.getDeductBillExtInfo().getEarlySettleFee(), null) : null)
                .build();

        List<StageOrderWrapper> stageOrderWrapperList =
                loanClient.getOrderDetailByConditions(deductBill.getUid(), null, stageOrderNoList, Arrays.asList(StageOrderStatus.values()).stream().map(StageOrderStatus::name).collect(Collectors.toList()));

        List<StageOrderWrapper.StagePlan> stagePlanWrapperList = new ArrayList<>();

        stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList).collect(Collectors.toList())
                //此处类型：List<List<StageOrderWrapper.StagePlan>>
                .stream().forEach(stagePlansItemList -> stagePlanWrapperList.addAll(stagePlansItemList));

        //筛选出本次还款涉及的分期信息（重要，并不是所有的资方都需要给到对方）
        List<StageOrderWrapper.StagePlan> stagePlanDtoList =
                stagePlanWrapperList.stream()
                        .filter(stagePlan -> stagePlanNoList.contains(stagePlan.getStagePlanNo()))
                        .distinct().collect(Collectors.toList());

        Integer beginStage = 0;
        List<RepayReq.StagePlanBo> planBoList = new ArrayList<>();
        for (StageOrderWrapper.StagePlan stagePlan : stagePlanDtoList) {
            if (beginStage == 0 || beginStage > stagePlan.getStageNo()) {
                beginStage = stagePlan.getStageNo();
            }
            planBoList.add(RepayReq.StagePlanBo.builder()
                    .stageOrderNo(stagePlan.getStageOrderNo())
                    .fee(stagePlan.getLeftFee())
                    .interest(stagePlan.getLeftInterest())
                    .lateFee(stagePlan.getLeftLateFee())
                    .principal(stagePlan.getLeftPrincipal())
                    .stage(stagePlan.getStageNo())
                    .totalStage(stagePlan.getTotalNo())
                    .totalAmount(stagePlan.getLeftAmount())
                    //利息减免
                    .interestFree(stagePlan.getFeeFree())
                    //罚息减免
                    .defaultInterestFree(stagePlan.getInterestFree())
                    //违约金减免
                    .penaltyFree(stagePlan.getLateFeeFree())
                    //服务费减免
                    .serviceChargeFree(stagePlan.getWarrantyFeeFree())
                    .build());
            repayReq.setAccountNo(stagePlan.getAccountNo());
        }
        ext.put("repayApplyDate", DateUtil.toDate(deductBill.fetchExtInfo().getRepayApplyDate()));
        ext.put("beginStage", beginStage);
        ext.put("channel", deductBill.getDeductBillExtInfo().getRepayChannel());
        ext.put("merchSerial", deductBill.getDeductBillExtInfo().getMerchSerial());
        ext.put("settle", deductBill.getDeductBillExtInfo().getEarlySettle());
        ext.put("repayWay", deductBill.fetchExtInfo().getRepayWay() == null ? null : deductBill.fetchExtInfo().getRepayWay().name());
        repayReq.setStagePlans(planBoList);
        repayReq.setExt(ext);
        return repayReq;
    }
}
