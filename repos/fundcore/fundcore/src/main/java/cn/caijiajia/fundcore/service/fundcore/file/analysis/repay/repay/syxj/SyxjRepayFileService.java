package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.syxj;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 盛银还款文件
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SYXJ)
public class SyxjRepayFileService extends AbstractRepayAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public String analysis(String bank, String evidence) {
        String[] orderAndStage = evidence.split("#");
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }

        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
        if (order == null) {
            throw new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, ErrorResponse.NOT_FOUND_STAGE_ORDER_MSG);
        }
        LendProcessParam lendProcessParam = JSONObject.parseObject(order.getRespInfo(), LendProcessParam.class);
        log.info("SyxjRepayFileService ,respInfo:{}", JSONObject.toJSONString(order.getRespInfo()));
        String applyNo = "";
        if (lendProcessParam != null) {
            applyNo = lendProcessParam.getCreditResult().getCreditNo();
        }

        StringBuilder builder = new StringBuilder();
        // 盛银申请编号
        builder.append(applyNo).append("|");
        // 盛银借据号
        builder.append(order.getLoanReceiptNo()).append("|");
        // 订单编号
        builder.append(stageOrderNo).append("|");
        // 订单建立时间
        builder.append(DateUtils.dateToString(order.getCreatedAt(), DateStyle.YYYY_MM_DD)).append("|");
        // 还款总期数
        builder.append(order.getTotalStage()).append("|");
        // 当前还款期数
        builder.append(stageNo).append("|");
        // 当期应还时间
        builder.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD)).append("|");
        // 当期实还时间
        if (stagePlan.getHbRepaidTime() == null) {
            builder.append("").append("|");
        } else {
            builder.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYY_MM_DD)).append("|");
        }
        // 当期应还本金
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal())).append("|");
        // 当期应还利息
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getInterest())).append("|");
        // 借款总额
        builder.append(MoneyUtil.fen2Yuan(order.getAmount())).append("||||");
        return builder.toString();
    }
}