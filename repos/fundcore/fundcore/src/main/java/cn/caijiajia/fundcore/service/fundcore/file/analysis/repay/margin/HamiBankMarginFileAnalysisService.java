package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;

/**
 * Created by huangshimin on 2020-02-17.
 */
@Slf4j
@Service
@SupportBank(BankEnum.HAMIBANK)
public class HamiBankMarginFileAnalysisService extends AbstractMarginFileAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Autowired
    private CreditLimitService creditLimitService;
    @Autowired
    private ClearingRepayService clearingRepayService;

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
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

        //防止分润文件和代偿文件查到同一笔订单，用户还款时间在最后还款日之前还款，就不是代偿，走分润文件
        Integer marginDay = configs.getFundcoreRepayGracePeriod().get(bank);
        DateTime lastRepayDay = new DateTime(stagePlan.getRepayDate()).plusDays(marginDay);
        if (stagePlan.getFundRepaidTime() != null || stagePlan.getActualAmount() != null || DateUtils.compareDate(stagePlan.getHbRepaidTime(), lastRepayDay.toDate()) <= 0) {
            return "";
        }

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("loanNo",order.getLoanReceiptNo());
        jsonObject.put("repayStage",stageNo);
        jsonObject.put("repayDate", DateUtils.dateToString(stagePlan.getRepayDate(),"yyyy-MM-dd"));
        jsonObject.put("marginAmout", MoneyUtil.fen2Yuan(stagePlan.getTotalAmount()));
        jsonObject.put("marginPrincipal", MoneyUtil.fen2Yuan(stagePlan.getPrincipal()));
        jsonObject.put("marginInterest", MoneyUtil.fen2Yuan(stagePlan.getInterest()));

        updateStagePlan(stagePlan);
        // 哈密代偿成功后，刷新可用额度
        creditLimitService.updateCreditLimitByEventListener(order.getFund(),order.getUid(),"HamiBankMarginFileAnalysisService",order.getAssetId());
        return jsonObject.toJSONString();
    }

    private void updateStagePlan(StagePlan stagePlan) {
        StagePlan newPlan = new StagePlan();
        newPlan.setId(stagePlan.getId());
        newPlan.setFundRepaidTime(new Date());
        newPlan.setIsMargin(true);
        stagePlanService.updateStagePlanSelective(newPlan);

        // 二清代偿更新
        updateClearingRepay(stagePlan);
    }

    private void updateClearingRepay(StagePlan stagePlan) {
        clearingRepayService.markPreActualLabel(stagePlan.getFund(), stagePlan.getStageOrderNo(), Arrays.asList(stagePlan.getStageNo()), ClearingRepayLabelEnum.COMPENSATORY);

    }
}
