package cn.caijiajia.fundcore.service.reconv2.repushrepaynotify;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RepayNotifyType;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xwbank.XwbankBatchDeductStageDetail;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.service.reconv2.service.FundRepayReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

import static cn.caijiajia.fundcore.constant.RepayNotifyConstant.REPAY_NOTIFY_TYPE;

@Slf4j
@Component
public class XwbankBenefitRePushRepayNotifyHandler extends BaseRePushRepayNotifyHandler {

    @Autowired
    private FundRepayReconService fundRepayReconService;

    @Override
    public void hand(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        try {

            String originData = reconBo.getOriginData();
            List<String> originDataList = Arrays.asList(originData.split(Pattern.quote("|")));
            if (originDataList.size() < 33) {
                return;
            }
            StageOrder stageOrder = context.getStageOrder();
            FundGwCallbackEvent event = new FundGwCallbackEvent();
            event.setBank(getBankEnum(reconBo.getBank()));

            Map<String, String> repayExtMap = new HashMap<>();
            repayExtMap.put(REPAY_NOTIFY_TYPE, RepayNotifyType.DUE_BATCH_DEDUCT.getCode());
            /** 还款类型 单期代偿 提前还当期 提前结清 到期还款 逾期还款 部分还款 回购 退款 自动扣款 提前还当期剩余利息还款
             **/
            String repayType = originDataList.get(33);
            if ("逾期还款".equals(repayType)) {
                repayExtMap.put("overRepay", "1");
            }
            if ("提前结清".equals(repayType)) {
                repayExtMap.put("settleAdvance", "1");
            }


            XwbankBatchDeductStageDetail deductStageDetail = new XwbankBatchDeductStageDetail();
            deductStageDetail.setTenorNo(reconBo.getStageNo().toString());
            deductStageDetail.setPrincipalAmount(reconBo.getActualRepaidPrincipal().toString());
            deductStageDetail.setInterestAmount(getOrDef(reconBo.getActualRepaidInterest()).toString());
            deductStageDetail.setPenaltyIntAmount(String.valueOf(getOrDef(originDataList.get(20))));
            deductStageDetail.setParnerOverPayFee(String.valueOf( getOrDef(originDataList.get(23))));
            deductStageDetail.setParterFee(getOrDef(reconBo.getActualRepaidCharge()).toString());
            deductStageDetail.setRepayEarlvclrFee(getOrDef(reconBo.getActualRepaidBreachEarlySettle()).toString());
            deductStageDetail.setTotalAmount(reconBo.getTransTotalAmount() + deductStageDetail.getParnerOverPayFee() );
            repayExtMap.put("details", JSONObject.toJSONString(deductStageDetail));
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
                    .repayAmount(reconBo.getTransTotalAmount().longValue())
                    .repayExts(repayExtMap)
                    .build();

            batchDeductNotifyHandler.handNotify(event, repayResult);
        } catch (Exception e) {
            log.warn("标准还款对账,Verify2RePush模拟还款通知异常,{}", JSONObject.toJSONString(reconBo), e);
        }
    }

    public Integer getOrDef(Integer amt) {
        return Optional.ofNullable(amt).orElse(0);
    }
    public Integer getOrDef(String amt) {
        return Integer.parseInt(Optional.ofNullable(amt).orElse("0"));
    }
    @Override
    public boolean support(FundCoreRepayReconContext context) {
        return Arrays.asList(BankEnum.XWBANK.name()).contains(context.getBank());
    }
}
