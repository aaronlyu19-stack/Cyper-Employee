package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WithdrawTransLog {

    /**  结果标题 */
    private String withdrawAmountStr;

    /**  交易时间 */
    private String createdAt;

    /** 提现状态（支持富文本） */
    private String withdrawStatus;

    /** 提现卡信息 */
    private String withdrawCardInfo;
}
