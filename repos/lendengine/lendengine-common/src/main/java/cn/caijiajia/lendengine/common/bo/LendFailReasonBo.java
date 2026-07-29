package cn.caijiajia.lendengine.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 订单失败原因
 *
 * @author GengZhuozhuo
 * @date 2019-04-17
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LendFailReasonBo {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 失败原因
     */
    private String failedReason;

    /**
     * 资金方code
     */
    private String assetBank;

}
