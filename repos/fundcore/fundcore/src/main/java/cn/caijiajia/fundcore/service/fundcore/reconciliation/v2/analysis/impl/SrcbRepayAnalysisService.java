package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Slf4j
@Service(value = "srcbankRepayAnalysisService")
public class SrcbRepayAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    log.info("上海农商还款对账：{}", str);
                    String[] results = str.split("\\|");
                    if (!results[2].equals("03")) {
                        TransResultStatus status = TransResultStatus.UNKNOWN;
                        if ("00".equals(results[9])) {
                            status = TransResultStatus.SUCCESS;
                        } else if ("01".equals(results[9])) {
                            status = TransResultStatus.FAILED;
                            continue;
                        }

                        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                            .transStatus(status)
                            // 放款请求流水号
                            .transId(results[0])
                            .reconType(ReconType.REPAY.toString())
                            .transAmt(new BigDecimal(IntegerMathUtil
                                .add(str2Int(results[13]), str2Int(results[14]),
                                    str2Int(results[15]))))
                            .actualRepaidPrincipal(str2Int(results[13]))
                            .actualRepaidInterest(str2Int(results[14]))
                            .actualRepaidPenalty(str2Int(results[15]))
                            .transDate(results[11])
                            .stage(results[3])
                            .repayNo(results[4])
                            .originData(str)
                            .build();
                        list.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
                    }
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("上海农商还款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    private Integer str2Int(String val) {
        if(StringUtils.isEmpty(val)) {
            return null;
        }
        return new BigDecimal(val).multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_HALF_UP).intValue();
    }
}
