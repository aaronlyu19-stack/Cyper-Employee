package cn.caijiajia.payment.service.configuration.bo;

import lombok.Data;

/**
 * @author LiLinZhi
 * @date 2018-01-02 上午10:26
 */
@Data
public class BaofooShareFee {

    /**
     * 宝付分账手续费费率
     */
    private Double shareFeeRate = 0.0012;

    /**
     * 宝付分账手续费保底手续费
     */
    private Integer minFeeFen = 100;
}
