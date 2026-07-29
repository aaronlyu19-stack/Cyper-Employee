package cn.caijiajia.hbloandeal.repay.resp;

import lombok.*;

/**
 * 出让订单还款结果轮询返回
 *
 * @author hh~~
 * @date 2026-03-16
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SoldOrderRepayResultResp {

    /**
     * 还款状态: REPAY_PAYING / REPAY_SUCCESS / REPAY_FAILED
     */
    private String status;
}
