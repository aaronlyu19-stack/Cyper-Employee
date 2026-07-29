package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.fundrecon.utils.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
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
@SupportBankRecon(value = BankEnum.FUQICBHB)
public class FuqiCbhbLendReconFileParser implements ILendReconFileParser {

    /**
     * 文件格式：
     * NLP23|4003195348|20191226|1000.00|CJ0000282019091215103000351245|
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
        jsonObject.put(ReconConstants.TRANS_ID, format.get(1));
        jsonObject.put(ReconConstants.TRANS_AMT, MoneyUtil.yuan2Fen(new BigDecimal(format.get(3))));
        jsonObject.put(ReconConstants.TRANS_DATE, DateTime.parse(format.get(2), DateTimeFormat.forPattern("yyyyMMdd")).toString("yyyy-MM-dd"));
        jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
        return Lists.newArrayList(jsonObject);
    }
}
