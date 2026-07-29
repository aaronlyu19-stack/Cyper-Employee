package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_SPEC;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.MSFUND)
public class MsFundLendReconFileParser implements ILendReconFileParser {
    @Autowired
    private TransLogService transLogService;
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.info("msfund蒙商放款对账文件解析-{}数据:{}", context.getReconType(), curLine);
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            String[] resultList = curLine.split(SPLIT_SYMBOL_SPEC);
            TransResultStatus status = TransResultStatus.UNKNOWN;
            if ("1".equals(resultList[13])) {
                status = TransResultStatus.SUCCESS;
            }else{
                log.warn("msfund蒙商放款对账文件解析-异常,{}",curLine);
            }
            LendReconInfo reconInfo = LendReconInfo.builder()
                    .reconType(context.getReconType())
                    .transStatus(status)
                    .transId(resultList[6])
                    .transAmt(new BigDecimal(resultList[7]).multiply(new BigDecimal(100)))
                    .transDate(getTransDate(resultList[10]))
                    .originData(curLine)
                    .build();
            jsonObjects.add(JSON.parseObject(JSON.toJSONString(reconInfo)));
        } catch (Exception ex) {
            log.warn("msfund蒙商放款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "msfund蒙商放款对账放款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private String getTransDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            if(dateStr.length() == 8)
            {
                return dateStr.substring(0,4)+"-"+dateStr.substring(4,6)+"-"+dateStr.substring(6,8);
//                        DateUtils.stringToString(dateStr, DateStyle.YYYY_MM_DD);
            }
            return dateStr;
        }
        return null;
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
//        List<String> fileList = Splitter.on(SPLIT_SYMBOL_SPEC).splitToList(curLine);;
        String[] resultList = curLine.split(SPLIT_SYMBOL_SPEC);
        if(resultList.length < 7){
            log.warn("msfund蒙商放款对账文件isHeadOrTail-true,{}",curLine);
            return true;
        }
        return false;
    }
}
