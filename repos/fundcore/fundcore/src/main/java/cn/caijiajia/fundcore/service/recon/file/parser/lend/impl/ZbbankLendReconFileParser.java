package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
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

/**
 * 众邦银行放款对账解析类
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.ZBBANK)
public class ZbbankLendReconFileParser implements ILendReconFileParser {

    private static final BigDecimal HUNDRED = new BigDecimal(100);

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            log.info("众邦银行放款对账行内容：{}", curLine);
            List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));

            //S:放款成功 F:放款失败 U:放款未知
            if (StringUtils.equals("00", format.get(6))){
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(ReconConstants.TRANS_ID, format.get(2));     //资方订单号
                jsonObject.put(ReconConstants.TRANS_DATE, DateUtils.stringToString(format.get(3), DateStyle.YYYY_MM_DD));   //放款成功时间
                jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(format.get(5)).multiply(HUNDRED));    //借款本金
                jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
                jsonObject.put(ReconConstants.RECON_TYPE, context.getReconType());
                jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
                return Lists.newArrayList(jsonObject);
            }
            return null;
        } catch (Exception ex) {
            log.warn("众邦银行放款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "众邦银行放款对账文件逐行解析发生异常");
        }
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
