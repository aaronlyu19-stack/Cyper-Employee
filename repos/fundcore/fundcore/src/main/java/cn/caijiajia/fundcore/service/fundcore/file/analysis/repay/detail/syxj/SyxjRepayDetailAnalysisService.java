package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.syxj;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 盛银还款流水文件
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SYXJ)
public class SyxjRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {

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
        // 入账流水号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);

        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        // 订单信息
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (order == null) {
            throw new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, ErrorResponse.NOT_FOUND_STAGE_ORDER_MSG);
        }

        StringBuilder builder = new StringBuilder();
        // 借据号
        builder.append(order.getLoanReceiptNo()).append("|");
        // 期数
        builder.append(stageNo).append("|");
        // 应还日期
        builder.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append("|");
        // 应还金额
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getTotalAmount())).append("|");
        // 实还日期
        builder.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append("|");
        // 实还金额
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getActualAmount()));
        return builder.toString();
    }
}