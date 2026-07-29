package cn.caijiajia.repayengine.domain.bo.strategy;

import lombok.*;

/**
 * @description: 还款模式策略入参分期信息
 * @author: wuqingwu
 * @create: 2024/04/02 10:44
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayStrategyInputPlanBo {

    /**
     * 分期号
     */
    private String planNo;
    /**
     * 还款场景
     * 逾期还款、当期还款、提前还款等等
     */
    private String repayScene;
    /**
     * 资方是否结清
     */
    private Boolean fundPayOff;

}
