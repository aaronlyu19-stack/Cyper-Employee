package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 蓝海银行还款对账解析
 *
 * @author wuhw
 * @date 2022/03/31/5:29 下午
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.LANHAIBANK)
public class LanHaiBankRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.info("LANHAIBANK蓝海银行还款对账文件解析-{}数据:{}", context.getReconType(), curLine);
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            if (StringUtils.isBlank(curLine) ||
                    curLine.startsWith("H") ||
                    curLine.startsWith("F")) {
                return Collections.emptyList();
            }
            if (curLine.startsWith("D")) {
                String[] resultList = curLine.split("\\|");
                RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                        .transId(resultList[2])
                        .transDate(getTransDate(resultList[3]))
                        .transAmt(new BigDecimal(resultList[5]).multiply(new BigDecimal(100)))
                        .totalAmount(new BigDecimal(resultList[5]).multiply(new BigDecimal(100)))
                        .transStatus("S".equals(resultList[9]) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED)
                        .originData(curLine)
                        .stage(resultList[4])
                        .reconType(context.getReconType())
                        //实还本金
                        .actualRepaidPrincipal(new BigDecimal(resultList[6]).multiply(new BigDecimal(100)).intValue())
                        //实还利息
                        .actualRepaidInterest(new BigDecimal(resultList[7]).multiply(new BigDecimal(100)).intValue())
                        //实还罚息
                        .actualRepaidPenalty(new BigDecimal(resultList[11]).multiply(new BigDecimal(100)).intValue())
                        .build();
                StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(resultList[2]);
                if (Objects.isNull(stageOrder)){
                    log.warn("蓝海银行还款对账借据信息不存在:{}",resultList[2]);
                    return Collections.emptyList();
                }
                //需要进行缩期处理
                if ("A".equals(resultList[4])){
                    if ("1".equals(resultList[8])) {
                        jsonObjects.addAll(splitSettlePlanAdvanceSettle(stageOrder, repayReconInfo));
                    }else {
                        jsonObjects.addAll(splitSettlePlan(stageOrder, repayReconInfo));
                    }
                }else {
                    //分期代偿
                    if ("2".equals(resultList[8])){
                        Integer termNo = Integer.valueOf(resultList[4]);
                        StagePlan plan = new StagePlan();
                        plan.setIsMargin(true);
                        stagePlanService.updatePlanByOrderNoAndStageNo(plan,stageOrder.getStageOrderNo(),termNo);
                        repayReconInfo.setActualLabel(ClearingRepayLabelEnum.COMPENSATORY.getCode());
                    }
                    jsonObjects.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
                }
            }
        } catch (Exception ex) {
            log.warn("LANHAIBANK蓝海银行还款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "LANHAIBANK蓝海银行还款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private List<JSONObject> splitSettlePlanAdvanceSettle(StageOrder order, RepayReconInfo repayReconInfo) {
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();
        String stageOrderNo = order.getStageOrderNo();
        TransLogExample example = new TransLogExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                .andBankEqualTo(order.getFund()).andTransTypeEqualTo(TransType.INCOME.toString())
                .andEndStageEqualTo(order.getTotalStage());
        List<TransLog> transLogs = transLogService.selectTransLogs(example);
        if (transLogs == null || transLogs.size() == 0){
            log.warn("蓝海银行提前结清还款交易记录不存在:{}",stageOrderNo);
            return Collections.emptyList();
        }
        TransLog transLog = transLogs.get(0);
        StagePlanExample example1 = new StagePlanExample();
        example1.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                .andStageNoBetween(transLog.getBeginStage(),transLog.getEndStage())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundEqualTo(order.getFund());
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByExample(example1);
        for (StagePlan stagePlan : stagePlans) {
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            if (transLog.getBeginStage().intValue() == stagePlan.getStageNo().intValue()) {
                RepayReconInfo reconInfo = RepayReconInfo.builder()
                        .transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(repayReconInfo.getTransStatus())
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(principle.add(new BigDecimal(repayReconInfo.getActualRepaidInterest())))
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(repayReconInfo.getActualRepaidInterest())
                        .actualRepaidPenalty(0)
                        .build();
                repayReconInfos.add(reconInfo);
            } else {
                RepayReconInfo reconInfo = RepayReconInfo.builder()
                        .transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(repayReconInfo.getTransStatus())
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(principle)
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(0)
                        .actualRepaidPenalty(0)
                        .build();
                repayReconInfos.add(reconInfo);
            }
        }
        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());

    }

    private String getTransDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            return DateUtils.stringToString(dateStr, DateStyle.YYYYMMDD);
        }
        return null;
    }

    private List<JSONObject> splitSettlePlan(StageOrder order, RepayReconInfo repayReconInfo) {
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();
        String stageOrderNo = order.getStageOrderNo();
        // 查询订单的还款计划，并倒序排列
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andFundEqualTo(order.getFund());
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByExample(example);
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        List<Integer> stageNos = stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList());
        int minStage = stageNos.stream().mapToInt(Integer::intValue).min().orElse(1);
        for (StagePlan stagePlan : stagePlans) {
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            if (minStage == stagePlan.getStageNo()) {
                RepayReconInfo reconInfo = RepayReconInfo.builder()
                        .transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(repayReconInfo.getTransStatus())
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(principle.add(new BigDecimal(repayReconInfo.getActualRepaidInterest())))
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(repayReconInfo.getActualRepaidInterest())
                        .actualRepaidPenalty(0)
                        .build();
                repayReconInfos.add(reconInfo);
            } else {
                RepayReconInfo reconInfo = RepayReconInfo.builder()
                        .transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(repayReconInfo.getTransStatus())
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(principle)
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(0)
                        .actualRepaidPenalty(0)
                        .build();
                repayReconInfos.add(reconInfo);
            }
        }
        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }
}
