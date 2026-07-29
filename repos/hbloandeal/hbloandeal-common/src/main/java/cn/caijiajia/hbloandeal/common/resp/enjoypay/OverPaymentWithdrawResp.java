package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OverPaymentWithdrawResp {

    /** 提现状态 */
    private String withdrawStatus;

    /** 结果信息 */
    private String message;

    /** 结果标题 */
    private String title;
}
