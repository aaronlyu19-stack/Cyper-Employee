package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.domain.productconfig.ProductGroupMappingBO;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductMappingBO;
import cn.caijiajia.channelcoreapi.domain.productconfig.ProductSubMappingBO;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductSubMapping;
import com.alibaba.fastjson.JSON;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author liuchenglong
 * @date 2025-06-25 19:38
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {JSON.class},
        uses = CommonMapping.class)
public interface ProductConfigMapping {
    ProductConfigMapping INSTANCE = Mappers.getMapper(ProductConfigMapping.class);

    /**
     * 新老核心产品组映射业务对象转换
     *
     * @param productGroupMapping 新老核心产品组映射
     * @return 新老核心产品组映射业务对象
     */
    ProductGroupMappingBO convertToProductGroupMappingBO(ProductGroupMapping productGroupMapping);

    /**
     * 新老核心产品映射业务对象转换
     *
     * @param productMapping 新老核心产品映射
     * @return 新老核心产品映射业务对象
     */
    ProductMappingBO convertToProductMappingBO(ProductMapping productMapping);

    /**
     * 新老核心产品子映射业务对象转换
     *
     * @param productSubMapping 新老核心产品子映射
     * @return 新老核心产品子映射业务对象
     */
    ProductSubMappingBO convertToProductSubMappingBO(ProductSubMapping productSubMapping);
}
