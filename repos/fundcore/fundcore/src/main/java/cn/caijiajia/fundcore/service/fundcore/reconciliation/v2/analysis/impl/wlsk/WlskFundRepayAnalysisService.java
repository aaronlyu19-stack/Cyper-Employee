package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.wlsk;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.RegexUtil;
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

/**
 * @author MJC
 * @create 2021/10/22
 * @desc 我来数科还款流水解析
 **/
@Service(value = "wlskfundRepayAnalysisService")
@Slf4j
public class WlskFundRepayAnalysisService implements IAnalysisService {


    /**
     * 借据号|还款流水号|还款方式|还款期数|还款时间|实还金额|实还本金|实还利息|实还手续费|实还服务费|实还罚息|实还保费|实还滞纳金|实还提现手续费|还款状态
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
                    log.info("我来数科还款对账：{}", str);
                    String[] results = str.split("\\|");
                    if (RegexUtil.isContainChinese(results[0])) {
                        continue;
                    }
                    TransResultStatus status = TransResultStatus.UNKNOWN;
                    String repayStatus = results[14];
                    String transId = results[0];
                    String transAmt = results[5];
                    String transDate = results[4];
                    String stage = results[3];
                    String repayNo = results[1];
                    if ("S".equals(repayStatus)) {
                        status = TransResultStatus.SUCCESS;
                    } else if ("F".equals(repayStatus)) {
                        status = TransResultStatus.FAILED;
                    }

                    RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                            .transStatus(status)
                            // 放款请求流水号
                            .transId(transId)
                            .reconType(ReconType.REPAY.toString())
                            .transAmt(new BigDecimal(StringUtils.isNotBlank(transAmt) ? transAmt : "0"))
                            .transDate(transDate)
                            .stage(stage)
                            .repayNo(repayNo)
                            .originData(str)
                            .build();
                    repayReconInfo.setActualRepaidPrincipal(getAmt(results[6]));
                    repayReconInfo.setActualRepaidInterest(getAmt(results[7]));
                    repayReconInfo.setActualRepaidCharge(getAmt(results[11]));
                    repayReconInfo.setActualRepaidPenalty(getAmt(results[10]));
                    repayReconInfo.setActualRepaidBreachOverdue(getAmt(results[12]));
                    repayReconInfo.setActualRepaidBreachEarlySettle(getAmt(results[12]));
                    repayReconInfo.setActualRepaidFee(getAmt(results[8]) + getAmt(results[9]) + getAmt(results[13]));

                    list.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));

                }
            }
            return list;
        } catch (Exception e) {
            log.warn("我来数科还款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    private Integer getAmt(String field) {
        if (StringUtils.isEmpty(field)) {
            return 0;
        }
        return Integer.parseInt(field);
    }
}
