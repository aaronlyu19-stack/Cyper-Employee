package cn.caijiajia.fundcore.job.buyback.msfund;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.job.buyback.AbstractBuyBackFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_3;
import static java.util.stream.Collectors.toList;

/**
 * 回购 还款文件 通知
 *
 * @Author wuhw
 * @Date 2022-05-04 16:38
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.MSFUND)
public class MsFundBuyBackGenerateService extends AbstractBuyBackFileAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private CreditInfoService creditInfoService;


    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<StagePlan> buyBackPlans = getBuyBackPlans(bank, executeDate);
        return buyBackPlans.stream().map(stagePlan ->
                        stagePlan.getStageOrderNo() + SPLIT_SYMBOL + stagePlan.getStageNo()+ SPLIT_SYMBOL + DateUtils.dateToString(executeDate,DateStyle.YYYY_MM_DD))
                .collect(toList());
    }

    /**
     * 获取回购信息
     *
     * @param bank
     * @param execDt
     * @return
     */
    public List<StagePlan> getBuyBackPlans(String bank, Date execDt) {
        DateTime compensateEndDate = new DateTime(execDt).withTimeAtStartOfDay();
        List<StagePlan> buyBackPlanList = new ArrayList<>();
        StagePlanCondition condition = StagePlanCondition.builder()
                .hbStatus(StagePlanStatusEnum.PAY_OFF.name())
                .fundStatus(StagePlanStatusEnum.PAY_OFF.name())
                .hbRepaidTimeGreaterOrEqual(compensateEndDate.toDate())
                .hbRepaidTimeLessThan(compensateEndDate.plusDays(1).toDate())
                .fundPreStatus(ClearingRepayLabelEnum.BUYBACK.name())
                .build();

        buyBackPlanList.addAll(stagePlanService.listByCondition(condition));
        log.info("资方{}--DefaultBuyBackFileResolveService回购文件明细:{}", bank, JSON.toJSONString(buyBackPlanList));
        return buyBackPlanList;
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 3) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 分期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款日期
        String  execDate = orderAndStage[2];
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (stageOrder == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + stageOrderNo);
        }
        String incomeSerial = execDate.replaceAll("-", "") + stagePlan.getStagePlanNo();
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(stageOrderNo,stageNo);
        if(CollectionUtils.isNotEmpty(repayDetailLogs)){
            RepayDetailLog repayDetailLog = repayDetailLogs.stream().sorted(Comparator.comparing(RepayDetailLog::getId).reversed()).findFirst().get();
            incomeSerial = repayDetailLog.getIncomeSerial();
        }
        //授信信息
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        List<String> resultList = new ArrayList<>();
        resultList.add(new StringBuilder()
                .append(new StringBuffer(stagePlan.getStagePlanNo()).append("1"))
                .append(SPLIT_SYMBOL_3)
                .append(creditInfo.getCertNo())
                .append(SPLIT_SYMBOL_3)
                .append(incomeSerial)
                .append(SPLIT_SYMBOL_3)
                .append(stageOrder.getLoanReceiptNo())
                .append(SPLIT_SYMBOL_3)
                .append("1")
                .append(SPLIT_SYMBOL_3)
                .append(stagePlan.getStageNo())
                .append(SPLIT_SYMBOL_3)
                .append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal()))
                .append(SPLIT_SYMBOL_3)
                .append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD))
                .append(SPLIT_SYMBOL_3)
                .append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.HH_MM_SS))
                .append(SPLIT_SYMBOL_3)
                .append("0101030036")
                .append(SPLIT_SYMBOL_3)
                .append(execDate).toString());

        resultList.add(new StringBuilder()
                .append(new StringBuffer(stagePlan.getStagePlanNo()).append("2"))
                .append(SPLIT_SYMBOL_3)
                .append(creditInfo.getCertNo())
                .append(SPLIT_SYMBOL_3)
                .append(incomeSerial)
                .append(SPLIT_SYMBOL_3)
                .append(stageOrder.getLoanReceiptNo())
                .append(SPLIT_SYMBOL_3)
                .append("2")
                .append(SPLIT_SYMBOL_3)
                .append(stagePlan.getStageNo())
                .append(SPLIT_SYMBOL_3)
                .append(MoneyUtil.fen2Yuan(stagePlan.getInterest()))
                .append(SPLIT_SYMBOL_3)
                .append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD))
                .append(SPLIT_SYMBOL_3)
                .append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.HH_MM_SS))
                .append(SPLIT_SYMBOL_3)
                .append("0101030036")
                .append(SPLIT_SYMBOL_3)
                .append(execDate).toString());
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(resultList).build();
        return JSONObject.toJSONString(singleAssembleResult);
    }

}
