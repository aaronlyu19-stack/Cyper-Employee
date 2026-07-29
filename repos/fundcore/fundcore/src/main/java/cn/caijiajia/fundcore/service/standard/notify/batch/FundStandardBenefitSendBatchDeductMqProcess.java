package cn.caijiajia.fundcore.service.standard.notify.batch;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.BatchDeductProcessControlService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.service.standard.notify.batch.service.BuildRepayInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author yuboyang
 * @date 2023/3/7
 */
@Service
@Slf4j
public class FundStandardBenefitSendBatchDeductMqProcess extends AbstractStandardBizFlowProcess<NotifyResultBo> {
    @Autowired
    private BankDockingProducer bankDockingProducer;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private BatchDeductProcessControlService processControlService;

    @Autowired
    private BuildRepayInfoService buildRepayInfoService;


    public static final String SPLIT_SYMBOL = "-";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<NotifyResultBo> processContext, NotifyResultBo notifyResult) {
        StatusEnum statusResult = processControlService.checkProcessResult(notifyResult);
        if (Objects.equals(statusResult, StatusEnum.UNKNOWN)) {
            return createPausedProcessResult("批扣通知消息发送后，等待核心入账通知");
        }
        if (Objects.equals(statusResult, StatusEnum.SUCCESS)
                || Objects.equals(statusResult, StatusEnum.FAILED)) {
            return createSuccessProcessResult();
        }
        //bizSerial
        String bizSerial = UUID.randomUUID().toString();
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(notifyResult.getLoanNo());
        RepayApplySubmitReq buildSubmitReq = buildSubmitReq(bizSerial, stageOrder, notifyResult);
        bankDockingProducer.sendBatchDeductNotify(buildSubmitReq);

        processControlService.updateInitToUnknown(notifyResult);
        processControlService.setWaitTime(notifyResult);

        return createPausedProcessResult("消息发送后，等待核心入账通知");
    }


    private RepayApplySubmitReq buildSubmitReq(String bizSerial, StageOrder stageOrder, NotifyResultBo result) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
        RepayApplySubmitReq req = RepayApplySubmitReq.builder()
                .uid(stageOrder.getUid())
                .bizSerial(bizSerial)
                .repayAmount(getRelRepayAmt(result))
                .repayType(RepayType.BY_STAGE_PLAN)
                .payItemList(buildPayItemList(result))
                .stagePlanItemList(buildRepayInfoService.buildStagePlanItemList(stageOrder, result, stagePlans))
                .repayWay(RepayWay.AUTO_DEDUCT)
                .extInfoMap(buildRepayInfoService.buildRepayInfoMap(stageOrder, result))
                .requestSource(stageOrder.getFund() + "CHANNEL")
                .build();
        log.info("批扣通知调用repayEngine.repayApply请求参数：{}", JSONObject.toJSONString(req));
        return req;
    }

    private Integer getRelRepayAmt(RepayResult result) {
        return result.getRepayStagePlanList().stream().filter(plan -> result.getPlanNos().contains(plan.getStageNo())).mapToInt(RepayResult.RepayStagePlan::getStageRepayAmount).sum();
    }

    private List<RepayApplySubmitReq.PayItem> buildPayItemList(NotifyResultBo result) {
        return Lists.newArrayList(RepayApplySubmitReq.PayItem.builder()
                .payInstrumentNo(result.getTransLogBizSerial())
                .payType(convertPayType(result.getBank()))
                .payAmount(result.getRepayAmount().intValue())
                .build());
    }


    private PayType convertPayType(String bank) {
        switch (BankEnum.valueOf(bank)) {
            case ZYXFBANK:
            case ZYXJBANK:
                return PayType.ZHONGYUAN_PAY;
            case XYXJ:
                return PayType.XYXJ_PAY;
            case XWBANK:
                return PayType.XWBANK_PAY;
            default:
                return convertCommPayType(bank);
        }

    }

    private PayType convertCommPayType(String bank) {
        if (!repayConfigs.getStandardBatchDeductNotifyBanks().contains(bank)) {
            return null;
        }
        String commPayType = "%s_PAY";
        PayType[] values = PayType.values();
        for (PayType payType : values) {
            if (payType.name().equals(String.format(commPayType, bank))) {
                return payType;
            }
        }
        return null;
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
