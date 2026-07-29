package cn.caijiajia.fundcore.job.file.jsbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.AbstractMarginFileAnalysisService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;


/**
 * 江苏银行追偿文件
 */
@Slf4j
@Service
@SupportBank(BankEnum.JSBANK)
public class JSBankMarginFileAnalysisService extends AbstractMarginFileAnalysisService {

    private static final String SPLIT_SYMBOL = "#";

    private static final String SYMBOL = "|+|";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;


    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<StagePlan> buyBackPlans = getMarginPlans(bank, executeDate);
        log.info("江苏银行追偿文件明细=>{}", buyBackPlans);
        return buyBackPlans.stream().map(stagePlan ->
                        stagePlan.getStageOrderNo() + SPLIT_SYMBOL + stagePlan.getStageNo())
                .collect(toList());
    }


    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 分期号
        int stageNo = Integer.parseInt(orderAndStage[1]);

        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (stageOrder == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + stageOrderNo);
        }
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(stageOrderNo, stageNo);
        if (CollectionUtils.isEmpty(repayDetailLogs)) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单还款流水不存在:" + stageOrderNo);
        }
        List<String> resultList = new ArrayList<>();
        resultList.add(new StringBuilder()
                .append(stagePlan.getStageOrderNo())
                .append(SYMBOL)
                .append(stagePlan.getLoanReceiptNo())
                .append(SYMBOL)
                .append(stagePlan.getStageNo())
                .append(SYMBOL)
                .append(DateUtils.dateToString(stagePlan.getRepayDate(), "yyyyMMdd"))
                .append(SYMBOL)
                .append(DateUtils.dateToString(stagePlan.getFundRepaidTime(), "yyyyMMdd"))
                .append(SYMBOL).toString());
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(resultList).build();
        return JSON.toJSONString(singleAssembleResult);
    }


    public List<StagePlan> getMarginPlans(String bank, Date executeDate) {
        DateTime compensateEndDate = new DateTime(executeDate).withTimeAtStartOfDay();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundEqualTo(bank)
                .andIsMarginEqualTo(true)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andHbRepaidTimeGreaterThanOrEqualTo(compensateEndDate.toDate())
                .andHbRepaidTimeLessThan(compensateEndDate.plusDays(1).toDate());
        return stagePlanService.selectByExample(stagePlanExample);
    }


}
