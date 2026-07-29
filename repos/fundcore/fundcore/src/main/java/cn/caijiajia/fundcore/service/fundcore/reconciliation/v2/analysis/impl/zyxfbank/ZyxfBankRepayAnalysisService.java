package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.zyxfbank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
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
@Service(value = "zyxfbankRepayAnalysisService")
public class ZyxfBankRepayAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.warn("zyxfbank对账文件解析-{}数据:{}", type, fileStr);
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
                        lineCount++;
                        continue;
                    }

                    JSONObject jsonObj = JSONObject.parseObject(str);
//                    TransResultStatus status = TransResultStatus.UNKNOWN;
//                    if ("01".equals(jsonObj.getString("hk_sts"))) {
//                        status = TransResultStatus.SUCCESS;
//                    } else if ("02".equals(jsonObj.getString("hk_sts"))) {
//                        status = TransResultStatus.FAILED;
//                    }

                    if (!"01".equals(jsonObj.getString("hk_sts"))) {
                        log.info("[中原分润]已忽略资方还款失败记录: {}", str);
                        continue;
                    }

                    TransResultStatus status = TransResultStatus.SUCCESS;

                    if (StringUtils.isNotEmpty(jsonObj.getString("setl_create_dt"))) {
                        transDate = jsonObj.getString("setl_create_dt");
                    } else {
                        transDate = DateUtils.dateToString(DateTime.now().plusDays(1).withTimeAtStartOfDay().toDate(), DateStyle.YYYY_MM_DD.getValue());
                    }

                    //主动还款和批扣 还款流水号不同
                    String repayNo = jsonObj.getString("cooppf_appl_cde");
                    if (jsonObj.getString("hk_typ").equals("02")) {
                        repayNo = jsonObj.getString("accountSeq");
                    }
                    RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                            .transStatus(status)
                            .transId(jsonObj.getString("loan_no"))
                            .repayNo(repayNo)
                            .reconType(ReconType.REPAY.toString())
                            .transAmt(new BigDecimal(jsonObj.getString("setlInstmAmt")).multiply(BigDecimal.valueOf(100)))
                            .transDate(transDate)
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