package cn.caijiajia.hbloandeal.common.req;

import lombok.*;

/**
 * 还享花-溢缴款 提现请求
 *
 * @author gyk
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OverPaymentWithdrawReq {

        /** 提现储蓄卡Id */
        private String cardId;

        /** 手机号 */
        private String mobile;

        /** 动码流水号 */
        private String seqNo;

        /** 验证码 */
        private String vcode;

        /** 提现金额 */
        private Integer overPaymentAmount;

        /** 动码场景 */
        private String scene;
}
