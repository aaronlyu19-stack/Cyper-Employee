package cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 优惠期限
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoPeriodEffect implements Serializable {
    private static final long serialVersionUID = 8451936885889611003L;
    /**
     * 期限类型
     * 按天：firstNDaysEffect  按期：specificPeriodEffect
     **/
    @Builder.Default
    private String periodType = "specificPeriodEffect";
    /**
     * 优惠天数
     * 按天优惠填写：优惠前n天
     **/
    private Integer firstNDays;
    /**
     * 优惠期数
     * 按期优惠填写：具体的期数列表
     **/
    @Builder.Default
    private Integer specifiedPeriods = 12;
}