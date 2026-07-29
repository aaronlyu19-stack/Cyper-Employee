package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.ygxjcfc;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2021-04-22.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.YGXJCFC)
public class YgxjcfcRepayFileService extends AbstractRepayAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private StagePlanMapper stagePlanMapper;

    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String orderNo, Map<String, Object> ext) {
        String[] orderAndStage = orderNo.split("#");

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

        // 订单
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        // 文件日期
        Date fileDate = (Date) ext.get("fileDate");

        if (!StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus()) && DateUtils.compareDate(fileDate, stagePlan.getRepayDate()) < 0) {
            return "";
        }

        // 不支持在还款日做提前结清，所以只需判断，订单状态和当前还款计划的还款时间
        String repayType = "1";

        // 还款的所有其次
        List<Integer> integers = Lists.newArrayList(stageNo);
        // 还款分期
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);
        // 实还本金
        Integer principle = stagePlan.getPrincipal();
        // 实还利息
        Integer interest = stagePlan.getInterest();

        Integer repayAmount = stagePlan.getTotalAmount();
        if (StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus()) && isRepayAdvance(stagePlan)) {
            repayType = "3";
            stagePlans = querySettleStageNos(stageOrderNo, fileDate);
            integers = Lists.transform(stagePlans, StagePlan::getStageNo);
            List<RepayDetailLogWithBLOBs> repayDetailLogs = repayDetailLogService.queryRepayDetailsWithBLOBS(stageOrderNo, integers);

            // 本地的本金总和
            principle = stagePlans.stream().mapToInt(StagePlan::getPrincipal).sum();

            // 这边做兼容，判断是否拿到资方的试算金额
            if (repayDetailLogs.stream().anyMatch(log -> log.getRsvFee2() != null && log.getRsvFee2() > 0)) {
                // 线下还款试算的总金额
                Integer fundTrialAmt  = repayDetailLogs.stream().mapToInt(RepayDetailLog::getRsvFee2).sum();
                interest = fundTrialAmt - principle;
            } else {
                // 核心入账的利息
                Integer settleInterest = repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum();
                // 核心入账的本金
                Integer settlePrinciple = repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum();

                // 线上结清的情况下，那入账的本金+利息，减去本地本金等于结清的利息
                interest = settleInterest + settlePrinciple - principle;
            }

            // 实际入账的还款总额
            repayAmount = interest + principle;
        }

        Date realRepayDate = stagePlans.get(0).getHbRepaidTime();

        if ("1".equals(repayType) && DateUtils.compareDate(realRepayDate, stagePlans.get(0).getRepayDate()) < 0) {
            realRepayDate = stagePlans.get(0).getRepayDate();
        }

        StringBuilder builder = new StringBuilder();
        // 客户来源（合作方）
        builder.append("SHH001").append("|+|");
        // 用信审批申请编号
        builder.append(order.getTransSerial()).append("|+|");
        // 交易流水号
        builder.append(stagePlans.get(0).getStagePlanNo()).append("|+|");
        // 结算日期
        builder.append(DateUtils.dateToString(stagePlans.get(0).getRepayDate(), DateStyle.YYYYMMDD)).append("|+|");
        // 期序
        builder.append(integers.get(0)).append("|+|");
        // 应还日期
        builder.append(DateUtils.dateToString(stagePlans.get(0).getRepayDate(), DateStyle.YYYYMMDD)).append("|+|");
        // 实际还款日期
        builder.append(DateUtils.dateToString(realRepayDate, DateStyle.YYYYMMDD)).append("|+|");
        // 实际还款时间
        builder.append(DateUtils.dateToString(realRepayDate, DateStyle.HHMMSS)).append("|+|");
        // 还款类型
        builder.append(repayType).append("|+|");
        // 还款方式
        builder.append("1").append("|+|");
        // 还款后本期状态
        builder.append("3").append("|+|");
        // 抵扣劵抵扣扣金额
        builder.append("0|+|");
        // 折扣利息金额
        builder.append("0|+|");
        // 折扣罚息金额
        builder.append("0|+|");
        // 折扣费用金额
        builder.append("0|+|");
        // 实际还款金额
        builder.append(MoneyUtil.fen2Yuan(repayAmount)).append("|+|");
        // 本金发生额
        builder.append(MoneyUtil.fen2Yuan(principle)).append("|+|");
        // 利息发生额
        builder.append(MoneyUtil.fen2Yuan(interest)).append("|+|");
        // 罚息发生额
        builder.append("0|+|");
        // 复利发生额
        builder.append("0|+|");
        // 费用发生额
        builder.append("0|+|");
        // 文件日期
        builder.append(DateUtils.dateToString(fileDate, DateStyle.YYYY_MM_DD));


        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalAmt", principle + interest);
        jsonObject.put("analysis", builder.toString());
        return jsonObject.toJSONString();
    }

    private List<StagePlan> querySettleStageNos(String orderNo, Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andStageOrderNoEqualTo(orderNo)
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andHbRepaidTimeBetween(new DateTime(date).withTimeAtStartOfDay().toDate(),
                        new DateTime(date).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate()).andIsMarginIsNull()
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanExample.setOrderByClause("stage_no");
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    //todo 这边要不要把还款日当天结清的也统计，因为不是所有的还款入口都有控制
    private boolean isRepayAdvance(StagePlan stagePlan) {
        StagePlan lastPlan = stagePlanService.getStagePlanByStage(stagePlan.getStageOrderNo(), stagePlan.getTotalStage());
        Date currentDate = DateUtils.getStartTimeOfDay(lastPlan.getHbRepaidTime());
        return DateTimeComparator.getInstance().compare(currentDate, lastPlan.getRepayDate()) < 0;
    }
}
























