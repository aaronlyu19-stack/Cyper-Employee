package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

@Slf4j
@Service(value = "sdictktrustRepayAnalysisService")
public class SdictktrustRepayAnalysisService implements IAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 国投还款对账文件进行解析
     *
     * @param fileStr
     * @param type
     * @return
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    Map<String, String> map = JSON.parseObject(str, Map.class);
                    StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(map.get("outOrderNo"));
                    if(stageOrder == null) {
                        log.info("国投还款对账无此借款订单,订单号：{}",map.get("outOrderNo"));
                        continue;
                    }
                    RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                            .transStatus(TransResultStatus.SUCCESS)
                            .transId(stageOrder.getLoanReceiptNo())
                            .reconType(ReconType.REPAY.toString())
                            .transAmt(new BigDecimal(map.get("repaymentAmount")).multiply(BigDecimal.valueOf(100)))
                            .actualRepaidPrincipal(MoneyUtil.yuan2Fen(map.get("actualCapital")))
                            .actualRepaidInterest(MoneyUtil.yuan2Fen(map.get("actualInterest")))
                            .actualRepaidPenalty(MoneyUtil.yuan2Fen(map.get("actualDefaultInterest")))
                            .actualRepaidFee(MoneyUtil.yuan2Fen(map.get("serviceCharge")))
                            .actualRepaidBreachEarlySettle(MoneyUtil.yuan2Fen(map.get("actualPenalty")))
                            .reduAmount(IntegerMathUtil.add(MoneyUtil.yuan2Fen(map.get("interestFree"))
                                    ,MoneyUtil.yuan2Fen(map.get("defaultInterestFree"))
                                    ,MoneyUtil.yuan2Fen(map.get("penaltyFree"))
                                    ,MoneyUtil.yuan2Fen(map.get("serviceChargeFree"))))
                            .totalAmount(new BigDecimal(map.get("repaymentAmount")).multiply(BigDecimal.valueOf(100)))
                            .transDate(map.get("debitDate"))
                            .stage(map.get("term"))
                            .repayNo(map.get("bankFlow"))
                            .originData(str)
                            .build();
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("国投还款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
