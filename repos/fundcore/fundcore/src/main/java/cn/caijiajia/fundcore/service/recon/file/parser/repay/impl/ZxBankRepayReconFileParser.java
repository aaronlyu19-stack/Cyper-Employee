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
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 蓝海银行还款对账解析
 *
 * @author wuhw
 * @date 2022/03/31/5:29 下午
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.ZXBANK,supportBanks = {BankEnum.ZXXWDBANK})
public class ZxBankRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.info("ZXBANK振兴银行还款对账文件解析-{}数据:{}", context.getReconType(), curLine);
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
                        .transId(resultList[1])
                        .transDate(getTransDate(resultList[8]))
                        .transAmt(new BigDecimal(resultList[3]).multiply(new BigDecimal(100)))
                        .totalAmount(new BigDecimal(resultList[3]).multiply(new BigDecimal(100)))
                        .transStatus("00".equals(resultList[13]) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED)
                        .originData(curLine)
                        .stage(resultList[2])
                        .reconType(context.getReconType())
                        //实还本金
                        .actualRepaidPrincipal(new BigDecimal(resultList[4]).multiply(new BigDecimal(100)).intValue())
                        //实还利息
                        .actualRepaidInterest(new BigDecimal(resultList[5]).multiply(new BigDecimal(100)).intValue())
                        //实还罚息
                        .actualRepaidPenalty(new BigDecimal(resultList[6]).multiply(new BigDecimal(100)).intValue())
                        .build();
                StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(resultList[1]);
                if (Objects.isNull(stageOrder)){
                    log.warn("ZXBANK振兴还款对账借据信息不存在:{}",resultList[2]);
                    return Collections.emptyList();
                }
                //需要进行缩期处理
                if ("1".equals(resultList[10])){
                        jsonObjects.addAll(splitSettlePlanAdvanceSettle(stageOrder, repayReconInfo));
                }else {
                    jsonObjects.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
                }
            }
        } catch (Exception ex) {
            log.warn("ZXBANK振兴银行还款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "ZXBANK振兴银行还款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private List<JSONObject> splitSettlePlanAdvanceSettle(StageOrder order, RepayReconInfo repayReconInfo) {
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();
        String stageOrderNo = order.getStageOrderNo();
        List<StagePlan> stagePlans = stagePlanService.getStagePlansBetween(stageOrderNo,
                Integer.parseInt(repayReconInfo.getStage()),
                order.getTotalStage());
        for (StagePlan stagePlan : stagePlans) {
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            if (Integer.parseInt(repayReconInfo.getStage())  == stagePlan.getStageNo()) {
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
                        .actualRepaidPenalty(repayReconInfo.getActualRepaidPenalty())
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
}
