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

/**
 * 拍拍贷放款对账文件逐行解析
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.SMYFUND)
public class StandardLightFundLendReconFileParser implements ILendReconFileParser {

    /**
     * 文件格式：
     * loanNo|term|bizDate|amount|principle|interest|loanStatus
     * loanNo       资方订单号
     * term         借款期数
     * bizDate      借款成功时间
     * amount       应还金额    单位/分，应还本金与应还总利息之和
     * principle    应还本金    单位/分，借款本金
     * interest     应还利息    单位/分，还款计划总利息之和
     * loanStatus   放款状态    S:放款成功 F:放款失败 U:放款未知
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            List<String> format = Arrays.asList(curLine.split("\\|"));
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(ReconConstants.TRANS_ID, format.get(0)); //资方订单号
            jsonObject.put(ReconConstants.TRANS_DATE, format.get(2));
            jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(format.get(4)));
            jsonObject.put(ReconConstants.TRANS_STATUS, convertStatus(format.get(6)));
            jsonObject.put(ReconConstants.RECON_TYPE, context.getReconType());
            jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
            return Lists.newArrayList(jsonObject);
        } catch (Exception ex) {
            log.warn("{}放款对账文件逐行解析发生异常，curLine=[{}]", context.getBank(), curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, context.getBank() + "放款对账文件逐行解析发生异常");
        }
    }

    private TransResultStatus convertStatus(String loanStatus) {
        if (StringUtils.equals("S", loanStatus)) {
            return TransResultStatus.SUCCESS;
        }
        if (StringUtils.equals("F", loanStatus)) {
            return TransResultStatus.FAILED;
        }
        return TransResultStatus.UNKNOWN;
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
