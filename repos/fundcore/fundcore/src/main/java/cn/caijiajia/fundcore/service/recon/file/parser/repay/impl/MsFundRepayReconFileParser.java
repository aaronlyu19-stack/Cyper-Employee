package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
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
import cn.caijiajia.standingbook.common.constants.assetlabel.AssetLabelEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_SPEC;


/**
 * MSFUND还款对账解析
 *
 * @author admin
 * @date 2022/03/31/5:29 下午
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.MSFUND)
public class MsFundRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    private static List<String> statusList =Lists.newArrayList("04","05","06","07");
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.info("MSFUND还款对账文件解析-{}数据:{}", context.getReconType(), curLine);
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            String[] resultList = curLine.split(SPLIT_SYMBOL_SPEC);
            RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                    .transId(resultList[2])
                    .transDate(getTransDate(resultList[14]))
                    .transAmt(new BigDecimal(resultList[6]).multiply(new BigDecimal(100)))
                    .totalAmount(new BigDecimal(resultList[6]).multiply(new BigDecimal(100)))
                    .transStatus(statusList.contains(resultList[12]) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED)
                    .originData(curLine)
                    .stage(resultList[5])
                    .reconType(context.getReconType())
                    .actualLabel("07".equals(resultList[12]) ? ClearingRepayLabelEnum.BUYBACK.getCode(): null)
                    //实还本金
                    .actualRepaidPrincipal(new BigDecimal(resultList[7]).multiply(new BigDecimal(100)).intValue())
                    //实还利息
                    .actualRepaidInterest(new BigDecimal(resultList[8]).multiply(new BigDecimal(100)).intValue())
                    //实还罚息
                    .actualRepaidPenalty(new BigDecimal(resultList[10]).multiply(new BigDecimal(100)).intValue())
                    .build();
            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(resultList[2]);
            if (Objects.isNull(stageOrder)){
                log.warn("MSFUND还款对账借据信息不存在:{}",resultList[2]);
                return Collections.emptyList();
            }

            List<StagePlan> stagePlans = getStagePlans(stageOrder);
            if (CollectionUtils.isEmpty(stagePlans)){
                log.warn("MSFUND还款对账不存在lending的分期信息:{}",resultList[2]);
                return Collections.emptyList();
            }

            //需要进行缩期处理
            if ("04".equals(resultList[12])){
                jsonObjects.addAll(splitSettlePlanSettle(repayReconInfo,stagePlans));
            }else if("07".equals(resultList[12])) {
                jsonObjects.addAll(splitSettlePlanSettle(repayReconInfo,stagePlans));
                // 更新还款状态
                StagePlan updateStagePlan = new StagePlan();
                updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setFundRepaidTime(DateUtils.stringToDate(repayReconInfo.getTransDate(), "yyyy-MM-dd"));
                updateStagePlan.setReconState(ReconResultStatus.SUCCESS.toString());
                updateStagePlan.setFundPreStatus(AssetLabelEnum.BUYBACK.toString());
                stagePlanService.updatePlanByOrderNoAndStageNoList(updateStagePlan, stageOrder.getStageOrderNo(), stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList()));
            }else {
                jsonObjects.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
            }
        } catch (Exception ex) {
            log.warn("MSFUND还款对账文件逐行解析发生异常，curLine=[{}],{}", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "MSFUND还款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private List<StagePlan> getStagePlans(StageOrder order){
        StagePlanExample example1 = new StagePlanExample();
        example1.createCriteria().andStageOrderNoEqualTo(order.getStageOrderNo())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andFundEqualTo(order.getFund());
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByExample(example1);
        return stagePlans;
    }
    private List<JSONObject> splitSettlePlanSettle(RepayReconInfo repayReconInfo,List<StagePlan> stagePlans) {
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();
        Integer minStageNo = stagePlans.stream().min((o1,o2)->o1.getStageNo()-o2.getStageNo()).get().getStageNo();
        for (StagePlan stagePlan : stagePlans) {
            if(minStageNo.equals(stagePlan.getStageNo())) {
                RepayReconInfo reconInfo = RepayReconInfo.builder()
                        .transId(repayReconInfo.getTransId())
                        .reconType(repayReconInfo.getReconType())
                        .transDate(repayReconInfo.getTransDate())
                        .transStatus(repayReconInfo.getTransStatus())
                        .originData(repayReconInfo.getOriginData())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .totalAmount(new BigDecimal(stagePlan.getPrincipal())
                                .add(new BigDecimal(repayReconInfo.getActualRepaidInterest()))
                                .add(new BigDecimal(repayReconInfo.getActualRepaidPenalty()))
                                )
                        .actualRepaidPrincipal(stagePlan.getPrincipal())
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
                        .totalAmount(new BigDecimal(stagePlan.getPrincipal()))
                        .actualRepaidPrincipal(stagePlan.getPrincipal())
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

    @Override
    public boolean isHeadOrTail(String curLine) {
//        List<String> fileList = Splitter.on(SPLIT_SYMBOL_SPEC).splitToList(curLine);;
        String[] resultList = curLine.split(SPLIT_SYMBOL_SPEC);
        if(resultList.length < 7){
            log.warn("msfund蒙商还款对账文件isHeadOrTail-true,{}",curLine);
            return true;
        }
        return false;
    }
}
