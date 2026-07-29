package cn.caijiajia.channelcoreapi.domain.productconfig;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 新老核心产品组映射业务对象
 *
 * @author liuchenglong
 * @date 2025-06-25 19:31
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ProductGroupMappingBO {
    /**
     * 业务类型 - 老核心
     *
     * @see cn.caijiajia.loanutil.enums.BusinessTypeEnum
     */
    private String businessType;
    /**
     * 产品组 - 新核心
     */
    private String productGroup;
    /**
     * 新老核心产品映射
     */
    private List<ProductMappingBO> productMappings;
}
