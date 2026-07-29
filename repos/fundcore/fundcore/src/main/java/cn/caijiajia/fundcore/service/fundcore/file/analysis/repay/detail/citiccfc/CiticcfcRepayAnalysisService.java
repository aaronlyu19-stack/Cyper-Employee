package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.citiccfc;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import static cn.caijiajia.fundcore.constant.AssetIdConstant.CITICCFC_APICHANNEL;

/**
 * 中信信托解析类
 *
 * @Author huangshimin
 * @Date 2019-08-28 19:50
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.CITICCFC)
public class CiticcfcRepayAnalysisService extends AbstractRepayDetailAnalysisService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public String analysis(String bank, String fileStr) {
        JSONObject fileBo = (JSONObject) JSONObject.parse(fileStr);
        StringBuilder sb = new StringBuilder();
        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(fileBo.getString("loanNo"));
        if (StringUtils.isNotBlank(order.getStageOrderNo())) {
            // 还款计划
            StagePlan stagePlan = stagePlanService.getStagePlan(order.getStageOrderNo(), fileBo.getInteger("stageNo"));
            if (stagePlan == null) {
                throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + order.getStageOrderNo());
            }
            TransLog transLog = transLogService.selectRepayTransLogByOrderNo(order.getStageOrderNo());
            Integer amount = 0;
            Integer principal = 0;
            Integer interest = 0;
            String repaySign = "";
            String repayDate = "";
            Integer stageNo;
            if (null != transLog && transLog.getBeginStage() <= stagePlan.getStageNo()
                    && transLog.getAmount() != null) {
                stageNo = transLog.getBeginStage();
                Integer endStage = transLog.getEndStage();
                List<StagePlan> stagePlans = stagePlanService.selectEarltSettlePlans(order.getStageOrderNo(), stageNo, endStage);
                for (StagePlan plan : stagePlans) {
                    principal += plan.getPrincipal();
                }
                amount = transLog.getAmount();
                repayDate = DateUtils.dateToString(transLog.getMerchDate(), "yyyyMMdd");
                repaySign = "9";
                interest = amount - principal;
            } else {
                stageNo = stagePlan.getStageNo();
                amount = fileBo.getInteger("repayAmt");
                principal = stagePlan.getPrincipal();
                repayDate = fileBo.getString("repayDate");
                repaySign = "6";
                interest = stagePlan.getInterest();
            }
            sb.append(order.getStageOrderNo()).append("_").append(stageNo).append("|");
            sb.append(stagePlan.getStagePlanNo()).append("|");
            sb.append(order.getLoanReceiptNo()).append("|");
            sb.append("").append("|");
            sb.append(stageNo).append("|");
            sb.append(repayDate).append("|");
            sb.append(MoneyUtil.fen2Yuan(amount)).append("|");
            sb.append(MoneyUtil.fen2Yuan(principal)).append("|");
            sb.append(MoneyUtil.fen2Yuan(interest)).append("|");
            sb.append(MoneyUtil.fen2Yuan(interest)).append("|");
            sb.append(BigDecimal.ZERO).append("|");
            sb.append(BigDecimal.ZERO).append("|");
            sb.append(repaySign).append("|");
            sb.append("00000").append("|");
            sb.append("30").append("|");
            sb.append("");
            // 新增贷款产品名称
            String productName = CITICCFC_APICHANNEL.equals(order.getAssetId()) ? "HBXA002" : "HBXA001";
            sb.append("|").append(productName);
        }

        return sb.toString();
    }
}
