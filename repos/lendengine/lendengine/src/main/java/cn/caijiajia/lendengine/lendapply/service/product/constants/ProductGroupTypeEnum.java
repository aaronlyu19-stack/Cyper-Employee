package cn.caijiajia.lendengine.lendapply.service.product.constants;

import cn.caijiajia.lendengine.lendapply.util.valextend.IValueExtend;
import lombok.Getter;

/**
 * @author limingliang
 */
public enum ProductGroupTypeEnum implements IValueExtend {

    /**
     * productGroupTypeEnum
     */
    D("订单制"),
    Z("账单制"),
    ;

    @Getter
    private final String caption;

    ProductGroupTypeEnum(String caption) {
        this.caption = caption;
    }

    @Override
    public String fetchVal() {
        return name();
    }

    @Override
    public String fetchDesc() {
        return caption;
    }
}
