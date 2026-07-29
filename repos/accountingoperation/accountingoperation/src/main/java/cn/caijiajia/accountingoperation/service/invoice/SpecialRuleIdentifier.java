package cn.caijiajia.accountingoperation.service.invoice;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 特殊规则识别
 * RULE_001: 放款日期 < 2020-03-31
 * RULE_002: 阳光消金 + 放款日期 2023-11-30~2024-08-22 + 结清日期 ≤ 2024-08-22
 * RULE_003: 上海农商 + 放款日期 2023-11-27~2024-08-22 + 结清日期 ≤ 2024-08-22
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Service
@Slf4j
public class SpecialRuleIdentifier {

    @Autowired
    private Configs configs;

    private static final String DATE_FORMAT = "yyyy-MM-dd";

    private static final String RULE_001_DEADLINE = "2020-03-31";
    private static final String RULE_002_START = "2023-11-30";
    private static final String RULE_002_END = "2024-08-22";
    private static final String RULE_003_START = "2023-11-27";
    private static final String RULE_003_END = "2024-08-22";
    private static final String SETTLE_DEADLINE = "2024-08-22";

    /**
     * 识别特殊规则类型
     * <p>
     * 按优先级依次匹配：RULE_001 → RULE_002 → RULE_003，命中即返回。
     *
     * @param loanInfo 核心系统贷款订单信息
     * @return 规则类型（RULE_001/RULE_002/RULE_003），null 表示非特殊规则订单
     */
    public String identify(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || loanInfo.getWithdrawDate() == null) {
            return null;
        }

        Date withdrawDate = loanInfo.getWithdrawDate();
        Date settleDate = loanInfo.getPaidOutDate();
        String assetId = loanInfo.getAssetId();

        // RULE_001: 2020-03-31 前放款
        if (withdrawDate.compareTo(parseDate(RULE_001_DEADLINE)) < 0) {
            return "RULE_001";
        }

        // RULE_002: 阳光消金历史挡板
        if (configs.getInvoiceSpecialRuleConfig().getRule002Banks().contains(assetId)
                && inDateRange(withdrawDate, RULE_002_START, RULE_002_END)
                && settleDate != null
                && settleDate.compareTo(parseDate(SETTLE_DEADLINE)) <= 0) {
            return "RULE_002";
        }

        // RULE_003: 上海农商历史挡板
        if (configs.getInvoiceSpecialRuleConfig().getRule003Banks().contains(assetId)
                && inDateRange(withdrawDate, RULE_003_START, RULE_003_END)
                && settleDate != null
                && settleDate.compareTo(parseDate(SETTLE_DEADLINE)) <= 0) {
            return "RULE_003";
        }

        return null;
    }

    /**
     * 判断日期是否在 [start, end] 闭区间内
     *
     * @param date     待判断日期
     * @param startStr 起始日期字符串（yyyy-MM-dd）
     * @param endStr   结束日期字符串（yyyy-MM-dd）
     * @return 是否在范围内
     */
    private boolean inDateRange(Date date, String startStr, String endStr) {
        Date start = parseDate(startStr);
        Date end = parseDate(endStr);
        return date.compareTo(start) >= 0 && date.compareTo(end) <= 0;
    }

    /**
     * 解析日期字符串为 Date 对象
     *
     * @param dateStr 日期字符串（yyyy-MM-dd）
     * @return Date 对象
     * @throws RuntimeException 日期格式不合法时抛出
     */
    private Date parseDate(String dateStr) {
        try {
            return new SimpleDateFormat(DATE_FORMAT).parse(dateStr);
        } catch (ParseException e) {
            throw new RuntimeException("日期解析失败: " + dateStr, e);
        }
    }
}
