package cn.caijiajia.repayengine.client.wrapper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransDetailWrapper {

    /**
     * 分期计划号
     */
    private String stagePlanNo;

    /**
     * 资金方
     */
    private String bizCode;

    /**
     * 资金方金额
     */
    private Integer amount;

    /**
     * 是否是打包还款
     */
    private Boolean packed;
}
