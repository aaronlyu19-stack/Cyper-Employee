package cn.caijiajia.fundcore.service.reconv2.repushrepaynotify;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RepayNotifyType;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common.BatchDeductNotifyHandler;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.RepayReconSettleStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.RepayNotifyConstant.REPAY_NOTIFY_TYPE;
import static cn.caijiajia.fundrecon.service.reconv2.IReconSupport.Level.BASIC_LEVEL;

@Slf4j
@Component
public class BaseRePushRepayNotifyHandler implements IRePushRepayNotifyHandler {


    @Autowired
    public BatchDeductNotifyHandler batchDeductNotifyHandler;

    @Override
    public int orderBy() {
        return BASIC_LEVEL.getLevel();
    }

    @Override
    public void hand(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        try {
            StageOrder stageOrder = context.getStageOrder();
            FundGwCallbackEvent event = new FundGwCallbackEvent();
            event.setBank(getBankEnum(reconBo.getBank()));

            Map<String, String> repayExtMap = new HashMap<>();
            repayExtMap.put(REPAY_NOTIFY_TYPE, RepayNotifyType.DUE_BATCH_DEDUCT.getCode());

            RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
            repayStagePlan.setStageNo(reconBo.getStageNo());
            repayStagePlan.setRepaidTime(reconBo.getTransDate());
            repayStagePlan.setStageRepayAmount(reconBo.getTransTotalAmount());
            repayStagePlan.setStageStatus(RepayReconSettleStatus.S.name().equals(reconBo.getSettleStatus()) ? StagePlanStatusEnum.PAY_OFF.name() : StagePlanStatusEnum.LENDING.name());
            repayStagePlan.setStageRepayPrinciple(reconBo.getActualRepaidPrincipal());
            repayStagePlan.setStageRepayInterest(reconBo.getActualRepaidInterest());
            repayStagePlan.setStageRepayPenalty(reconBo.getActualRepaidPenalty());
            repayStagePlan.setStageRepayFee(reconBo.getActualRepaidBreachEarlySettle());
            repayStagePlan.setStagePremium(reconBo.getActualRepaidCharge());
            repayStagePlan.setRepaidTotalAmt(new BigDecimal(reconBo.getTransTotalAmount()));

            RepayResult repayResult = RepayResult.builder()
                    .status(StatusEnum.SUCCESS)
                    .repayChannel(reconBo.getBank())
                    .bank(reconBo.getBank())
                    .orderNo(stageOrder.getStageOrderNo())
                    .repayNo(reconBo.getBankRepayNo())
                    .loanNo(reconBo.getBankTransNo())
                    .transSerial(reconBo.getBankTransNo())
                    .repayTime(reconBo.getTransDate())
                    .planNos(Arrays.asList(reconBo.getStageNo()))
                    .repayStagePlanList(Arrays.asList(repayStagePlan))
                    .repayAmount(reconBo.getTransTotalAmount().longValue())
                    .repayExts(repayExtMap)
                    .build();

            batchDeductNotifyHandler.handNotify(event, repayResult);
        } catch (Exception e) {
            log.warn("标准还款对账,Verify2RePush模拟还款通知异常,{}", JSONObject.toJSONString(reconBo),e);
        }
    }


    public BankEnum getBankEnum(String bank) {
        return Arrays.stream(BankEnum.values()).filter(v -> v.name().equals(bank)).findFirst().orElseThrow(() -> new RuntimeException("获取不到对应资方枚举"));
    }


    @Override
    public boolean support(FundCoreRepayReconContext context) {
        return false;
    }
}
