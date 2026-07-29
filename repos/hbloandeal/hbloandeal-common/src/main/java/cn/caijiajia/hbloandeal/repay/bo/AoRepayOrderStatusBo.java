package cn.caijiajia.hbloandeal.repay.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2024/12/11 1:38 PM
 * @description: ao预约还款订单状态bo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AoRepayOrderStatusBo {

    /**
     * 状态
     */
    private String status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 失败原因
     */
    private String failReason;

}
