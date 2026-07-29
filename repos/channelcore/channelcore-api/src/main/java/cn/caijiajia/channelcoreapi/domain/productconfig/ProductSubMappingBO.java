package cn.caijiajia.channelcoreapi.domain.productconfig;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 新老核心子产品映射业务对象
 *
 * @author liuchenglong
 * @date 2025-06-25 19:35
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ProductSubMappingBO {
    /**
     * 期数
     */
    private Integer stage;
    /**
     * 组 id - 老核心
     */
    private String groupId;
    /**
     * 子产品 code - 新核心
     */
    private String productSubCd;
}
