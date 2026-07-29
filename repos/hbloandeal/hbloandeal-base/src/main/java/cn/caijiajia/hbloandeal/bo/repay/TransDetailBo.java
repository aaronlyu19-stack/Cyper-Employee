package cn.caijiajia.hbloandeal.bo.repay;

import lombok.*;

/**
 * Created by liujianyang on 2018/3/2.
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransDetailBo {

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