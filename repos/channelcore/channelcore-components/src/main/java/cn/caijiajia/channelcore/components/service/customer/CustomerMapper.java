package cn.caijiajia.channelcore.components.service.customer;

import cn.caijiajia.channelcore.components.domain.credit.CloseCheckItem;
import cn.caijiajia.channelcore.components.domain.credit.UserCloseCheckInfoBo;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseCheckResult;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * @author xiayu
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CustomerMapper {
    CustomerMapper INSTANCE = Mappers.getMapper(CustomerMapper.class);

    /**
     * 转换用户注销信息
     *
     * @param customerCloseCheckResult 用户注销信息
     * @return 用户注销信息对象
     */
    @Mappings({
            @Mapping(target = "checkResult", expression = "java(mapCheckResult(customerCloseCheckResult))"),
    })
    UserCloseCheckInfoBo mapUserCloseCheckInfoBo(CustomerCloseCheckResult customerCloseCheckResult);


    /**
     * 映射注销校验明细
     *
     * @param closeCheckItem 注销校验项
     * @return 注销校验项对象
     */
    @Mapping(target = "status", source = "passed")
    @Mapping(target = "checkType", source = "closeCheckType")
    CloseCheckItem closeCheckItemToCloseCheckItem(CustomerCloseCheckResult.CloseCheckItem closeCheckItem);

    /**
     * 转换用户注销信息
     *
     * @param customerCloseCheckResult 用户注销信息
     * @return 用户注销信息对象
     */
    @Named("mapCheckResult")
    default Indicator mapCheckResult(CustomerCloseCheckResult customerCloseCheckResult) {
        Boolean finalResult = customerCloseCheckResult.getCloseCheckPassed();
        return finalResult ? Indicator.Y : Indicator.N;
    }
}