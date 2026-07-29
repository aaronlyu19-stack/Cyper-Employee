package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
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
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.JRFUND)
public class JrFundLendReconFileParser implements ILendReconFileParser {
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService orderService;
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        log.info("jrfund极融放款对账文件解析-{}数据:{}", context.getReconType(), curLine);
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
            if(Strings.isNullOrEmpty(resultList[1])){
                log.info("jrfund极融放款对账文件,还呗授信，极融借款订单,{}",curLine);
                TransLog transLog =new TransLog();
                transLog.setTransSerial(UUID.randomUUID().toString());
                transLog.setBank(BankEnum.JRFUND.toString());
                transLog.setBizSerial(resultList[0]);
                transLog.setAmount(new BigDecimal(resultList[5]!=null?resultList[5]:"0").intValue());
                transLog.setResult(StatusEnum.NOT_EXIST.name());
                transLog.setMessage("还呗授信，极融借款订单信息");
                transLog.setTransType(TransCodeEnum.OFFLINE_LEND_BY_FUND.name());
                transLog.setSubTransType(TransCodeEnum.LEND_APPLY_FIRST.name());
                if(Strings.isNullOrEmpty(resultList[3])){
                    transLog.setMerchDate(DateUtils.stringToDate(resultList[3], DateStyle.YYYY_MM_DD));
                }
                transLogService.insertTransLog(transLog);
                return jsonObjects;
            }
            // 设置订单首复借标识
            setFirstLoanForStageOrder(curLine, resultList[1], resultList[8]);
            LendReconInfo reconInfo = LendReconInfo.builder()
                    .reconType(context.getReconType())
                    .transStatus(status)
                    .transId(resultList[1])
                    .transAmt(new BigDecimal(resultList[5]))
                    .transDate(getTransDate(resultList[3]))
                    .originData(curLine)
                    .build();
            jsonObjects.add(JSON.parseObject(JSON.toJSONString(reconInfo)));
        } catch (Exception ex) {
            log.warn("JRFUND极融对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "JRFUND极融放款对账文件逐行解析发生异常");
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
        List<String> fileList = Splitter.on("|").splitToList(curLine);;
        if(StringUtils.isBlank(fileList.get(0))
                || fileList.get(0).length() != fileList.get(0).getBytes(StandardCharsets.UTF_8).length){
            log.warn("JrFundLendReconFileParser极融放款对账文件isHeadOrTail-true,{}",curLine);
            return true;
        }
        return false;
    }

    private void setFirstLoanForStageOrder(String curLine,
                                           String loanReceiptNo,
                                           String isFirstLoan) {
        if (StringUtils.isBlank(loanReceiptNo)) {
            log.warn("JrFundLendReconFileParser极融放款对账文件setFirstLoanForStageOrder-借据号为空,{}",curLine);
            return;
        }
        StageOrder stageOrder = orderService.getStageOrderByLoanReceiptNo(loanReceiptNo);
        if (Objects.isNull(stageOrder)) {
            log.warn("JrFundLendReconFileParser极融放款对账文件setFirstLoanForStageOrder-未查询到订单,{}",curLine);
            return;
        }
        isFirstLoan = transferFirstLoan(isFirstLoan);
        if (StringUtils.isBlank(isFirstLoan)) {
            log.warn("JrFundLendReconFileParser极融放款对账文件setFirstLoanForStageOrder-首复借标识为空,{}",curLine);
            return;
        }
        StageOrder updateOrder = new StageOrder();
        updateOrder.setId(stageOrder.getId());
        updateOrder.setFirstLoanTag(isFirstLoan);
        orderService.updateByPrimaryKeySelective(updateOrder);
    }

    private String transferFirstLoan(String isFirstLoan) {
        // 资方枚举：1:首借 2:复借
        // 数禾枚举：0:首借 1:复借
        switch (isFirstLoan) {
            case "1":
                return "0";
            case "2":
                return "1";
            default:
                return null;
        }
    }
}
