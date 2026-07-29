package cn.caijiajia.lendengine.lendapply.service.product.util;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.lendengine.lendapply.util.valextend.ValueExtend;
import cn.caijiajia.lendengine.lendapply.service.product.constants.ProductGroupTypeEnum;
import cn.caijiajia.lendengine.util.EnumUtils;

/**
 * @author limingliang
 */
public class ProductCdUtils {

    private ProductCdUtils() {
    }

    /**
     * 获取产品组类型
     */
    public static ValueExtend<ProductGroupTypeEnum> productGroupType(PFProductItem pfProductItem) {
        String productGroupType = pfProductItem.getProductGroupType();
        ProductGroupTypeEnum productGroupTypeEnum = EnumUtils.getIfPresent(ProductGroupTypeEnum.class, productGroupType).orElse(null);
        String desc = productGroupTypeEnum == null ? "" : productGroupTypeEnum.getCaption();
        return ValueExtend.of(EnumUtils.getIfPresent(ProductGroupTypeEnum.class, productGroupType).orElse(null), productGroupType, desc);
    }
}
