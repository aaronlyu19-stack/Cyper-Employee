package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon;

import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.constant.recon.MarginReconConstant;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
/**
 * @author MJC
 * @create 2021/9/15 
 * @desc 还款对账代理适配器
 **/
@Slf4j
@Component
public class ClearingRepayReconAgentAdapter {

    @Autowired
    private ClearingRepayReconAgent clearingRepayReconAgent;


    public void handle(JSONObject content) {
        handle(content, ClearingRepayReconOperationContext.builder().ifAccum(false).build());
    }

    /**
     * 处理代偿、对账等固定格式的对账
     * @param data
     * @param repayLabelEnum
     */
    public void handleMargin(JSONObject data,ClearingRepayLabelEnum repayLabelEnum) {
        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                .transId(data.getString(MarginReconConstant.LOAN_NO))
                .transDate(data.getString(MarginReconConstant.MARGIN_DATE))
                .stage(data.getString(MarginReconConstant.STAGE_NO))
                .transStatus(TransResultStatus.SUCCESS)
                .actualRepaidPrincipal(data.getInteger(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL))
                .actualRepaidInterest(data.getInteger(ClearingReconConstant.ACTUAL_REPAID_INTEREST))
                .actualRepaidPenalty(data.getInteger(ClearingReconConstant.ACTUAL_REPAID_PENALTY))
                .actualRepaidFee(data.getInteger(ClearingReconConstant.ACTUAL_REPAID_FEE))
                .actualLabel(repayLabelEnum.getCode())
                .build();
        handle(JSONObject.parseObject(JSON.toJSONString(repayReconInfo)));
    }

    public void handle(JSONObject content, ClearingRepayReconOperationContext context) {
        try {
            if(!content.containsKey(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL)) {
                return;
            }
            if (content.get(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL) == null) {
                return;
            }
            clearingRepayReconAgent.handle(Arrays.asList(content), context);
        } catch (Exception e) {
            log.warn("二清还款对账代理类处理异常,",e);
        }

    }

}
