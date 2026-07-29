package cn.caijiajia.fundcore.service.recon.file.parser.deduct.impl;


import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.ReconKeyConstant;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.deduct.IDeductReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 扣款流水对账文件解析
 *
 * @Author wangjingyuan
 * @Date 2020/8/24 10:57 上午
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.FUQICEB, supportBanks = BankEnum.FUQICBHB)
public class FuqiDeductReconFileParser implements IDeductReconFileParser {

    /**
     * 扣款流水对账
     *
     * @param curLine 文件内容
     * @param context 对账上下文
     * @return 解析结果
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));
        // 合作方流水号，对应trans_log中的serial_no
        String transSerial = format.get(0);
        // 还款金额
        BigDecimal totalAmt = new BigDecimal(format.get(3)).multiply(new BigDecimal("100"));
        TransResultStatus transStatus = "00".equalsIgnoreCase(format.get(8)) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED;
        // 还款日期，yyyyMMdd
        String transDt = format.get(3);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconKeyConstant.TRANS_ID, transSerial);
        jsonObject.put(ReconKeyConstant.RECON_TYPE, context.getReconType());
        jsonObject.put(ReconKeyConstant.TRANS_DATE, transDt);
        jsonObject.put(ReconKeyConstant.TOTAL_AMOUNT, totalAmt);
        jsonObject.put(ReconKeyConstant.TRANS_STATUS, transStatus);
        jsonObject.put(ReconKeyConstant.ORIGIN_DATA, curLine);
        return Lists.newArrayList(jsonObject);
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
        if (format.size() == 2) {
            return true;
        }
        return false;
    }
}
