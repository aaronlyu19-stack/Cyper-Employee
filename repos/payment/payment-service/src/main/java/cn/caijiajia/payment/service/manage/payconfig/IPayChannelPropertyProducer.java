package cn.caijiajia.payment.service.manage.payconfig;

import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
@FunctionalInterface
public interface IPayChannelPropertyProducer<T> {

    T of(Map<String, PayChannelField> map, String merchantId);
}
