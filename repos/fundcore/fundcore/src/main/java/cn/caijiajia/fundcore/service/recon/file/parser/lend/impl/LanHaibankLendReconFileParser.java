package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.LANHAIBANK)
public class LanHaibankLendReconFileParser implements ILendReconFileParser {

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.info("LANHAIBANK蓝海银行放款对账文件解析-{}数据:{}", context.getReconType(), curLine);
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            if (StringUtils.isBlank(curLine) ||
            curLine.startsWith("H") ||
            curLine.startsWith("F")) {
                return Collections.emptyList();
            }
            //过滤掉非数据行
            if (curLine.startsWith("D")) {
                String[] resultList = curLine.split("\\|");
                TransResultStatus status = TransResultStatus.SUCCESS;
                LendReconInfo reconInfo = LendReconInfo.builder()
                        .reconType(context.getReconType())
                        .transStatus(status)
                        .transId(resultList[2])
                        .transAmt(new BigDecimal(resultList[5]).multiply(new BigDecimal(100)))
                        .transDate(getTransDate(resultList[4]))
                        .originData(curLine)
                        .build();
                jsonObjects.add(JSON.parseObject(JSON.toJSONString(reconInfo)));
            }
        } catch (Exception ex) {
            log.warn("LANHAIBANK蓝海银行放款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "LANHAIBANK蓝海银行放款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private String getTransDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            return DateUtil.format(DateUtil.parse(dateStr),"yyyy-MM-dd");
        }
        return null;
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
