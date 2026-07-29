package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.ajtrust;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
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
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * 爱建信托代偿清单
 **/
@Slf4j
@Service
@SupportBank(BankEnum.AJTRUST)
public class AjtrustMarginGenerateService extends AbstractMarginFileAnalysisService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo ,Map<String, Object> ext) {
        String[] orderAndStage = orderPlusStageNo.split("#");
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        StringBuilder builder = new StringBuilder();
        // loanOrderId 还款请求订单号
        builder.append(order.getStageOrderNo()).append(",");
        // reapyAmt 还款金额
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal()+stagePlan.getInterest())).append(",");
        // repayPrincipal 还款本金
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal())).append(",");
        // repayinterest 还款利息
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getInterest())).append(",");
        // repayoverdueInterest 逾期利息
        builder.append(0).append(",");
        // repayDate 还款日期
        builder.append(DateUtils.dateToString((Date)ext.get("fileDate"), DateStyle.YYYY_MM_DD)).append(",");
        // repayTerm 还款期次
        builder.append(stageNo).append(",");
        // repayModeCode 还款模式
        builder.append("OO").append(",");
        // originalPrincipal 应还本金
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal())).append(",");
        // interest 应还利息
        builder.append(MoneyUtil.fen2Yuan(stagePlan.getInterest())).append(",");
        // overdueInterest 应还逾期利息
        builder.append(0);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", stagePlan.getInterest()+stagePlan.getPrincipal());
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }


}
