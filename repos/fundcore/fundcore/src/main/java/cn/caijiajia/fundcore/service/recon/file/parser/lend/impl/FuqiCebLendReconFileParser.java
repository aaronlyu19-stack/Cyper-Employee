package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.fundrecon.utils.DateStyle;
import cn.caijiajia.fundrecon.utils.DateUtils;
import cn.caijiajia.fundrecon.utils.MoneyUtil;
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
 * 福琪光大放款对账文件解析
 *
 * @Author wangjingyuan
 * @Date 2020/8/20 11:16 上午
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.FUQICEB)
public class FuqiCebLendReconFileParser implements ILendReconFileParser {

    /**
     * 36511975000GJF001|+|36511975000GJF|+|GDBEWCPI000544201910306200000007|+|PBEW201944030000045094|+|刘玉丽|+|1|+|370724197912085161|+|20191030121834|+|10000.00|+|3417.54|+|12|+|20191030|+|20201030|+||+|7.5690000|+|1|+|50.0000000|+|0006|+|CJ0000282019103012101900633136|+|
     *
     * @param curLine
     * @param context
     * @return
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        try {
            List<String> format = Lists.newArrayList(Splitter.on("|+|").split(curLine));
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(ReconConstants.RECON_TYPE, context.getReconType());
            jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
            jsonObject.put(ReconConstants.TRANS_ID, format.get(0));
            jsonObject.put(ReconConstants.TRANS_AMT, MoneyUtil.yuan2Fen(new BigDecimal(format.get(8))));
            jsonObject.put(ReconConstants.TRANS_DATE, DateUtils.dateToString(DateUtils.stringToDate(format.get(7), DateStyle.YYYYMMDDHHMMSS), DateStyle.YYYYMMDD));
            jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
            return Lists.newArrayList(jsonObject);
        } catch (Exception e) {
            log.warn("解析福琪光大放款对账文件内容失败 内容={}", curLine, e);
        }
        return Lists.newArrayList();
    }
}
