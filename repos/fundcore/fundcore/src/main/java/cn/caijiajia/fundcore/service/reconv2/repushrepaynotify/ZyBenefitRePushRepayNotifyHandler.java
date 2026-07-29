package cn.caijiajia.fundcore.service.reconv2.repushrepaynotify;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.constant.RepayNotifyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RepayNotifyType;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.ReconFlowStatus;
import cn.caijiajia.fundrecon.enums.RepayReconSettleStatus;
import cn.caijiajia.fundrecon.service.reconv2.service.FundRepayReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.RepayNotifyConstant.REPAY_NOTIFY_TYPE;

@Slf4j
@Component
public class ZyBenefitRePushRepayNotifyHandler extends BaseRePushRepayNotifyHandler {

    @Autowired
    private FundRepayReconService fundRepayReconService;

    @Override
    public void hand(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        try {
            List<RepayReconBo> reconBoByTransNos = context.getReconBoByTransNos();

            JSONObject originData = JSONObject.parseObject(reconBo.getOriginData());
            String psPerdNo = originData.getString("ps_perd_no");
            String[] split = psPerdNo.split(",");
            if (split.length > 1) {
                fundRepayReconService.updateByReconStatus(reconBo.getReconId(), ReconFlowStatus.S, ReconFlowStatus.E);
                return;
            }
            StageOrder stageOrder = context.getStageOrder();
            FundGwCallbackEvent event = new FundGwCallbackEvent();
            event.setBank(getBankEnum(reconBo.getBank()));

            Map<String, String> repayExtMap = new HashMap<>();
            repayExtMap.put(REPAY_NOTIFY_TYPE, RepayNotifyType.DUE_BATCH_DEDUCT.getCode());
            repayExtMap.put(RepayNotifyConstant.NOTIFY_ORDER_STATUS, originData.getString("loan_sts"));
            if (CollectionUtils.isNotEmpty(reconBoByTransNos)) {
                Integer maxStageNo = reconBoByTransNos.stream().map(RepayReconBo::getStageNo).reduce(Math::max).orElse(0);
                if (reconBo.getStageNo() != maxStageNo.intValue()) {
                    repayExtMap.remove(RepayNotifyConstant.NOTIFY_ORDER_STATUS);
                }
            }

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

    @Override
    public boolean support(FundCoreRepayReconContext context) {
        return Arrays.asList(BankEnum.ZYXFBANK.name(), BankEnum.ZYXJBANK.name(), BankEnum.ZYXFBANKV4.name()).contains(context.getBank());
    }
}
