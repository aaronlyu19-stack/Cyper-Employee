package cn.caijiajia.hbloandeal.insure.req;

import lombok.*;


/**
 * @author shehong
 * @date 2019/6/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TyingLendReq {

    /** 搭售code */
    private String tyingCode;

    /** 搭售token */
    private String tyingToken;

    /** 借款订单号 */
    private String orderNo;

    /** 交易记录ID */
    private String transLogId;

    /** 搭售金额 */
    private String amount;

    /** 搭售名称 */
    private String tyingName;
}
