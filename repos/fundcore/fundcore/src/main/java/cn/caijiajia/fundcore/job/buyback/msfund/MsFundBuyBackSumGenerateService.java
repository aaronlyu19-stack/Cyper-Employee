package cn.caijiajia.fundcore.job.buyback.msfund;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.job.buyback.AbstractBuyBackSumFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_3;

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
public class MsFundBuyBackSumGenerateService extends AbstractBuyBackSumFileAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private CreditInfoService creditInfoService;


    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<StagePlan> buyBackPlans = getBuyBackPlans(bank, executeDate);
        return buyBackPlans.stream().map(stagePlan ->
                stagePlan.getStageOrderNo() + SPLIT_SYMBOL + DateUtils.dateToString(executeDate, DateStyle.YYYY_MM_DD)).distinct().collect(Collectors.toList());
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

    /**
     * PROD_NO	产品类别
     * ORDER_NO	分期订单号
     * NAME_PRODUCT	子产品类别
     * CUST_NO	客户号
     * INSTALL_TOTAL_AMT	分期总金额（本金，若有砍头部分应计入）
     * INSTALL_TOTAL_CNT	分期总期数
     * REPAY_PERIOD	已还款期数
     * REPAY_BASE_AMT	已还款本金
     * LATE_REPAY_DATE	最迟还款日
     * TRANS_DATE	交易日期
     * TRANS_TIME	交易时间
     * DAYS_OF_GRACE	宽限天数
     * CHANNEL_CODE	渠道码
     * SYN_DATE	同步日期
     * RECOURSE_FLAG	有追索权标识
     *
     * @param orderPlusStageNo
     * @param bank
     * @return
     */
    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        int length = 2;
        if (orderAndStage.length != length) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 执行日期
        Date execDt = DateUtils.stringToDate(orderAndStage[1], DateStyle.YYYY_MM_DD);

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        //还款计划
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        //授信信息
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        StringBuilder sb = new StringBuilder()
                .append("522001")
                .append(SPLIT_SYMBOL_3)
                .append(stageOrder.getLoanReceiptNo())
                .append(SPLIT_SYMBOL_3)
                .append(stageOrder.getFund())
                .append(SPLIT_SYMBOL_3)
                .append(creditInfo.getCertNo())
                .append(SPLIT_SYMBOL_3)
                .append(MoneyUtil.fen2Yuan(stageOrder.getAmount()))
                .append(SPLIT_SYMBOL_3)
                .append(stageOrder.getTotalStage())
                .append(SPLIT_SYMBOL_3)
                .append(stagePlanList.stream().filter(stagePlan -> stagePlan.getHbStatus().equals(StageOrderStatus.PAY_OFF.toString())).count())
                .append(SPLIT_SYMBOL_3)
                .append(MoneyUtil.fen2Yuan(stagePlanList.stream().filter(stagePlan -> stagePlan.getHbStatus().equals(StageOrderStatus.PAY_OFF.toString())).mapToInt(StagePlan::getPrincipal).sum()))
                .append(SPLIT_SYMBOL_3)
                .append(DateUtils.dateToString(stagePlanList.stream().max((s1, s2) -> s1.getStageNo() - s2.getStageNo()).get().getRepayDate(), DateStyle.YYYY_MM_DD))
                .append(SPLIT_SYMBOL_3)
                .append(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD))
                .append(SPLIT_SYMBOL_3)
                .append(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.HH_MM_SS))
                .append(SPLIT_SYMBOL_3)
                .append(0)
                .append(SPLIT_SYMBOL_3)
                .append("0101030036")
                .append(SPLIT_SYMBOL_3)
                .append(orderAndStage[1]);
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().totalAmount(MoneyUtil.fen2Yuan(stagePlanList.stream().filter(stagePlan -> stagePlan.getHbStatus().equals(StageOrderStatus.PAY_OFF.toString())).mapToInt(StagePlan::getPrincipal).sum())).contentList(Collections.singletonList(sb.toString())).build();
        return JSONObject.toJSONString(singleAssembleResult);
    }

}
