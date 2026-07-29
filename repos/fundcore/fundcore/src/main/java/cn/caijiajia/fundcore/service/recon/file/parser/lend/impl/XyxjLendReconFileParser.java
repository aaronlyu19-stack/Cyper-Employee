package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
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
 * 兴业消金放款对账
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.XYXJ, supportBanks = {BankEnum.XYXJ})
public class XyxjLendReconFileParser implements ILendReconFileParser {

    private static final String SUCCESS = "01";
    /**
     * 220318012081150104TDP0V9VBB4^?00030115202203180000000000000088^?1000.00^?20220405000000^?24^?J22031801208115000GBAMMSYGKXS^?01^?0.00
     * 以^?分割
     * 进件申请编号^?第三方申请编号^?放款金额^?放款日期^?期数^?借据编号^?资金交易状态^?贴息金额
     * @param fileStr
     * @param context
     * @return
     */
    @Override
    public List<JSONObject> parse(String fileStr, ReconContext context) {
        log.info("兴业消金放款对账内容, file_str:{}", fileStr);
        List<String> format = Lists.newArrayList(Splitter.on("^?").split(fileStr));
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.RECON_TYPE, context.getReconType());
        jsonObject.put(ReconConstants.TRANS_STATUS, SUCCESS.equals(format.get(6)) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED);
        jsonObject.put(ReconConstants.TRANS_ID, format.get(5));
        jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(format.get(2)).multiply(new BigDecimal(100)));
        jsonObject.put(ReconConstants.TRANS_DATE, format.get(3));
        jsonObject.put(ReconConstants.ORIGIN_DATA, format);
        return Lists.newArrayList(jsonObject);
    }

}
