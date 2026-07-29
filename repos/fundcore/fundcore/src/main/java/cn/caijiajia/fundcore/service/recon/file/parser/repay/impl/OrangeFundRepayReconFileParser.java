package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.database.IStageOrderAdapterService;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.ORANGEFUND)
public class OrangeFundRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    @Autowired
    private IStageOrderAdapterService stageOrderAdapterService;
    
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    
    @Autowired
    private TransLogService transLogService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.warn("orangefund桔子分期还款对账文件解析-{}数据:{}", context.getReconType(), curLine);
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            String[] resultList = curLine.split("\\|");
            TransResultStatus status = TransResultStatus.SUCCESS;
            cn.caijiajia.fundcore.bo.common.RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                    .transStatus(status)
                    .transId(resultList[0])
                    .repayNo(resultList[1])
                    .reconType(context.getReconType())
                    .transAmt(new BigDecimal(resultList[6]))
                    .totalAmount(new BigDecimal(resultList[6]))
                    .transDate(getTransDate(resultList[5]))
                    .stage(resultList[4])
                    .repayMode(resultList[3])
                    .actualRepaidTotalAmount(new BigDecimal(resultList[6]).intValue())
                    .actualRepaidPrincipal(new BigDecimal(resultList[7]).intValue())
                    .actualRepaidInterest(new BigDecimal(resultList[8]).intValue())
                    .actualRepaidPenalty(new BigDecimal(resultList[11]).intValue())
                    .actualRepaidCharge(new BigDecimal(resultList[10]).intValue())
                    .originData(curLine)
                    .build();
            if (StringUtils.equals("S", resultList[3])) {
                StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(resultList[0]);
                jsonObjects.addAll(splitRepayReconInfo(stageOrder.getStageOrderNo(), repayReconInfo, stageOrder));
            } else {
            	jsonObjects.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
            }
        } catch (Exception ex) {
            log.warn("orangefund桔子分期还款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "orangefund桔子分期还款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }
    
    protected List<JSONObject> splitRepayReconInfo(String stageOrderNo, RepayReconInfo repayReconInfo, StageOrder stageOrder) {
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();

        TransLog transLog = transLogService.selectRepayTransLogBySerialNo(repayReconInfo.getRepayNo());
        // 查询订单的还款计划，并倒序排列
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, IntStream.rangeClosed(transLog.getBeginStage(),
                stageOrder.getTotalStage()).boxed().collect(Collectors.toList()));
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        for (StagePlan stagePlan : stagePlans){
            // 对账总金额
            BigDecimal totalAmount = repayReconInfo.getTotalAmount();
            //每一期的本金，不变
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            // 当前期次号不等于结清开始期次，则利息，罚息，担保费都是0
            // 利息，罚息，担保费都落在首期上
            if (!StringUtils.equals(stagePlan.getStageNo().toString(), transLog.getBeginStage().toString())) {
                RepayReconInfo reconInfo = RepayReconInfo.builder()
                        .transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(principle)
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(0)
                        .actualRepaidFee(0)
                        .actualRepaidPenalty(0)
                        .actualRepaidCharge(0) //担保费
                        .build();
                repayReconInfos.add(reconInfo);
                // 剩余还款总金额
                repayReconInfo.setTotalAmount(totalAmount.subtract(principle));
            } else {
                RepayReconInfo lastRepayReconInfo = RepayReconInfo.builder()
                        .transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(repayReconInfo.getTotalAmount())
                        .actualRepaidPrincipal(principle.intValue())
                        .actualRepaidInterest(repayReconInfo.getActualRepaidInterest())
                        .actualRepaidPenalty(repayReconInfo.getActualRepaidPenalty())
                        .actualRepaidFee(repayReconInfo.getActualRepaidFee())
                        .actualRepaidCharge(repayReconInfo.getActualRepaidCharge()) //担保费
                        .build();
                repayReconInfos.add(lastRepayReconInfo);
            }
        }

        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }

    private String getTransDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            return dateStr;
//            return DateUtils.stringToString(dateStr, DateStyle.YYYY_MM_DD);
        }
        return null;
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
