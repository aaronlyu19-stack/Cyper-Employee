package cn.caijiajia.channelcore.difference.fql.entity.webvo.loan;

import lombok.*;

import java.io.Serializable;

/**
 * 还款计划费用明细
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FeeDetail implements Serializable {

    private static final long serialVersionUID = -4680419291412857003L;
    /**
     * 当期总金额
     * 当期总金额=当期本金+当期综合费用-当期减免金额，默认0
     * 单位：元，保留两位小数
     */
    private Double totalAmount;
    /**
     * 当期本金
     * 单位：元，保留两位小数
     */
    private Double capitalAmount;
    /**
     * 当期综合费用
     * 当期综合费用 = 当期服务费+当期担保费+当期逾期罚金+当期提前结清违约金
     * 单位：元，保留两位小数
     */
    private Double feeAmount;
    /**
     * 当期利息
     * 单位：元，保留两位小数
     */
    private Double serviceFee;
    /**
     * 当期担保费
     * 单位：元，保留两位小数
     */
    private Double guaranteeFee;
    /**
     * 当期逾期罚金
     * 单位：元，保留两位小数
     */
    private Double penaltyAmount;
    /**
     * 当期提前结清违约金
     * 单位：元，保留两位小数
     */
    private Double ldAmount;
    /**
     * 当期减免金额
     * 单位：元，保留两位小数
     */
    private Double reduceAmount;
}
