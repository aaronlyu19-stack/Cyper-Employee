package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.database.IStageOrderAdapterService;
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
import java.util.List;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.CREDITFLY)
public class CreditFlyRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    @Autowired
    private IStageOrderAdapterService stageOrderAdapterService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.warn("creditfly信用飞还款对账文件解析-{}数据:{}", context.getReconType(), curLine);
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
                    .actualRepaidFee(new BigDecimal(resultList[9]).intValue())
                    .originData(curLine)
                    .build();
            jsonObjects.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
        } catch (Exception ex) {
            log.warn("creditfly信用飞还款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "creditfly信用飞还款对账文件逐行解析发生异常");
        }
        return jsonObjects;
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
