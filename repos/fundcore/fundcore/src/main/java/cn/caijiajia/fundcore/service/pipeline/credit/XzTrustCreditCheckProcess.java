package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.NEED_CREDIT_APPLY;

@Slf4j
@Component
public class XzTrustCreditCheckProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private Configs configs;
    @Autowired
    private ObtainCardService obtainCardService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 支持的银行
        String bankSupport = lendForm.getBank();
        CardVo deditCardVo = obtainCardService.getCardInfo(lendForm.getDebitCardNo());
        JSONArray supportBankCard = configs.getCardSupportBanks().getJSONArray(bankSupport);
        if (deditCardVo == null || supportBankCard == null) {
            // 设置放款结果为失败
            QuotaHandleResult result = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .orderNo(lendForm.getStageOrderNo())
                    .retCode(Integer.toString(ErrorResponse.BANK_NOT_SUPPORTED_CODE))
                    .retMsg(ErrorResponse.BANK_NOT_SUPPORTED_MSG)
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);

            context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        }

        // 检查是否支持银行
        if (!supportBankCard.contains(deditCardVo.getBankName())) {
            // 设置放款结果为失败
            QuotaHandleResult result = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .orderNo(lendForm.getStageOrderNo())
                    .retCode(Integer.toString(ErrorResponse.BANK_NOT_SUPPORTED_CODE))
                    .retMsg(ErrorResponse.BANK_NOT_SUPPORTED_MSG)
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);

            context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        }
        //计算ARP月利率
        BigDecimal arpMonthRate = FunctionTools.calcMonthFeeRate(lendForm.getAnnualFeeRate().divide(BigDecimal.valueOf(100), 6, BigDecimal.ROUND_HALF_UP), lendForm.getTotalStage(), lendForm.getAmount());
        JSONObject dataJson = new JSONObject();
        dataJson.put("xzTrustArpMonthRate", arpMonthRate.multiply(BigDecimal.valueOf(100)).setScale(6, BigDecimal.ROUND_HALF_UP).toString());
        if (lendTransBo.getDataJson() != null) {
            lendTransBo.getDataJson().putAll(dataJson);
        } else {
            lendTransBo.setDataJson(dataJson);
        }
        context.addFact(NEED_CREDIT_APPLY, StatusEnum.SUCCESS);
        context.addFact("creditApply", YesNoEnum.YES);
        context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.SUCCESS);
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
