package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.msg.PayResultItem;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.impl.repay.RepayApplySubmitServiceImpl;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyStagePlanItem;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
@Deprecated //轻资产301灰度结束后删除
public class RepayApplyBizFlowP070080ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private CouponClient couponClient;
    @Autowired
    private DeductService deductService;
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private RepayEngineProducer repayEngineProducer;
    @Autowired
    private RepayApplySubmitServiceImpl repayApplySubmitService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070080;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo(), true);
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApply.getRepayApplyNo());
        List<PayResultItem> payResultItemList = getPayResultItemList(deductBillList);
        String message = "";
        String repayChannel = "";
        List<PayResultItem> items = payResultItemList.stream().filter(item -> StringUtils.isNotBlank(item.getMessage())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(items) && items.get(0) != null) {
            message = items.get(0).getMessage();
            repayChannel = items.get(0).getRepayChannel();
        }

        AtomicInteger deductBillCounter = new AtomicInteger(0);
        repayContext.getBo().getRepaymentBillList().stream().filter(item -> CollectionUtils.isNotEmpty(item.getDeductBillList())).forEach(repaymentBill -> {
            deductBillCounter.addAndGet(repaymentBill.getDeductBillList().size());
        });
        RepayApplyResultMsg repayApplyResultMsg = RepayApplyResultMsg.builder()
                .status(repayApply.getRepayStatus())
                .successAmount(repayApply.getRepaySuccessAmount())
                .failureAmount(repayApply.getRepayAmount() - repayApply.getRepaySuccessAmount())
                .lockSerial(repayApply.getRepayLockSerial())
                .finishedTime(DateUtil.toDate(LocalDateTime.now()))
                .repayApplySplit(deductBillCounter.get() > 1)
                .payResultItemList(payResultItemList)
                .uid(repayApply.getUid())
                .bizSerial(repayApply.getBizSerial())
                .repayApplyNo(repayApply.getRepayApplyNo())
                .requestSource(repayApply.getRequestSource())
                .repayTag(repayApply.getRepayTag())
                .repayType(repayApply.getRepayType())
                .repayWay(repayApply.getRepayWay())
                .repayChannel(repayChannel)
                .message(message)
                .extInfoMap(ConvertUtils.convertExtInfo(repayApply.getExtField()))
                .stageOrderNoList(repayApply.getStagePlanItemList().stream().map(RepayApplyStagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList()))
                .stagePlanNoList(repayApply.getStagePlanItemList().stream().map(RepayApplyStagePlanItem::getStagePlanNo).distinct().collect(Collectors.toList()))
                .build();
        //扣款明细信息
        List<DeductBill> deductBills = deductBillService.getByRepayApplyNo(repayApply.getRepayApplyNo());
        List<PlanRepayDetail> planRepayDetails = repayApplySubmitService.refreshRepayDetailFromDeductBill(deductBills);
        repayApplyResultMsg.setRepayDetailList(planRepayDetails);
        repayEngineProducer.sendRepayResultMsg(repayApplyResultMsg);
        return createSuccessProcessResult();
    }


    private List<PayResultItem> getPayResultItemList(List<DeductBill> deductBillList) {
        Map<PayType, List<DeductBill>> payTypeListMap = deductBillList
                .stream()
                .filter(item -> item.getDeductStatus() != DeductStatus.ABORTED)
                .collect(Collectors.groupingBy(DeductBill::getPayType));
        List<PayResultItem> payResultItemList = Lists.newArrayList();
        payTypeListMap.forEach((payType, deductBillListByPayType) -> {
            PayResultItem payResultItem = new PayResultItem();
            int successAmount = 0;
            int failureAmount = 0;
            String message = "";
            String repayChannel = "";
            String payInstrumentNo = "";
            for (DeductBill deductBill : deductBillListByPayType) {
                if (deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS) {
                    successAmount += deductBill.getRealDeductAmount();
                }
                if (deductBill.getDeductStatus() == DeductStatus.RECORD_FAILED) {
                    failureAmount += (deductBill.getDeductAmount() - deductBill.getRealDeductAmount());
                    if (deductBill.getExtInfo().getMessage() != null) {
                        message = deductBill.getExtInfo().getMessage();
                    }
                    repayChannel = deductBill.getExtInfo().getRepayChannel();
                }
                if(deductBill.getPayToolItem() != null && StringUtils.isNotBlank(deductBill.getPayToolItem().getPayInstrumentNo())){
                    payInstrumentNo =  deductBill.getPayToolItem().getPayInstrumentNo();
                }
            }
            payResultItem.setPayType(payType);
            payResultItem.setSuccessAmount(successAmount);
            payResultItem.setFailureAmount(failureAmount);
            payResultItem.setMessage(message);
            payResultItem.setRepayChannel(repayChannel);
            payResultItem.setPayInstrumentNo(payInstrumentNo);
            payResultItemList.add(payResultItem);
        });
        return payResultItemList;
    }
}
