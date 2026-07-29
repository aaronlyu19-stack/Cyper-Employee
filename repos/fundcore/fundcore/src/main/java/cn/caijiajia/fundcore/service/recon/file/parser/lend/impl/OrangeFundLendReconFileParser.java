package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.ORANGEFUND)
public class OrangeFundLendReconFileParser implements ILendReconFileParser {

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.info("orangefund桔子分期放款对账文件解析-{}数据:{}", context.getReconType(), curLine);
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            String[] resultList = curLine.split("\\|");
            TransResultStatus status = TransResultStatus.UNKNOWN;
            if ("S".equals(resultList[7])) {
                status = TransResultStatus.SUCCESS;
            } else if ("F".equals(resultList[7])) {
                status = TransResultStatus.FAILED;
            }
            LendReconInfo reconInfo = LendReconInfo.builder()
                    .reconType(context.getReconType())
                    .transStatus(status)
                    .transId(resultList[0])
                    .transAmt(new BigDecimal(resultList[4]))
                    .transDate(getTransDate(resultList[2]))
                    .originData(curLine)
                    .build();
            jsonObjects.add(JSON.parseObject(JSON.toJSONString(reconInfo)));
        } catch (Exception ex) {
            log.warn("orangefund桔子分期放款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "orangefund桔子分期放款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private String getTransDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            return dateStr;
//            return DateUtils.stringToString(dateStr, DateStyle.YYYY_MM_DD);
        }
        return null;
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
