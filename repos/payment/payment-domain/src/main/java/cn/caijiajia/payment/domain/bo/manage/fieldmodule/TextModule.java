package cn.caijiajia.payment.domain.bo.manage.fieldmodule;

import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;

/**
 * 文本模块
 *
 * @author liMingLiang
 * @date 2019-06-17
 */
public class TextModule implements IFieldModule<TextModule> {

    @Override
    public void assemble(TextModule module) {
        // 对象中无内容，不需要聚合
    }

    @Override
    public void check() {
        // 对象中无内容，不需要校验
    }

    @Override
    public PayChannelFieldType type() {
        return PayChannelFieldType.TEXT;
    }
}
