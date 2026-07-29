package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.zyxfbankv4;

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
@Service(value = "zyxfbankv4LoanAnalysisService")
public class ZyxfBankV4LendAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.warn("zyxfbankv4对账文件解析-{}数据:{}", type, fileStr);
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

                    JSONObject jsonObj = JSONObject.parseObject(str);
                    TransResultStatus status = TransResultStatus.UNKNOWN;
                    if ("01".equals(jsonObj.getString("dn_sts"))) {
                        status = TransResultStatus.SUCCESS;
                    } else if ("00".equals(jsonObj.getString("dn_sts")) || "03".equals(jsonObj.getString("dn_sts"))) {
                        status = TransResultStatus.FAILED;
                    }
                    LendReconInfo reconInfo = LendReconInfo.builder()
                            .reconType(ReconType.LOAN.toString())
                            .transStatus(status)
                            .transId(jsonObj.getString("loan_no"))
                            .transAmt(new BigDecimal(jsonObj.getString("real_down_amt")).multiply(BigDecimal.valueOf(100)))
                            .transDate(jsonObj.getString("apply_dt"))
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
