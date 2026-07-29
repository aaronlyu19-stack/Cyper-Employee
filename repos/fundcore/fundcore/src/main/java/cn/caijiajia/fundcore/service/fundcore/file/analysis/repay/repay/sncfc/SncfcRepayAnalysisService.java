package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.sncfc;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.OFFLINE;
import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.ONLINE;

/**
 * Created by huangshimin on 2022-04-24.
 */
@Slf4j
@Service
@SupportBank(BankEnum.SNCFC)
public class SncfcRepayAnalysisService extends AbstractRepayAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private TransLogService transLogService;

    protected static final  String ERECT_LINE = "|";

    protected static final  Map<String, String> DEDUCT_CHANNEL = Maps.newHashMap();

    static {
        DEDUCT_CHANNEL.put("ALLINPAY", "02");
        DEDUCT_CHANNEL.put("LIANLIANPAY", "01");
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        return null;
    }

    @Override
    public String analysis(String bank, String orderNo, Map<String, Object> ext) {
        String[] orderAndStage = orderNo.split(SPLIT_SYMBOL);
        // 订单号
        String stageOrderNo;
        String repayType = "PY";
        if (orderAndStage[0].contains("-")) {
            String[] split = orderAndStage[0].split("-");
            stageOrderNo = split[0];
            repayType = "DC";
        } else {
            // 订单号
            stageOrderNo = orderAndStage[0];
        }
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        // 订单
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        Date fileDate = (Date) ext.get("fileDate");

        if (!StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus()) && DateUtils.compareDate(fileDate, stagePlan.getRepayDate()) < 0) {
            return "";
        }


        List<RepayDetailLogWithBLOBs> repayDetailLogs = "DC".equals(repayType) ? null : repayDetailLogService.queryRepayDetailsWithBLOBS(stageOrderNo, Lists.newArrayList(stageNo));


        // 还款的所有其次
        List<Integer> integers = Lists.newArrayList(stageNo);
        // 还款分期
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        // 实还本金
        Integer principle = stagePlan.getPrincipal();
        // 实还利息
        Integer interest = stagePlan.getInterest();

        Integer repayAmount = stagePlan.getTotalAmount();

        if (!"DC".equals(repayType) && StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus()) && isRepayAdvance(stagePlan)) {
            repayType = "FR";
            stagePlans = querySettleStageNos(stageOrderNo, fileDate);
            integers = Lists.transform(stagePlans, StagePlan::getStageNo);
            repayDetailLogs = repayDetailLogService.queryRepayDetailsWithBLOBS(stageOrderNo, integers);

            // 本地的本金总和
            principle = stagePlans.stream().mapToInt(StagePlan::getPrincipal).sum();

            // 线下还款试算的总金额
            Integer fundTrialAmt  = repayDetailLogs.stream().filter(repayDetailLog -> repayDetailLog.getRsvFee1() != null).mapToInt(RepayDetailLog::getRsvFee1).sum();
            interest = fundTrialAmt - principle;

            // 实际入账的还款总额
            repayAmount = interest + principle;

        }


        TransLog transLog = CollectionUtils.isNotEmpty(repayDetailLogs) ? transLogService.selectTransLogByBizSerial(repayDetailLogs.get(0).getIncomeSerial()) : null;


        StringBuilder builder = new StringBuilder();

        boolean isSettle = Objects.equals("FR", repayType);
        String repayDate;
        if ("PY".equals(repayType) && DateUtils.compareDate(stagePlans.get(0).getRepayDate(), stagePlans.get(0).getHbRepaidTime()) > 0) {
            repayDate = DateUtils.dateToString(stagePlans.get(0).getRepayDate(), DateStyle.YYYYMMDD);
        } else {
            repayDate = DateUtils.dateToString(stagePlans.get(0).getHbRepaidTime(), DateStyle.YYYYMMDD);
        }


        builder.append(ERECT_LINE)
                .append(order.getTransSerial())
                .append(ERECT_LINE)
                .append("DC".equals(repayType) ? DateUtils.dateToString(fileDate, DateStyle.YYYYMMDD) : repayDate)
                .append(ERECT_LINE)
                .append(Collections.min(integers))
                .append(ERECT_LINE)
                .append(repayAmount)
                .append(ERECT_LINE)
                .append(principle)
                .append(ERECT_LINE)
                .append(isSettle ? 0 : interest)
                .append(ERECT_LINE)
                .append(0)
                .append(ERECT_LINE)
                .append(0)
                .append(ERECT_LINE)
                .append(isSettle ? interest : 0)
                .append(ERECT_LINE)
                .append(repayType).append(ERECT_LINE)
                .append(transLog == null ? "" : Objects.equals(transLog.getSubTransType(),ONLINE.name()) && DEDUCT_CHANNEL.containsKey(transLog.getDeductChannel()) ? DEDUCT_CHANNEL.get(transLog.getDeductChannel()) : "03");

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", repayAmount);
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }

    private boolean isRepayAdvance(StagePlan stagePlan) {
        Date currentDate = DateUtils.getStartTimeOfDay(stagePlan.getHbRepaidTime());
        return stagePlan.getStageNo().equals(stagePlan.getTotalStage()) ? DateTimeComparator.getInstance().compare(currentDate, stagePlan.getRepayDate()) < 0 : DateTimeComparator.getInstance().compare(currentDate, stagePlan.getRepayDate()) <= 0;
    }

    private List<StagePlan> querySettleStageNos(String orderNo, Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andStageOrderNoEqualTo(orderNo)
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanExample.setOrderByClause("stage_no");
        return stagePlanService.selectByExample(stagePlanExample);
    }
}
