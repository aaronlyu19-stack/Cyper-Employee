package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.yillion;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 亿联银行放款对账
 *
 * @Author wangjingyuan
 * @Date 2020/5/21 3:38 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class YillionLoanAnalysisService implements IAnalysisService {

    private static final BigDecimal HUNDRED = new BigDecimal(100);

    /**
     * 解析亿联银行放款结果对账文件
     * 0	ACCOUNT_DATE	账务日期	N
     * 1	TRADE_DATE	交易日期	N
     * 2	TRADE_TIME	交易时间	N
     * 3	MERSER_NO	交易流水号	N
     * 4	LOAN_NO	借据号	N
     * 5	APPLY_NO	授信申请号	N
     * 6	FUND_DATE	放款日期	N
     * 7	EXPIRE_DATE	到期日期	N
     * 8	LOAN_FUND	借据金额	N
     * 9	INTEREST_RATE	利率	N
     * 10	PENALTY_INTEREST_RATE	罚息利率	N
     * 11	TERM	期限	N
     * 12	REPAY_TYPE	还款方式	N
     * 13	REPAY_CYCLE	还款周期	N
     * 14	TOTAL_TERMS	总期数	N
     * 15	GRACE_TIME	宽限期	N
     * 16	LOAN_STATUE	借据状态	N
     * 17	LOAN_BALANCE	借据余额	N
     *
     * @param fileStr
     * @param type
     * @return
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        ArrayList<JSONObject> jsonObjects = Lists.newArrayList();
        try (Scanner scanner = new Scanner(fileStr)) {
            //如果有一行
            while (scanner.hasNextLine()) {
                //如果有一行
                String s = scanner.nextLine();
                if (Strings.isNullOrEmpty(s)) continue;
                try {
                    List<String> format = Lists.newArrayList(Splitter.on("|").split(s));
                    // 申请号
                    String transSerial = format.get(3);
                    // 借据号
                    String loanReceiptNo = format.get(4);
                    // 还款金额
                    BigDecimal totalAmt = new BigDecimal(format.get(8)).multiply(HUNDRED);
                    // 还款日期，yyyyMMdd
                    String transDt = format.get(6);
                    RepayReconInfo reconInfo = RepayReconInfo.builder()
                            .transId(transSerial)
                            .reconType(type)
                            .transDate(transDt)
                            .transAmt(totalAmt)
                            .transStatus(TransResultStatus.SUCCESS)
                            .originData(s)
                            .build();
                    jsonObjects.add(JSONObject.parseObject(JSONObject.toJSONString(reconInfo)));
                } catch (Exception e) {
                    log.warn(String.format("解析亿联银行放款对账文件内容失败 内容=%s", s), e);
                    throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, String.format("解析亿联银行放款对账文件内容失败：%s", s));
                } finally {

                }
            }
        }
        return jsonObjects;
    }
}
