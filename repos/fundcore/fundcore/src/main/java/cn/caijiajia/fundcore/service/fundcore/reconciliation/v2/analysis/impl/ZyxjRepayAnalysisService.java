package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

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

@Slf4j
@Service(value = "zyxjRepayAnalysisService")
public class ZyxjRepayAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            int lineCount = 0;
            String transDate = null;
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    /**
                     * 第一行是统计信息，过滤掉
                     */
                    if (lineCount == 0) {
                        JSONObject headJson = JSONObject.parseObject(str);
                        if (StringUtils.isNotEmpty(headJson.getString("sum_date"))) {
                            transDate = headJson.getString("sum_date");
                        } else {
                            transDate = DateUtils.dateToString(DateTime.now().plusDays(1).withTimeAtStartOfDay().toDate(), DateStyle.YYYY_MM_DD.getValue());
                        }
                        lineCount++;
                        continue;
                    }

                    JSONObject jsonObj = JSONObject.parseObject(str);
                    if (StringUtils.isEmpty(jsonObj.getString("paym_mode"))) {
                        log.info("中原消金还款对账资方不存在数据：{}", jsonObj.toJSONString());
                        continue;
                    }
                    TransResultStatus status = TransResultStatus.UNKNOWN;
                    if (!"0".equals(jsonObj.getString("actual_deduction"))) {
                        status = TransResultStatus.SUCCESS;
                    } else {
                        status = TransResultStatus.FAILED;
                    }

                    RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                            .transStatus(status)
                            .transId(jsonObj.getString("loan_no"))
                            .reconType(jsonObj.getString("paym_mode").toString().equals("5") ? ReconType.MARGIN.toString() : ReconType.REPAY.toString())
                            .transAmt(new BigDecimal(jsonObj.getString("actual_deduction")).multiply(BigDecimal.valueOf(100)))
                            .transDate(transDate)
                            .stage(jsonObj.getString("ps_perd_no"))
                            .originData(str)
                            .build();
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("还款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}