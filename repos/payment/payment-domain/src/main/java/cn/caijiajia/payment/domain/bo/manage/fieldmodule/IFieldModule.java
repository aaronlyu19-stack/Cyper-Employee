package cn.caijiajia.payment.domain.bo.manage.fieldmodule;

import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import com.alibaba.fastjson.JSON;

/**
 * @author liMingLiang
 * @date 2019-06-18
 */
public interface IFieldModule<T extends IFieldModule> {

    void assemble(T module);

    void check();

    PayChannelFieldType type();

    default void checkType(PayChannelFieldType type) {
        if (type != type()) {
            throw new IllegalArgumentException("field类型不一致, source:" + JSON.toJSONString(this) + ", targetType:" + type);
        }
    }
}
