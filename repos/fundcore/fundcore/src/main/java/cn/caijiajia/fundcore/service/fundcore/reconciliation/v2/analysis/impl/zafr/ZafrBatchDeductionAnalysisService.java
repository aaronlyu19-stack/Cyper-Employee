package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.zafr;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Service
@Slf4j
public class ZafrBatchDeductionAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.warn("[众安分润]批扣对账文件解析-{}数据:{}", type, fileStr);
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            String transDate = null;
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {

                    String[] resultList = str.split(",");
                    if (!"4".equals(resultList[5])) {
                        log.info("[众安分润]已忽略资方还款失败记录: {}", str);
                        continue;
                    }

                    TransResultStatus status = TransResultStatus.SUCCESS;

                    if (StringUtils.isNotEmpty(resultList[4])) {
                        transDate = resultList[4];
                    } else {
                        transDate = DateUtils.dateToString(DateTime.now().plusDays(1).withTimeAtStartOfDay().toDate(), DateStyle.YYYY_MM_DD.getValue());
                    }

                    Integer relPrincipal = resultList[20] == null ? 0 : new BigDecimal(resultList[20]).multiply(BigDecimal.valueOf(100)).intValue();
                    Integer relInterest = resultList[21] == null ? 0 : new BigDecimal(resultList[21]).multiply(BigDecimal.valueOf(100)).intValue();
                    Integer relCharge = resultList[22] == null ? 0 : new BigDecimal(resultList[22]).multiply(BigDecimal.valueOf(100)).intValue();
                    Integer relRepaidPenalty = resultList[23] == null ? 0 : new BigDecimal(resultList[23]).multiply(BigDecimal.valueOf(100)).intValue();
                    Integer relRepaidBreachOverdue = resultList[24] == null ? 0 : new BigDecimal(resultList[24]).multiply(BigDecimal.valueOf(100)).intValue();
                    Integer relBreachEarlySettle = resultList[25] == null ? 0 : new BigDecimal(resultList[25]).multiply(BigDecimal.valueOf(100)).intValue();
                    Integer relTotalAmt = relPrincipal + relInterest + relCharge + relRepaidPenalty + relRepaidBreachOverdue + relBreachEarlySettle;
                    //还款流水号
                    String repayNo = resultList[0];
                    RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                            .transStatus(status)
                            .transId(resultList[1])
                            .repayNo(repayNo)
                            .reconType(ReconType.REPAY.toString())
                            .transDate(transDate)
                            .originData(str)
                            .stage(resultList[9])
                            .transAmt(new BigDecimal(relTotalAmt))
                            .actualRepaidPrincipal(relPrincipal)
                            .actualRepaidInterest(relInterest)
                            .actualRepaidCharge(relCharge)
                            .actualRepaidPenalty(relRepaidPenalty)
                            .actualRepaidBreachEarlySettle(relBreachEarlySettle)
                            .actualRepaidBreachOverdue(relRepaidBreachOverdue)
                            .build();
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
                }
            }

            return list;
        } catch (Exception e) {
            log.warn("[众安分润]批扣对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
