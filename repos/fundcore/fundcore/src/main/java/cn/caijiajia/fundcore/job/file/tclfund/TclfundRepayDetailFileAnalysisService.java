package cn.caijiajia.fundcore.job.file.tclfund;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * TCL代偿后还款文件
 */
@Slf4j
@Service
@SupportBank(BankEnum.TCLFUND)
class TclfundRepayDetailFileAnalysisService extends AbstractRepayDetailAnalysisService {
    private static final String SPLIT_SYMBOL = "#";
    private static final String SYMBOL = "|";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private StageOrderService stageOrderService;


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
        boolean isBuyBack = "BUYBACK".equals(stagePlan.getFundPreStatus());
        StringBuilder sb = new StringBuilder();
        //放款申请号
        sb.append(stageOrder.getTransSerial()).append(SYMBOL);
        //还款申请号
        sb.append(SYMBOL);
        //借据号
        sb.append(stageOrder.getLoanReceiptNo()).append(SYMBOL);
        //还款期次
        sb.append(stagePlan.getStageNo()).append(SYMBOL);
        //还款模式
        sb.append("02").append(SYMBOL);
        //还款类型
        sb.append(getRepayType(stagePlan,isBuyBack,stageOrder,repayDetailLogs)).append(SYMBOL);
        //还款类别
        sb.append(isBuyBack ? "02" : "01").append(SYMBOL);
        //还款时间
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), "yyyy-MM-dd")).append(SYMBOL);
        //还款总金额
        sb.append(repayDetailLogs.stream().mapToInt(RepayDetailLog::getRealRepayAmount).sum()).append(SYMBOL);
        //还款本金
        sb.append(repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum()).append(SYMBOL);
        //还款利息
        sb.append(repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum()).append(SYMBOL);
        //还款罚息
        sb.append(repayDetailLogs.stream().mapToInt(RepayDetailLog::getFee).sum()).append(SYMBOL);
        //融担费用
        sb.append(repayDetailLogs.stream().mapToInt(RepayDetailLog::getWarrantyFee).sum()).append(SYMBOL);
        //其他费用 (服务费)
        sb.append(repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrepaymentFee).sum()).append(SYMBOL);
        //结清标识
        sb.append("PAY_OFF".equals(stageOrder.getHbStatus()) ? "02" : "01").append(SYMBOL);
        //减免费用
        sb.append(stagePlan.getInterest() - repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum());

        resultList.add(sb.toString());
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(resultList).build();
        return JSON.toJSONString(singleAssembleResult);
    }

    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<StagePlan> marginPlans = getMarginPlans(bank, executeDate);
        return marginPlans.stream().map(stagePlan ->
                        stagePlan.getStageOrderNo() + SPLIT_SYMBOL + stagePlan.getStageNo())
                .collect(toList());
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

    private String getRepayType(StagePlan stagePlan, Boolean isBuyBack, StageOrder order,List<RepayDetailLog> repayDetailLogs) {
        DateTime repayDateTime = new DateTime(stagePlan.getHbRepaidTime()).withTimeAtStartOfDay();
        DateTime agreeRepayDateTime = new DateTime(stagePlan.getRepayDate()).withTimeAtStartOfDay();
        int i = repayDateTime.compareTo(agreeRepayDateTime);
        if ("PAY_OFF".equals(order.getHbStatus()) && i < 0) {
            return "02";
        }
        switch (i) {
            case 1:
                return "03";
            case -1:
                return "01";
            default:
                return "00";
        }
    }
}
