package cn.caijiajia.hbloandeal.vo;

import cn.caijiajia.loan.api.dto.RepayStatusEnum;
import lombok.*;

/**
 * 分期订单还款信息类
 * 用于封装分期订单的还款相关信息
 *
 * @author qmac
 * @date 17/5/24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class StageOrderRepaymentInfo {

    // 分期订单编号
    private String stageOrderNo;

    // 当前期数
    private Integer stage;

    // 总期数
    private Integer totalStage;

    // 还款状态枚举
    private RepayStatusEnum repayStatusEnum;

    // 应还金额（单位：分）
    private Integer amount;

    // 实际已还金额（单位：分）
    private Integer repayAmount;
}
