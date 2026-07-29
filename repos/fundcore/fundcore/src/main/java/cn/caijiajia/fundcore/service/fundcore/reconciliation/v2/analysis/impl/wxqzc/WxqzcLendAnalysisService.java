package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.wxqzc;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

@Slf4j
@Service(value = "wxqzcLoanAnalysisService")
public class WxqzcLendAnalysisService implements IAnalysisService {

    private static final String LOAN_STATUS_SUCCESS = "S";
    private static final String LOAN_STATUS_FAIL = "F";
    private static final String LOAN_STATUS = "loanStatus";
    private static final String LOAN_NO = "loanNo";
    private static final String LOAN_AMOUNT = "amount";
    private static final String LOAN_DATE = "bizDate";

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new LinkedList<>();

            while (scanner.hasNextLine()) {
                String jsonStr = scanner.nextLine();
                if (Strings.isNullOrEmpty(jsonStr)) {
                    continue;
                }

                JSONObject jsonObj = JSONObject.parseObject(jsonStr);
                if (!LOAN_STATUS_SUCCESS.equals(jsonObj.getString(LOAN_STATUS))) {
                    log.info("[维信轻资产]已忽略资方放款失败记录: {}", jsonObj);
                    continue;
                }

                TransResultStatus status = getTransResultStatus(jsonObj);
                LendReconInfo reconInfo = buildLendReconInfo(jsonObj, status);
                list.add(JSONObject.parseObject(JSONObject.toJSONString(reconInfo)));
            }

            return list;
        } catch (Exception e) {
            log.warn("[维信轻资产]放款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    private TransResultStatus getTransResultStatus(JSONObject jsonObj) {
        TransResultStatus status = TransResultStatus.UNKNOWN;

        if (LOAN_STATUS_SUCCESS.equals(jsonObj.getString(LOAN_STATUS))) {
            status = TransResultStatus.SUCCESS;
        } else if (LOAN_STATUS_FAIL.equals(jsonObj.getString(LOAN_STATUS))) {
            status = TransResultStatus.FAILED;
        }

        return status;
    }

    private LendReconInfo buildLendReconInfo(JSONObject jsonObj, TransResultStatus status) {
        return LendReconInfo.builder()
                .reconType(ReconType.LOAN.toString())
                .transStatus(status)
                .transId(jsonObj.getString(LOAN_NO))
                .transAmt(new BigDecimal(jsonObj.getString(LOAN_AMOUNT)))
                .transDate(jsonObj.getString(LOAN_DATE))
                .originData(jsonObj.toString())
                .build();
    }
}

