package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.XYFUND)
public class XyFundLendReconFileParser implements ILendReconFileParser {
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.info("XYFUND放款对账文件解析-{}数据:{}", context.getReconType(), curLine);
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            String[] resultList = curLine.split("\\|");
            TransResultStatus status = TransResultStatus.UNKNOWN;
            if ("S".equals(resultList[9])) {
                status = TransResultStatus.SUCCESS;
            } else if ("F".equals(resultList[9])) {
                status = TransResultStatus.FAILED;
            }
            if(Strings.isNullOrEmpty(resultList[0])){
                log.info("xyfund放款对账文件,还呗授信，资方app借款订单,{}",curLine);
                TransLog transLog =new TransLog();
                transLog.setTransSerial(UUID.randomUUID().toString());
                transLog.setBank(BankEnum.XYFUND.toString());
                transLog.setBizSerial(resultList[1]);
                transLog.setAmount(new BigDecimal(resultList[5]!=null?resultList[5]:"0").intValue());
                transLog.setResult(StatusEnum.NOT_EXIST.name());
                transLog.setMessage("还呗授信，小赢借款订单信息");
                transLog.setTransType(TransCodeEnum.OFFLINE_LEND_BY_FUND.name());
                transLog.setSubTransType("0".equals(resultList[10]) ? TransCodeEnum.LEND_APPLY_FIRST.name() : TransCodeEnum.LEND_APPLY_AGAIN.name());
                if(Strings.isNullOrEmpty(resultList[3])){
                    transLog.setMerchDate(DateUtils.stringToDate(resultList[3], DateStyle.YYYY_MM_DD));
                }
                transLogService.insertTransLog(transLog);
                return jsonObjects;
            }
            StageOrder stageOrder = stageOrderService.getStageOrderByTransSerial(resultList[0]);
            if(stageOrder == null){
                log.warn("XYFUND放款对账文件解析异常,{}",resultList[0]);
            }
            if(resultList[10] != null && stageOrder != null){
                StageOrder stageOrder1 = new StageOrder();
                stageOrder1.setFirstLoanTag(resultList[10]);
                stageOrderService.updateOrderByBizSerial(stageOrder1,stageOrder.getBizSerial());
            }
            LendReconInfo reconInfo = LendReconInfo.builder()
                    .reconType(context.getReconType())
                    .transStatus(status)
                    .transId(resultList[1])
                    .transAmt(new BigDecimal(resultList[5]))
                    .transDate(getTransDate(resultList[3]))
                    .originData(curLine)
                    .build();
            jsonObjects.add(JSON.parseObject(JSON.toJSONString(reconInfo)));
        } catch (Exception ex) {
            log.warn("XYFUND放款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "xXYFUND放款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private String getTransDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            return dateStr;
        }
        return null;
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
