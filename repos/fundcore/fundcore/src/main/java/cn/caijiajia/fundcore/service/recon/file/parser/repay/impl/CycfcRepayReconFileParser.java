package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.CYCFC)
public class CycfcRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            log.info("长银还款文件解析：curLine{}", curLine);
            List<String> format = Lists.newArrayList(Splitter.on(",").split(curLine));
            TransLog transLog = transLogService.queryTransLogBySerialNo(format.get(1));
            if (transLog == null) {
                return null;
            }

            if (transLog.getEndStage() > transLog.getBeginStage() && "02".equals(format.get(4))) {
                List<StagePlan> stagePlanList = stagePlanService.getStagePlansBetween(transLog.getStageOrderNo(), transLog.getBeginStage(), transLog.getEndStage());
                for (StagePlan stagePlan : stagePlanList) {
                    RepayReconInfo param = RepayReconInfo.builder()
                            .transId(format.get(0))
                            .transDate(DateUtils.stringToString(format.get(5), DateStyle.YYYY_MM_DD, DateStyle.YYYYMMDD))
                            .totalAmount(new BigDecimal(format.get(7)).multiply(new BigDecimal(100)))
                            .transStatus(TransResultStatus.SUCCESS)
                            .stage(String.valueOf(stagePlan.getStageNo()))
                            .originData(curLine)
                            .reconType(context.getReconType())
                            .build();
                    if (transLog.getBeginStage().equals(stagePlan.getStageNo())) {
                        int planTotalAmt = stagePlan.getPrincipal() + getValue(format.get(9)) + getValue(format.get(10));
                        param.setTotalAmount(new BigDecimal(planTotalAmt));
                        param.setActualRepaidPrincipal(stagePlan.getPrincipal());
                        param.setActualRepaidInterest(getValue(format.get(9)));
                        param.setActualRepaidPenalty(getValue(format.get(10)));
                    } else {
                        param.setTotalAmount(new BigDecimal(stagePlan.getPrincipal()));
                        param.setActualRepaidPrincipal(stagePlan.getPrincipal());
                        param.setActualRepaidInterest(0);
                        param.setActualRepaidPenalty(0);
                    }
                    jsonObjects.add(JSON.parseObject(JSON.toJSONString(param)));
                }
            } else {
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(format.get(0))
                        .transDate(DateUtils.stringToString(format.get(5), DateStyle.YYYY_MM_DD, DateStyle.YYYYMMDD))
                        .totalAmount(new BigDecimal(format.get(7)).multiply(new BigDecimal(100)))
                        .transStatus(TransResultStatus.SUCCESS)
                        .stage(String.valueOf(transLog.getBeginStage()))
                        .originData(curLine)
                        .reconType(context.getReconType())
                        .actualRepaidPrincipal(getValue(format.get(8))) //实还本金
                        .actualRepaidInterest(getValue(format.get(9))) //实还利息
                        .actualRepaidPenalty(getValue(format.get(10))) //实结罚息
                        .build();
                jsonObjects.add(JSON.parseObject(JSON.toJSONString(param)));
            }
        } catch (Exception ex) {
            log.warn("长银还款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "长银还款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private int getValue(String val) {
        return new BigDecimal(val).multiply(new BigDecimal(100)).intValue();
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        if (StringUtils.isNotEmpty(curLine) && curLine.contains("out_appl_seq")) {
            return true;
        }
        return false;
    }
}
