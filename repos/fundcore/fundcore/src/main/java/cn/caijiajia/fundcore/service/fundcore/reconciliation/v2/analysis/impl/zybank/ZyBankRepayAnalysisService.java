package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.zybank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

/**
 * 中原银行-还款对账文件-分析组件
 * <p>
 * bean 命名规范详见链接
 *
 * @author Zack
 * @see cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.AnalysisCompositeService#findAnalysisService
 * @since 2020-09-04
 */
@Slf4j
@Service(value = "zybankRepayAnalysisService")
public class ZyBankRepayAnalysisService implements IAnalysisService {

    private static final String REPAY_STATUS_SUCCESS = "S";
    private static final String REPAY_STATUS_FAIL = "F";
    private static final String REPAY_STATUS = "repayStatus";
    private static final String REPAY_MODE = "repayMode";
    private static final String LOAN_NO = "loanNo";
    private static final String REAPY_STAGE = "repayStage";
    private static final String REPAY_AMOUNT = "repayAmout";
    private static final String REPAY_PRINCIPAL = "repayPrincipal";
    private static final String REPAY_INTEREST = "repayInterest";
    private static final String PENALTY_INTEREST = "penaltyInterest";
    private static final String REPAY_SUC_DATE = "repaySucDate";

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
                if (!REPAY_STATUS_SUCCESS.equals(jsonObj.getString(REPAY_STATUS))) {
                    log.info("[中原银行]已忽略资方还款失败记录: {}", jsonObj);
                    continue;
                }

                TransResultStatus status = getTransResultStatus(jsonObj);
                RepayReconInfo repayReconInfo = buildRepayReconInfo(jsonObj, status);
                list.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
            }

            return list;
        } catch (Exception e) {
            log.warn("[中原银行]还款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    private TransResultStatus getTransResultStatus(JSONObject jsonObj) {
        TransResultStatus status = TransResultStatus.UNKNOWN;

        if (REPAY_STATUS_SUCCESS.equals(jsonObj.getString(REPAY_STATUS))) {
            status = TransResultStatus.SUCCESS;
        } else if (REPAY_STATUS_FAIL.equals(jsonObj.getString(REPAY_STATUS))) {
            status = TransResultStatus.FAILED;
        }

        return status;
    }

    private RepayReconInfo buildRepayReconInfo(JSONObject jsonObj, TransResultStatus status) {
        return RepayReconInfo.builder()
                .transId(jsonObj.getString(LOAN_NO))
                .repayMode(jsonObj.getString(REPAY_MODE))
                .reconType(ReconType.REPAY.toString())
                .stage(jsonObj.getString(REAPY_STAGE))
                .transDate(jsonObj.getString(REPAY_SUC_DATE))
                .transAmt(StringUtils.isNotBlank(jsonObj.getString(REPAY_AMOUNT))
                        ? new BigDecimal(MoneyUtil.yuan2Fen(new BigDecimal(jsonObj.getString(REPAY_AMOUNT))))
                        : new BigDecimal(0))
                .actualRepaidPrincipal(MoneyUtil.yuan2Fen(jsonObj.getString(REPAY_PRINCIPAL)))
                .actualRepaidInterest(MoneyUtil.yuan2Fen(jsonObj.getString(REPAY_INTEREST)))
                .actualRepaidPenalty(MoneyUtil.yuan2Fen(jsonObj.getString(PENALTY_INTEREST)))
                .transStatus(status)
                .originData(jsonObj.toString())
                .build();
    }

}
