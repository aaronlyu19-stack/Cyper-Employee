package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.bo.StageOrder;
import cn.caijiajia.fundrecon.service.database.IStageOrderAdapterService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 厦门国际还款对账
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.XMGJBANK)
public class XmgjbankRepayReconFileParser extends AbstractClearingRepayReconHandler {
    @Autowired
    private IStageOrderAdapterService stageOrderAdapterService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));

            // 借据号
            String transSerial = format.get(0);
            // 期次
            String stageNo = format.get(2);
            // 实还金额
            BigDecimal totalAmt = new BigDecimal(format.get(4));
            // 还款日期，yyyyMMdd
            String transDt = DateUtils.stringToString(format.get(3), DateStyle.YYYY_MM_DD, DateStyle.YYYYMMDD);
            RepayReconInfo param = RepayReconInfo.builder()
                    .transId(transSerial)
                    .reconType(context.getReconType())
                    .stage(stageNo)
                    .transDate(transDt)
                    .totalAmount(totalAmt)
                    .actualRepaidPrincipal(new BigDecimal(format.get(5)).intValue())
                    .actualRepaidInterest(StringUtils.isEmpty(format.get(6)) ? 0 : new BigDecimal(format.get(6)).intValue())
                    .transStatus(TransResultStatus.SUCCESS)
                    .originData(curLine)
                    .build();

            // "S"代表提前结清订单，需拆分为单个还款计划
            if ("S".equals(format.get(1))) {
                StageOrder stageOrder = stageOrderAdapterService.getStageOrderLoanReceiptNo(transSerial);
                String orderNo = stageOrder.getStageOrderNo();
                jsonObjects.addAll(splitRepayReconInfo(orderNo, param));
            // "N"代表正常还款
            } else if ("N".equals(format.get(1))){
                jsonObjects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            }
        } catch (Exception e) {
            log.warn(String.format("解析厦门国际还款对账文件内容失败 内容=%s", curLine), e);
        }
        log.info("厦门国际还款解析文件{}",jsonObjects.toString());
        return jsonObjects;
    }
}
