package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.bo.StageOrder;
import cn.caijiajia.fundrecon.service.database.IStageOrderAdapterService;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 福琪光大还款对账
 *
 * @Author wangjingyuan
 * @Date 2020/9/1 10:21 上午
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.FUQICEB)
public class FuqiCebRepayReconFileParser extends AbstractRepayResultAnalysisService implements IRepayReconFileParser {

    @Autowired
    private IStageOrderAdapterService stageOrderAdapterService;

    /**
     * 解析还款对账结果
     *
     * @param curLine
     * @param context
     * @return
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            List<String> format = Lists.newArrayList(Splitter.on("|+|").split(curLine));

            // 业务号
            String transSerial = format.get(1);
            // 期次
            String stageNo = format.get(3);
            // 实还金额 = 本金 + 利息及罚息
            BigDecimal totalAmt = new BigDecimal(format.get(6)).add(new BigDecimal(format.get(7))).multiply(new BigDecimal("100"));
            // 还款日期，yyyyMMdd
            String transDt = format.get(2);
            RepayReconInfo param = RepayReconInfo.builder()
                    .transId(transSerial)
                    .reconType(context.getReconType())
                    .stage(stageNo)
                    .transDate(transDt)
                    .totalAmount(totalAmt)
                    .transStatus(TransResultStatus.SUCCESS)
                    .originData(curLine)
                    .build();
            // "0"代表提前结清订单，需拆分为单个还款计划
            if ("0".equals(format.get(3))) {
                StageOrder stageOrder = stageOrderAdapterService.getStageOrderLoanReceiptNo(transSerial);
                String orderNo = stageOrder.getStageOrderNo();
                jsonObjects.addAll(splitRepayReconInfo(orderNo, param));
            } else {
                jsonObjects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            }
        } catch (Exception e) {
            log.warn(String.format("解析福琪-光大对账文件内容失败 内容=%s", curLine), e);
        }
        return jsonObjects;
    }
}
