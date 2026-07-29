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
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.SNBANK)
public class SnbankLendReconFileParser implements ILendReconFileParser {

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));

            if (StringUtils.equals("0", format.get(5))){
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(ReconConstants.TRANS_ID, format.get(0)); //资方订单号
                jsonObject.put(ReconConstants.TRANS_DATE, format.get(2));
                jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(format.get(3)).multiply(new BigDecimal(100)));
                jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
                jsonObject.put(ReconConstants.RECON_TYPE, context.getReconType());
                jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
                return Lists.newArrayList(jsonObject);
            }
            return null;
        } catch (Exception ex) {
            log.warn("苏宁银行对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "苏宁银行放款对账文件逐行解析发生异常");
        }
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));
        if (format.size() == 2){
            return true;
        }
        return false;
    }
}
