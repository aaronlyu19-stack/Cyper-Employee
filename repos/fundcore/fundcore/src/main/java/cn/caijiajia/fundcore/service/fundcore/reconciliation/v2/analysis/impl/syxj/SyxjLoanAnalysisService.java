package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.syxj;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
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
@Service(value = "syxjLoanAnalysisService")
public class SyxjLoanAnalysisService implements IAnalysisService {
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.warn("syxj对账文件解析-{}数据:{}", type, fileStr);
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            int lineCount = 0;
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    /**
                     * 第一行是统计信息，过滤掉
                     */
//                    if (lineCount == 0) {
//                        lineCount++;
//                        continue;
//                    }

                    String[] resultList = str.split("\\|");
                    TransResultStatus status = TransResultStatus.UNKNOWN;
                    //200:放款成功
                    if ("200".equals(resultList[3])) {
                        status = TransResultStatus.SUCCESS;
                    } else if ("300".equals(resultList[3]) || "90".equals(resultList[3])) {
                        status = TransResultStatus.FAILED;
                    }
                    LendReconInfo reconInfo = LendReconInfo.builder()
                            .reconType(ReconType.LOAN.toString())
                            .transStatus(status)
                            .transId(resultList[1])
                            .transAmt(new BigDecimal(resultList[2]).multiply(BigDecimal.valueOf(100)))
                            .transDate(getTransDate(resultList[5]))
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

    private String getTransDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            String date = dateStr.substring(0, 8);
            return date.substring(0, 4) + "-" + date.substring(4, 6) + "-" + date.substring(6, 8);
        }
        return null;
    }
}
