package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.fundrecon.utils.DateStyle;
import cn.caijiajia.fundrecon.utils.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.Factory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.*;
import static cn.caijiajia.fundrecon.constant.ReconConstant.RECON_TYPE;

/**
 * 福琪华夏对账字段解析
 *
 * @Author wangjingyuan
 * @Date 2020/9/16 10:32 上午
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.FUQIHXB)
public class FuqiHxbLendReconFileParser implements ILendReconFileParser {

    /**
     * 解析字符串
     *
     * @param curLine
     * @param context
     * @return
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<JSONObject> jsonObjects = Lists.newArrayList();
        List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));
        if ("D".equals(format.get(0))) {
            JSONObject jsonObject = new JSONObject();
            Factory factory = () -> {
                switch (format.get(10)) {
                    case "S":
                        return TransResultStatus.SUCCESS;
                    case "E":
                        return TransResultStatus.FAILED;
                    default:
                        return TransResultStatus.UNKNOWN;
                }
            };
            jsonObject.put(RECON_TYPE, context.getReconType());
            jsonObject.put(TRANS_STATUS, factory.create());
            jsonObject.put(TRANS_ID, format.get(3));
            jsonObject.put(TRANS_AMT, new BigDecimal(format.get(6)).multiply(BigDecimal.valueOf(100)));
            String transDate = DateUtils.dateToString(DateUtils.stringToDate(format.get(5), DateStyle.YYYYMMDDHHMMSS), DateStyle.YYYYMMDD);
            jsonObject.put(TRANS_DATE, transDate);
            jsonObject.put(ORIGIN_DATA, curLine);
            jsonObjects.add(jsonObject);
        }
        return jsonObjects;
    }

    /**
     * 是否报文头或尾
     *
     * @param curLine
     * @return
     */
    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
