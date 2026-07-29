package cn.caijiajia.channelcoreapi.integration.productconfig.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.ProductConfigMapping;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductGroupMappingBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.productconfig.IProductConfigDelegator;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 调用productconfig应用相关接口委托类实现
 *
 * @author liuchenglong
 * @date 2025-06-25 19:43
 */
@Service
public class HbProductConfigDelegatorImpl extends BaseHbDelegator implements IProductConfigDelegator {

    @Autowired
    private ProductMappingService productMappingService;

    @Override
    protected String callError() {
        return CallError.CALL_PRODUCT_CONFIG_ERROR.getMsg();
    }

    @Override
    public ProductGroupMappingBO mapApiAssetProductGroup() {
        return super.apply(() -> {
            ProductGroupMapping productGroupMapping = productMappingService.mapProductGroup(BusinessTypeEnum.API_ASSET);
            return ProductConfigMapping.INSTANCE.convertToProductGroupMappingBO(productGroupMapping);
        });
    }
}
