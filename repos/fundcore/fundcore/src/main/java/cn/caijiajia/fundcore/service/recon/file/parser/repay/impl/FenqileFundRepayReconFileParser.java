package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 分期乐还款对账
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.FENQILEFUND)
public class FenqileFundRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));

            //还款状态
            String repayType = format.get(8);

            if ("P".equals(repayType)){
                // 借据号
                String transSerial = format.get(1);
                // 期次
                String stageNo = format.get(6);
                // 实还金额
                BigDecimal totalAmt = new BigDecimal(format.get(9));
                // 还款日期，yyyyMMdd
                String transDt = DateUtils.stringToString(format.get(19), DateStyle.YYYY_MM_DD, DateStyle.YYYYMMDD);

                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(transSerial)
                        .reconType(context.getReconType())
                        .stage(stageNo)
                        .transDate(transDt)
                        .totalAmount(totalAmt)
                        .transStatus(TransResultStatus.SUCCESS)
                        .originData(curLine)
                        // 实结本金
                        .actualRepaidPrincipal(defaultVal(format.get(10)))
                        // 服务费
                        .actualRepaidInterest(defaultVal(format.get(11)))
                        // 罚息
                        .actualRepaidPenalty(defaultVal(format.get(12)))
                        .build();

                // 计算总和
                param.setActualRepaidTotalAmount(IntegerMathUtil.add(param.getActualRepaidPrincipal(),param.getActualRepaidInterest(),param.getActualRepaidPenalty()));

                jsonObjects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            }

        } catch (Exception e) {
            log.warn(String.format("解析分期乐还款对账文件内容失败 内容=%s", curLine), e);
        }
        return jsonObjects;
    }

    private int defaultVal(String val) {
        return StringUtils.isEmpty(val) ? 0 : Integer.parseInt(val);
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
