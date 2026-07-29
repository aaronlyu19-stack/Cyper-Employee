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
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 分期乐放款对账
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.FENQILEFUND)
public class FenqileFundLendReconFileParser implements ILendReconFileParser {

    /**
     * 文件格式：
     * 1|O20210422001430|B2021042200143016871234|3|100000|2400|2400|22|2021-05-22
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
        jsonObject.put(ReconConstants.TRANS_ID, format.get(1)); // 资方订单号
        jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(format.get(4)));
        jsonObject.put(ReconConstants.TRANS_DATE, format.get(8));
        jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
        return Lists.newArrayList(jsonObject);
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
