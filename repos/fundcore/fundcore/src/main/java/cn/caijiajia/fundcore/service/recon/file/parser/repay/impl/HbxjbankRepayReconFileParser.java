package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.HBXJBANK)
public class HbxjbankRepayReconFileParser extends AbstractRepayResultAnalysisService implements IRepayReconFileParser {

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));

            if (StringUtils.equals("S", format.get(14))){
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(format.get(0))
                        .stage(format.get(3))
                        .transDate(format.get(4))
                        .totalAmount(new BigDecimal(format.get(5)))
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(curLine)
                        .reconType(context.getReconType())
                        .build();
                jsonObjects.add(JSON.parseObject(JSON.toJSONString(param)));
            }
        } catch (Exception ex) {
            log.warn("湖北消金还款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "湖北消金还款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
