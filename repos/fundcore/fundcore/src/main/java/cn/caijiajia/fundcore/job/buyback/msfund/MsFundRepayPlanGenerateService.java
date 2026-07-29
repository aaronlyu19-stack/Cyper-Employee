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
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.AbstractRepayPlanAnalysisService;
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
public class MsFundRepayPlanGenerateService extends AbstractRepayPlanAnalysisService {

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
                stagePlan.getStageOrderNo() + SPLIT_SYMBOL + DateUtils.dateToString(executeDate,DateStyle.YYYY_MM_DD)).distinct().collect(Collectors.toList());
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
        int length =2;
        if (orderAndStage.length != length) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        List<String> resultlist =new ArrayList<>();
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 执行日期
        Date execDt = DateUtils.stringToDate(orderAndStage[1],DateStyle.YYYY_MM_DD);

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (stageOrder == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + stageOrderNo);
        }
        //还款计划
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        //授信信息
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());

        stagePlanList.forEach(stagePlan -> {
            resultlist.add(new StringBuilder()
                    .append(stageOrder.getLoanReceiptNo())
                    .append(SPLIT_SYMBOL_3)
                    .append(stagePlan.getStageNo())
                    .append(SPLIT_SYMBOL_3)
                    .append(creditInfo.getUid())
                    .append(SPLIT_SYMBOL_3)
                    .append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal()))
                    .append(SPLIT_SYMBOL_3)
                    .append(DateUtils.dateToString(stagePlan.getRepayDate(),DateStyle.YYYY_MM_DD))
                    .append(SPLIT_SYMBOL_3)
                    .append(stagePlan.getHbStatus().equals(StageOrderStatus.PAY_OFF.toString()) ? "Y" : "N")
                    .append(SPLIT_SYMBOL_3)
                    .append(stagePlan.getHbRepaidTime() != null ? DateUtils.dateToString(stagePlan.getHbRepaidTime(),DateStyle.YYYY_MM_DD_HH_MM_SS) : "0000-00-00 00:00:00")
                    .append(SPLIT_SYMBOL_3)
                    .append(stagePlan.getHbStatus().equals(StageOrderStatus.PAY_OFF.toString()) ? MoneyUtil.fen2Yuan(stagePlan.getPrincipal()) : 0)
                    .append(SPLIT_SYMBOL_3)
                    .append("1")
                    .append(SPLIT_SYMBOL_3)
                    .append(DateUtils.getIntervalDays(
                            stagePlan.getHbRepaidTime() == null ? new Date() :stagePlan.getHbRepaidTime(),
                            stagePlan.getRepayDate().before(new Date()) ? stagePlan.getRepayDate() : new Date()) )
                    .append(SPLIT_SYMBOL_3)
                    .append("0101030036")
                    .append(SPLIT_SYMBOL_3)
                    .append(DateUtils.dateToString(execDt,DateStyle.YYYY_MM_DD)).toString());
        });
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(resultlist).build();
        return JSONObject.toJSONString(singleAssembleResult);
    }
}
