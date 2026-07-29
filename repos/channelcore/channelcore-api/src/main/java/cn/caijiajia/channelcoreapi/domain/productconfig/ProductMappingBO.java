package cn.caijiajia.channelcoreapi.domain.productconfig;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 新老核心产品映射业务对象
 *
 * @author liuchenglong
 * @date 2025-06-25 19:33
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ProductMappingBO {

    /**
     * 产品 - 新核心
     */
    private String product;
    /**
     * 产品 id - 老核心
     */
    private String productId;
    /**
     * 产品 code - 新核心
     */
    private String productCd;
    /**
     * 新老核心子产品映射
     */
    private List<ProductSubMappingBO> subMappings;
}
