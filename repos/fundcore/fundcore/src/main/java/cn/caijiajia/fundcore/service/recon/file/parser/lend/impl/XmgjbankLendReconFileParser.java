package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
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

/**
 * 福琪渤海放款对账文件解析
 *
 * @Author wangjingyuan
 * @Date 2020/9/10 1:39 下午
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.XMGJBANK)
public class XmgjbankLendReconFileParser implements ILendReconFileParser {

    /**
     * 文件格式：
     * 000004000000001031|12|2022-09-15|100000|100000| |S
     *
     * @param curLine
     * @param context
     * @return
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.RECON_TYPE, context.getReconType());
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
        jsonObject.put(ReconConstants.TRANS_ID, format.get(0));
        jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(format.get(3)));
        jsonObject.put(ReconConstants.TRANS_DATE, format.get(2));
        jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
        return Lists.newArrayList(jsonObject);
    }
}
