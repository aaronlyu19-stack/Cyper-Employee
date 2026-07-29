package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Created by huangshimin on 2019-07-17.
 */
@Slf4j
@Service(value = "citiccfcLoanAnalysisService")
public class CiticcfcLendAnalysisService implements IAnalysisService {

    /**
     * 对中信对账文件进行解析
     *
     * @param fileStr
     * @param type
     * @return
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            int lineCount = 0;
            String transDt = "";
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    String[] context;
                    /**
                     * 第一行是统计信息，过滤掉
                     */
                    if (lineCount == 0) {
                        context = str.split("\\|");
                        transDt = DateUtils.stringToString(context[1], DateStyle.YYYY_MM_DD);
                        lineCount++;
                        continue;
                    }

                    context = str.split("\\|");
                    TransResultStatus status = TransResultStatus.UNKNOWN;
                    if ("200".equals(context[7])) {
                        status = TransResultStatus.SUCCESS;
                    } else if ("300".equals(context[7])) {
                        status = TransResultStatus.FAILED;
                    }
                    LendReconInfo reconInfo = LendReconInfo.builder()
                            .reconType(ReconType.LOAN.toString())
                            .transStatus(status)
                            .transId(context[4])
                            .transAmt(new BigDecimal(context[6]).multiply(BigDecimal.valueOf(100)))
                            .transDate(transDt)
                            .originData(str)
                            .build();
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(reconInfo)));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
