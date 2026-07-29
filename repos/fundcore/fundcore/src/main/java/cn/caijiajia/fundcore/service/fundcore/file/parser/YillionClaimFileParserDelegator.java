package cn.caijiajia.fundcore.service.fundcore.file.parser;

import cn.caijiajia.fundcore.bo.claim.CalimReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 亿联银行解析理赔对账文件
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 7:04 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class YillionClaimFileParserDelegator implements IFileParserDelegator {

    /**
     * 解析亿联理赔对账文件
     * <p>
     * 0	ACCOUNT_DATE	账务日期
     * 1	TRADE_DATE	交易日期
     * 2	TRADE_TIME	交易时间
     * 3	CHANNEL_TRADE_NO	还款交易流水号
     * 4	FUND_TRACE_NO	资金划转交易流水号
     * 5	TRACE_ACCOUNT_NO	交易账户号
     * 6	TRACE_ACCOUNT_NAME	交易账户名
     * 7	RELEVANCE_LOAN_NO	关联借据号
     * 8	TRACE_TYPE	交易类型
     * 9	REPAY_ACCOUNT_TYPE	还款账户类型
     * 10	TRACE_AMOUNT	交易金额
     * 11	PAID_PRINCIPAL_AMOUNT	已还本金
     * 12	PAID_INTEREST_AMOUNT	已还利息
     * 13	PAID_INTEREST_PENALTY_AMOUNT	已还罚息
     *
     * @param fileStr
     * @return
     */
    @Override
    public List<String> parseFile(String fileStr) {
        Scanner in = null;
        try {
            List<String> list = new ArrayList<>();
            in = new Scanner(fileStr.trim());
            while (in.hasNextLine()) {
                String str = in.nextLine();
                List<String> dataStr = Splitter.on("|").splitToList(str);
                BigDecimal amount = new BigDecimal(dataStr.get(10));
                CalimReconInfo calimReconInfo = CalimReconInfo.builder()
                        .loanReceiptNo(dataStr.get(7))
                        .serialNo(dataStr.get(4))
                        .transSerial(dataStr.get(3))
                        .claimAmt(amount)
                        .actualClaimAmt(amount)
                        .repayDate(dataStr.get(0))
                        .actualRepaidPrincipal(MoneyUtil.yuan2FenDecimal(dataStr.get(11)).intValue())
                        .actualRepaidInterest(MoneyUtil.yuan2FenDecimal(dataStr.get(12)).intValue())
                        .actualRepaidPenalty(MoneyUtil.yuan2FenDecimal(dataStr.get(13)).intValue())
                        .build();

                list.add(JSONObject.toJSONString(calimReconInfo));
            }
            return list;
        } catch (Exception e) {
            log.warn("理赔文件解析失败:", e);
            throw new cn.caijiajia.framework.exceptions.CjjServerException(ErrorResponse.FILE_ERR_CODE,
                    ErrorResponse.FILE_ERR_MSG);
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }

    @Override
    public String getBank() {
        return BankEnum.YILLION.name();
    }
}
