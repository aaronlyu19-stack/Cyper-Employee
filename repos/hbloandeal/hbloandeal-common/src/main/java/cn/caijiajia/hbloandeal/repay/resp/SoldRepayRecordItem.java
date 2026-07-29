package cn.caijiajia.hbloandeal.repay.resp;

import lombok.*;

/**
 * 出让订单还款记录项
 *
 * @author hh~~
 * @date 2026-03-16
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SoldRepayRecordItem {

    /**
     * 还款流水号
     */
    private String bizSerial;

    /**
     * 还款金额（分）
     */
    private Integer repayAmount;

    /**
     * 还款金额（元），格式化后展示用
     */
    private String repayAmountYuan;

    /**
     * 还款状态：SUCCESS / FAILED / PROCESSING
     */
    private String repayStatus;

    /**
     * 状态描述，如 "还款成功"、"还款失败"、"还款处理中"
     */
    private String statusDesc;

    /**
     * 支付方式，如 "银行卡"
     */
    private String payMethod;

    /**
     * 还款时间
     */
    private String repayTime;

    /**
     * 受让方机构名称。贷后未返回时，兜底展示"还款至合作机构"
     */
    private String soldToName;

    /**
     * 银行名称，如 "建设银行"
     */
    private String bankName;

    /**
     * 卡号后四位
     */
    private String cardNoTail;

    /**
     * 银行图标URL
     */
    private String bankIcon;
}
