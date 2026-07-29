package cn.caijiajia.hbloandeal.bo.repay;

import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WeChatRefundBo {

    private String bizSerial;

    private String bizCode;

    /**
     * 退款金额
     */
    private Integer refundAmount;

}
