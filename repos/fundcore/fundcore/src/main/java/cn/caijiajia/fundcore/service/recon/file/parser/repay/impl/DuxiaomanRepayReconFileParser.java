package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.service.database.IStageOrderAdapterService;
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
import java.util.Objects;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.DUXIAOMAN)
public class DuxiaomanRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    @Autowired
    private IStageOrderAdapterService stageOrderAdapterService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));

            RepayReconInfo param = RepayReconInfo.builder()
                    .transId(format.get(2))
                    .stage(format.get(6))
                    .transDate(DateUtils.stringToString(format.get(5), DateStyle.YYYY_MM_DD_HH_MM_SS, DateStyle.YYYYMMDD))
                    .totalAmount(new BigDecimal(format.get(7)).multiply(new BigDecimal(100)))
                    .transStatus(TransResultStatus.SUCCESS)
                    .originData(curLine)
                    .reconType(context.getReconType())
                    .actualRepaidPrincipal(getValue(format.get(8))) //实还本金
                    .actualRepaidInterest(getValue(format.get(9))) //实还利息
                    .actualRepaidPenalty(getValue(format.get(10))) //实结罚息
                    .reduAmount(getValue(format.get(14))) //减免金额 度小满文档未提供减免金额
//                    .actualRepaidTotalAmount(getValue(format.get(7))) //实还总金额
                    .build();

            jsonObjects.add(JSON.parseObject(JSON.toJSONString(param)));

        } catch (Exception ex) {
            log.warn("度小满还款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "度小满还款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private int getValue(String val) {
        return new BigDecimal(val).multiply(new BigDecimal(100)).intValue();
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
