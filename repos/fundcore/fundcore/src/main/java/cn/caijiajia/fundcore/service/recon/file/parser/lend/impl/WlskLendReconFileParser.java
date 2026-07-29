package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.fundcore.util.RegexUtil;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author MJC
 * @create 2021/10/22
 * @desc 我来数科放款对账
 **/
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.WLSKFUND)
public class WlskLendReconFileParser implements ILendReconFileParser {


    /**
     * 借款流水号|借款期数|借款成功时间|应还金额|应还本金|应还利息|放款状态
     * @param curLine
     * @param context
     * @return
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));

        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.RECON_TYPE, context.getReconType());
        jsonObject.put(ReconConstants.TRANS_STATUS, transferTransStatus(format.get(6)));
        jsonObject.put(ReconConstants.TRANS_ID, format.get(0));
        jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(format.get(4)));
        jsonObject.put(ReconConstants.TRANS_DATE, format.get(2));
        jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
        return Lists.newArrayList(jsonObject);
    }

    private TransResultStatus transferTransStatus(String loanStatus) {
        switch (loanStatus) {
            case "S":
                return TransResultStatus.SUCCESS;
            case "F":
                return TransResultStatus.FAILED;
            default:
                return TransResultStatus.UNKNOWN;
        }
    }

    /**
     * 判断是否为头部或尾部
     *
     * @param curLine
     * @return
     */
    @Override
    public boolean isHeadOrTail(String curLine) {
        List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));
        if (format.size() > 0 && RegexUtil.isContainChinese(format.get(0))){
            return true;
        }
        return false;
    }
}
