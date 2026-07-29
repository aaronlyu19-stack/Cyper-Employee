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
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.DXALBANK)
public class DxalbankLendReconFileParser implements ILendReconFileParser {

    @Autowired
    private StageOrderService stageOrderService;

    private static final HashSet<String> orderSet = new HashSet<>();

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.info("DXALBANK大兴安岭银行放款对账文件解析-{}数据:{}", context.getReconType(), curLine);
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            //第一行是表头，过滤掉
            if (curLine.contains("rowNo")){
                return Collections.emptyList();
            }
            String[] resultList = curLine.split("\\,");
            TransResultStatus status = TransResultStatus.SUCCESS;

            String transSerial = resultList[3].replace("'","").trim();
            if (!orderSet.add(transSerial)) {
                return Collections.emptyList();
            }
            StageOrder order = stageOrderService.getStageOrderByTransSerial(transSerial);
            if (Objects.isNull(order)){
                LendReconInfo reconInfo = LendReconInfo.builder()
                        .reconType(context.getReconType())
                        .transStatus(status)
                        .transId(transSerial)
                        .transAmt(new BigDecimal(resultList[6]))
                        .transDate(getTransDate(resultList[9]))
                        .originData(curLine)
                        .build();
                jsonObjects.add(JSON.parseObject(JSON.toJSONString(reconInfo)));
            }else {
                LendReconInfo reconInfo = LendReconInfo.builder()
                        .reconType(context.getReconType())
                        .transStatus(status)
                        .transId(order.getLoanReceiptNo())
                        .transAmt(new BigDecimal(resultList[6]).multiply(new BigDecimal(100)))
                        .transDate(getTransDate(resultList[9]))
                        .originData(curLine)
                        .build();
                jsonObjects.add(JSON.parseObject(JSON.toJSONString(reconInfo)));
            }
        } catch (Exception ex) {
            log.warn("DXALBANK大兴安岭银行对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "DXALBANK大兴安岭银行放款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private String getTransDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            return dateStr;
        }
        return null;
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
