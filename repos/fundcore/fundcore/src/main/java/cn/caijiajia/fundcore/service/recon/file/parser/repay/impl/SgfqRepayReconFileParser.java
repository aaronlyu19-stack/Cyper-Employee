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
@SupportBankRecon(value = BankEnum.SGFQ)
public class SgfqRepayReconFileParser extends AbstractRepayResultAnalysisService implements IRepayReconFileParser {

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));

            if (StringUtils.equals("S", format.get(16))){
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(format.get(0))
                        .stage(format.get(5))
                        .transDate(format.get(6))
                        .totalAmount(new BigDecimal(format.get(7)))            //实际还款总金额
                        .actualRepaidPrincipal(Integer.valueOf(format.get(8))) //实还本金
                        .actualRepaidInterest(Integer.valueOf(format.get(9)))  // 实还利息
                        .actualRepaidFee(defaultVal(format.get(10)))      // 实结手续费
                        .actualRepaidPenalty(defaultVal(format.get(13)))
                        .reconType(context.getReconType())
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(curLine)
                        .build();
                jsonObjects.add(JSON.parseObject(JSON.toJSONString(param)));
            }
        } catch (Exception ex) {
            log.warn("时光分期还款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "时光分期还款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private int defaultVal(String val) {
        return StringUtils.isEmpty(val) ? 0 : Integer.parseInt(val);
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
