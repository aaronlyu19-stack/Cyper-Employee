package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.ajtrust;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 爱建信托还款清单文件
 * 2022-08-15
 */
@Service
@SupportBank(value = BankEnum.AJTRUST)
public class AjTrustRepayFileService extends AbstractRepayAnalysisService {

    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String evidence, Map<String, Object> ext) {
        Date fileDate = (Date) ext.get("fileDate");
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

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(order.getStageOrderNo(), stagePlan.getStageNo());

        // 实还本金
        Integer principle = repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum();
        // 实还利息
        Integer interest = repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum();


        StringBuilder builder = new StringBuilder();
        builder.append(order.getStageOrderNo()).append(",");
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal())).append(",");
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getInterest())).append(",");
        builder.append(MoneyUtil.fen2Yuan(principle)).append(",");
        builder.append(MoneyUtil.fen2Yuan(interest)).append(",");
        builder.append("0").append(",");
        builder.append("0").append(",");
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getInterest() - interest)).append(",0,");
        builder.append(DateUtils.dateToString(fileDate, DateStyle.YYYYMMDD)).append(",,");
        builder.append(stageNo).append(",11");


        JSONObject jsonObject = new JSONObject();
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }
}