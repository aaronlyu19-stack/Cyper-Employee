package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.fmbank;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Slf4j
@Service(value = "fmbankLoanAnalysisService")
public class FmBankLendAnalysisService implements IAnalysisService {
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.info("fmbank对账文件解析-{}数据:{}", type, fileStr);
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            int lineCount = 0;
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    /**
                     * 第一行是统计信息，过滤掉
                     */
                    if (lineCount == 0) {
                        lineCount++;
                        continue;
                    }
                    //loanOutApplyId|loanInApplyId|loanBillId|businessType|tradeStatus|loanStatus|loanAmt|currency|loanDate|loanStartDate|loanEndDate|repaymentWay|periods|irrType|irrRate|failCode|failReason|completionTime|businessCode|platformCustName|platformCustId|borrowerIdCardLastFour
                    String[] resultList = str.split("\\|");
                    TransResultStatus status = TransResultStatus.UNKNOWN;
                    if ("111".equals(resultList[5]) || "106".equals(resultList[5]) || "108".equals(resultList[5]) || "114".equals(resultList[5])) {
                        status = TransResultStatus.SUCCESS;
                    } else if ("112".equals(resultList[5])) {
                        status = TransResultStatus.FAILED;
                    }
                    LendReconInfo reconInfo = LendReconInfo.builder()
                            .reconType(ReconType.LOAN.toString())
                            .transStatus(status)
                            .transId(resultList[2])
                            .transAmt(new BigDecimal(resultList[6]).multiply(BigDecimal.valueOf(100)))
                            .transDate(resultList[8])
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
