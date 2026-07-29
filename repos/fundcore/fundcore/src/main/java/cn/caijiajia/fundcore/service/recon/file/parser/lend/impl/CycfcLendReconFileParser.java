package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.CYCFC)
public class CycfcLendReconFileParser implements ILendReconFileParser {
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        try {
            log.info("长银放款文件解析：curLine{}", curLine);
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            List<String> format = Arrays.asList(curLine.split(","));

            JSONObject jsonObject = new JSONObject();
            jsonObject.put(ReconConstants.TRANS_ID, format.get(5)); //资方订单号
            jsonObject.put(ReconConstants.TRANS_DATE, format.get(9));
            jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(format.get(6)).multiply(new BigDecimal(100)).intValue()); //订单金额
            jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
            jsonObject.put(ReconConstants.RECON_TYPE, context.getReconType());
            jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
            return Lists.newArrayList(jsonObject);
        } catch (Exception ex) {
            log.warn("长银对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "长银放款对账文件逐行解析发生异常");
        }
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        if (StringUtils.isNotEmpty(curLine) && curLine.contains("out_appl_seq")) {
            return true;
        }
        return false;
    }
}
