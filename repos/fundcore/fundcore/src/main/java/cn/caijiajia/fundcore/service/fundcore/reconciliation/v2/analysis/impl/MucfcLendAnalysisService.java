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
 * 招联放款对账文件解析
 *
 * @Author huxueqiang
 * @Date 2019-08-03 15:19
 * @Version 1.0
 **/
@Slf4j
@Service(value = "mucfcLoanAnalysisService")
public class MucfcLendAnalysisService implements IAnalysisService {

    /**
     * 招联对账文件进行解析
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
                    String[] context = str.split("\\|");
                    String transDt = DateUtils.stringToString(context[2], DateStyle.YYYY_MM_DD);
                    LendReconInfo reconInfo = LendReconInfo.builder()
                            .reconType(ReconType.LOAN.toString())
                            .transStatus("0".equalsIgnoreCase(context[5]) ? TransResultStatus.SUCCESS :
                                    ("1".equalsIgnoreCase(context[5]) ? TransResultStatus.FAILED : TransResultStatus.UNKNOWN))
                            .transId(context[1])
                            .transAmt(new BigDecimal(context[3]).multiply(BigDecimal.valueOf(100)))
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
