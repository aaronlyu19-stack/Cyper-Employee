package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.xztrust;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.AbstractRepayPlanAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2020-12-23.
 */
@Slf4j
@Service
@SupportBank(BankEnum.XZTRUSTV2)
public class XztrustRepayPlanAnalysisService extends AbstractRepayPlanAnalysisService {

    @Resource
    private Configs configs;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String orderNo, Map<String, Object> ext) {
        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        // 根据assetId统计
        if (!order.getAssetId().equals(ext.get("assetId"))) {
            return null;
        }
        List<StagePlan> planList = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        if (CollectionUtils.isEmpty(planList)) {
            throw new CjjClientException(ErrorResponse.REPAY_PLAN_NOT_FOUND_CODE, ErrorResponse.REPAY_PLAN_NOT_FOUND_MSG);
        }

        String collect = planList.stream().map(plan -> {
            if (Objects.equals(bank, BankEnum.XZTRUSTV2.name())) {
                return buildV2RepayPlan(order, plan);
            } else {
                return buildRepayPlan(order, plan);
            }

        }).collect(Collectors.joining(CommonConstant.LINE_SEPERATOR));

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", order.getAmount());
        jsonObject.put("analysis", collect);
        return jsonObject.toJSONString();
    }

    private String buildV2RepayPlan(StageOrder order, StagePlan plan) {
        JSONObject respInfo = JSONObject.parseObject(order.getRespInfo());
        StringBuilder builder = new StringBuilder();
        // loanReqNo 预审申请编号
        builder.append(respInfo.getString("creditApplyNo")).append("|");
        // loanPactNo 贷款合同编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // projNo信托项目号
        builder.append(configs.getFundAssetId().get(order.getAssetId())).append("|");
        // rpyTerm 还款期数
        builder.append(plan.getStageNo()).append("|");
        // shouldDate 应还日期
        builder.append(DateUtils.dateToString(plan.getRepayDate(), DateStyle.YYYY_MM_DD)).append("|");
        // payTotalAmt 应还总金额
        builder.append(MoneyUtil.fen2Yuan(plan.getTotalAmount())).append("|");
        // payPrinAmt 应还本金
        builder.append(MoneyUtil.fen2Yuan(plan.getPrincipal())).append("|");
        // payIntAmt 应还利息
        builder.append(MoneyUtil.fen2Yuan(plan.getInterest())).append("|");
        // payOintAmt 应还罚息
        builder.append("0.00|");
        // overdueDays 逾期天数
        builder.append("0");
        return builder.toString();
    }

    private String buildRepayPlan(StageOrder order, StagePlan plan) {
        StringBuilder builder = new StringBuilder();
        // loanReqNo 预审申请编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // loanPactNo 贷款合同编号
        builder.append(order.getLoanReceiptNo()).append("|");
        // rpyTerm 还款期数
        builder.append(plan.getStageNo()).append("|");
        // rpyDate 实还日期
        builder.append("|");
        // rpyTotalAmt 实还总金额
        builder.append("|");
        // prinAmt 实还本金
        builder.append("|");
        // intAmt 实还利息
        builder.append("|");
        // ointAmt 实还罚息
        builder.append("|");
        // remitAmt 实还减免金额
        builder.append("|");
        // shouldDate 应还日期
        builder.append(DateUtils.dateToString(plan.getRepayDate(), DateStyle.YYYY_MM_DD)).append("|");
        // payTotalAmt 应还总金额
        builder.append(MoneyUtil.fen2Yuan(plan.getTotalAmount())).append("|");
        // payPrinAmt 应还本金
        builder.append(MoneyUtil.fen2Yuan(plan.getPrincipal())).append("|");
        // payIntAmt 应还利息
        builder.append(MoneyUtil.fen2Yuan(plan.getInterest())).append("|");
        // payOintAmt 应还罚息
        builder.append("0.00|");
        // payRemitAmt 应还减免金额
        builder.append("0.00|");
        // overdueDays 逾期天数
        builder.append("0|");
        // status 还款状态
        builder.append("00");
        return builder.toString();
    }
}
