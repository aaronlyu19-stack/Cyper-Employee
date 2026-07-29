package cn.caijiajia.repayengine.service.configuration.bo;

import lombok.*;

/**
 * 出让订单还款配置
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SoldOrderRepayConfBo {

    /**
     * 最低还款金额(分)
     */
    private Integer minRepayAmount = 100;

}