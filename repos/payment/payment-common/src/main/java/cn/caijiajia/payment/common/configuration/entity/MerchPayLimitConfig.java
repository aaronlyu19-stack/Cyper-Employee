package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;

import java.util.Map;

/**
 * 代付限额配置
 *
 * @author GengZhuozhuo
 * @date 2021-07-14
 */
@Data
public class MerchPayLimitConfig {

    /**
     * /merchPay接口转之后的bizCode，对应转换逻辑{@link PaymentTransService#getRealBizCode(cn.caijiajia.payment.form.MerchPayForm)}
     */
    private String bizCode;

    /**
     * 限额配置
     */
    private Map limitConfigMap;

}
