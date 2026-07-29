package cn.caijiajia.channelcoreapi.integration.productconfig;

import cn.caijiajia.channelcoreapi.domain.productconfig.ProductGroupMappingBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * 调用productconfig应用相关接口委托类
 *
 * @author liuchenglong
 * @date 2025-06-25 18:02
 */
public interface IProductConfigDelegator extends IDelegator {

    /**
     * 根据业务类型查产品组配置映射
     *
     * @return 新老核心产品组映射业务对象
     */
    ProductGroupMappingBO mapApiAssetProductGroup();
}
