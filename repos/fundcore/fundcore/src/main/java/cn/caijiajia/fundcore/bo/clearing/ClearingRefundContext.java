package cn.caijiajia.fundcore.bo.clearing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @desc 二清退单处理
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingRefundContext extends ClearingContext{

    /**
     * 订单号
     */
    private String stageOrderNo;


    /**
     * 资方
     */
    private String bank;

    /**
     * 手续费金额
     */
    private Integer serviceFee;

    /**
     * 退单日期
     */
    private Date orderDate;
}
