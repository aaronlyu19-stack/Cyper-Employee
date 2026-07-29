package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@FileGenType(value = FileGenTypeEnum.WAITWITHHOLDFILE)
public class WaitWithholdAnalysisService extends FileAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 6) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款结果
        String repayStatus = orderAndStage[2];
        // 还款结果
        String custName = orderAndStage[3];
        // 还款结果
        String idNo = orderAndStage[4];
        // 还款日期
        String repayDate = orderAndStage[5];
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        // 订单
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        String paymMode = "1";
        if (stagePlan.getHbRepaidTime() != null) {
            if (StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getHbStatus())
                    && stageOrder.getSettleUpAt() != null
                    && stagePlan.getHbRepaidTime().compareTo(stageOrder.getSettleUpAt()) == 0
                    && stagePlan.getRepayDate().compareTo(stagePlan.getHbRepaidTime()) > 0) {
                paymMode = "3";
            } else if (DateUtils.stringToDate(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYY_MM_DD), DateStyle.YYYY_MM_DD).before(DateUtils.stringToDate(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD), DateStyle.YYYY_MM_DD))) {
                paymMode = "2";
            }
        }
        JSONObject repayInfoJson = new JSONObject();
        repayInfoJson.put("cust_name", custName);
        repayInfoJson.put("id_typ", "20");
        repayInfoJson.put("id_no", idNo);
        repayInfoJson.put("loan_no", stageOrder.getLoanReceiptNo());
        repayInfoJson.put("ps_perd_no", stagePlan.getStageNo());
        repayInfoJson.put("ps_due_dt", DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD));
        repayInfoJson.put("act_due_dt", stagePlan.getHbRepaidTime() == null ? repayDate : DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYY_MM_DD));
        repayInfoJson.put("lastest_repay_amt", new BigDecimal(stagePlan.getTotalAmount()).divide(new BigDecimal(100), 2, BigDecimal.ROUND_DOWN));
        repayInfoJson.put("ps_prcp_amt", new BigDecimal(stagePlan.getPrincipal()).divide(new BigDecimal(100), 2, BigDecimal.ROUND_DOWN));
        repayInfoJson.put("is_partial_repayment", "N");
        repayInfoJson.put("act_repay_amt", new BigDecimal(stagePlan.getTotalAmount()).divide(new BigDecimal(100), 2, BigDecimal.ROUND_DOWN));
        repayInfoJson.put("paym_mode", paymMode);//1、正常还款 2、提前部分按期还款 3、提前结清（正常）4、提前结清（退货）
        repayInfoJson.put("pay_sts", repayStatus);//1、已归还 2、状态未明 3、还款失败
        return repayInfoJson.toJSONString();
    }
}
