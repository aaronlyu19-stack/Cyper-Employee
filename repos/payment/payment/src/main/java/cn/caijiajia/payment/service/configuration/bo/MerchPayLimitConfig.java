package cn.caijiajia.payment.service.configuration.bo;

import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.service.common.PaymentTransService;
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
     * /merchPay接口转之后的bizCode，对应转换逻辑{@link PaymentTransService#getRealBizCode(MerchPayForm)}
     */
    private String bizCode;

    /**
     * 限额配置
     */
    private Map limitConfigMap;

}
