package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static java.util.stream.Collectors.toMap;

/**
 * Created by huangshimin on 2020-11-26.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.HAMIBANK)
public class HamiBankRepayReconFileParser implements IRepayReconFileParser {

    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;


    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> list = Lists.newArrayList();
        try {
            JSONObject jsonObject = JSONObject.parseObject(fileStr);
            // 借据号
            String loanNo = jsonObject.getString("loanNo");
            // 实际还款日期
            String repayDate = jsonObject.getString("repayDate").replace("/","");
            // 实还金额
            BigDecimal chargeAmout = new BigDecimal(jsonObject.getString("chargeAmout")).multiply(BigDecimal.valueOf(100));
            // 还款状态
            String repayStatus = jsonObject.getString("repayStatus");
            // 还款类型 04：提前结清
            String repayMode = jsonObject.getString("repayMode");
            // 还款期次，结清为首期
            String repayStage = jsonObject.getString("repayStage");

            TransResultStatus status = TransResultStatus.UNKNOWN;
            if ("S".equals(repayStatus)) {
                status = TransResultStatus.SUCCESS;
            } else if ("F".equals(repayStatus)) {
                status = TransResultStatus.FAILED;
            }

            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
            if (stageOrder == null) {
                log.warn("未找到该借据，资方数据：{}", JSONObject.toJSONString(jsonObject));
                return list;
            }

            // 结清
            if ("04".equals(repayMode)) {
                splitSettlePlan(stageOrder, repayStage, chargeAmout, repayDate, status, jsonObject, list);
            } else {
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(loanNo)
                        .reconType(ReconType.REPAY.name())
                        .stage(repayStage)
                        .repayMode(repayMode)
                        .transDate(repayDate)
                        .totalAmount(chargeAmout)
                        .transStatus(status)
                        .originData(JSONObject.toJSONString(jsonObject))
                        .build();
                StagePlan stagePlan = stagePlanService.getStagePlan(stageOrder.getStageOrderNo(), Integer.valueOf(repayStage));
                if (stagePlan == null) {
                    log.warn("未找到订单信息，资方数据：{}", JSONObject.toJSONString(jsonObject));
                    return list;
                }
                insertSingleTransLog(stagePlan, getRepaidTime(repayDate), stageOrder);
                list.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            }
            log.info("哈密还款对账文件解析结果:{}", JSONObject.toJSONString(list));
            return list;
        } catch (Exception e) {
            log.warn("哈密还款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);

        }
    }

    private void insertSingleTransLog(StagePlan stagePlan, Date fundRepayDate, StageOrder stageOrder) {
        String bizSerial = stagePlan.getStagePlanNo() + "_singleRepay";
        if (transLogService.selectTransLogByBizSerial(bizSerial) == null) {
            //单期还款的translog
            TransLog transLog = new TransLog();
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setBizSerial(bizSerial);
            transLog.setUid(stageOrder.getUid());
            transLog.setStageOrderNo(stageOrder.getStageOrderNo());
            transLog.setBeginStage(stagePlan.getStageNo());
            transLog.setEndStage(stagePlan.getStageNo());
            transLog.setAmount(stagePlan.getTotalAmount());
            transLog.setTransType(TranType.REPAY.toString());
            transLog.setSubTransType(BankEnum.HAMIBANK.name() + "_" + TranType.REPAY.toString());
            transLog.setResult(TransResultStatus.UNKNOWN.toString());
            transLog.setBank(BankEnum.HAMIBANK.name());
            transLog.setMerchDate(fundRepayDate);
            transLog.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
            transLog.setAssetId(stageOrder.getAssetId());
            transLogService.insertSelective(transLog);
        }
    }

    private void splitSettlePlan(StageOrder stageOrder, String repayStage, BigDecimal chargeAmout, String repayDate, TransResultStatus status, JSONObject jsonObject, List<JSONObject> list) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andBeginStageEqualTo(Integer.valueOf(repayStage))
                .andAmountGreaterThanOrEqualTo(chargeAmout.intValue())
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            String loanNo = stageOrder.getLoanReceiptNo();
            TransLog transLog = transLogs.get(0);
            List<StagePlan> stagePlanList = stagePlanService.selectEarltSettlePlans(stageOrder.getStageOrderNo(), transLog.getBeginStage(), transLog.getEndStage());
            Map<Integer, StagePlan> stagePlanMap = stagePlanList.stream().collect(toMap(StagePlan::getStageNo, stagePlan -> stagePlan));
            BigDecimal usedAmount = BigDecimal.ZERO;
            for (int i = transLog.getEndStage(); i >= transLog.getBeginStage(); i--) {
                StagePlan stagePlan = stagePlanMap.get(i);
                BigDecimal principal = new BigDecimal(stagePlan.getPrincipal());
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(loanNo)
                        .reconType(ReconType.REPAY.name())
                        .stage(String.valueOf(stagePlan.getStageNo()))
                        .transDate(repayDate)
                        .totalAmount(i == transLog.getBeginStage() ? chargeAmout.subtract(usedAmount) : principal)
                        .transStatus(status)
                        .originData(JSONObject.toJSONString(jsonObject))
                        .build();
                usedAmount = usedAmount.add(principal);
                list.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            }
        }
    }

    protected Date getRepaidTime(String dateStr) {
        try {
            return (DateUtils.stringToDate(dateStr));
        } catch (Exception var2) {
            return null;
        }
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
