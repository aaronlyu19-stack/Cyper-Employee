package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.ygxjcfc;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.AbstractMarginFileAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * Created by huangshimin on 2021-04-22.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.YGXJCFC)
public class YgxjcfcMarginFileAnalysisService extends AbstractMarginFileAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;

    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String orderNo, Map<String, Object> ext) {
        String[] orderAndStage = orderNo.split("#");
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

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        StringBuilder builder = new StringBuilder();

        Date fileDate = (Date) ext.get("fileDate");

        String fileDateStr = DateUtils.dateToString(fileDate, DateStyle.YYYY_MM_DD);

        // 客户来源（合作方）
        builder.append("SHH001").append("|+|");
        // 用信审批申请编号
        builder.append(order.getTransSerial()).append("|+|");
        // 交易流水号
        builder.append(stagePlan.getStagePlanNo()).append("|+|");
        // 结算日期
        builder.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append("|+|");
        // 期序
        builder.append(stageNo).append("|+|");
        // 应还日期
        builder.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append("|+|");
        // 实际还款日期
        builder.append(DateUtils.dateToString(fileDate, DateStyle.YYYYMMDD)).append("|+|");
        // 实际还款时间
        builder.append("000000|+|");
        // 还款类型
        builder.append("4").append("|+|");
        // 还款方式
        builder.append("1").append("|+|");
        // 还款后本期状态
        builder.append("3").append("|+|");
        // 抵扣劵抵扣扣金额
        builder.append("0|+|");
        // 折扣利息金额
        builder.append("0|+|");
        // 折扣罚息金额
        builder.append("0|+|");
        // 折扣费用金额
        builder.append("0|+|");
        // 实际还款金额
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getTotalAmount())).append("|+|");
        // 本金发生额
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal())).append("|+|");
        // 利息发生额
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getInterest())).append("|+|");
        // 罚息发生额
        builder.append("0|+|");
        // 复利发生额
        builder.append("0|+|");
        // 费用发生额
        builder.append("0|+|");
        // 文件日期
        builder.append(fileDateStr);



        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", MoneyUtil.fen2Yuan(stagePlan.getTotalAmount()));
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }
}
























