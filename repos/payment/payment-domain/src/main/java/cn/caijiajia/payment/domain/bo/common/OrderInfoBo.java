package cn.caijiajia.payment.domain.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/**
 * 订单信息
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderInfoBo {

    /**
     * 资金方id
     */
    private String bankId;

    /**
     * 资金包id
     */
    private String assetId;

    /**
     * 订单所属渠道，类似京东经融
     */
    private String orderChannel;

    /**
     * 客户账订单号
     */
    private String stageOrderNo;

}
