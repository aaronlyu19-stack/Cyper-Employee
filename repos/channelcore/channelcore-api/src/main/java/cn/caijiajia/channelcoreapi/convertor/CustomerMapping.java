package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerAddressBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerHashBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.user.UserCloseCheckInfoBo;
import cn.caijiajia.customercenter.base.resp.CustomerHashDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseCheckResult;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 客户信息转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CommonMapping.class)
public interface CustomerMapping {

    CustomerMapping INSTANCE = Mappers.getMapper(CustomerMapping.class);


    /**
     * 转换客户HashBO
     *
     * @param customerHashDto 客户HashDto
     * @return CustomerHashBO
     */
    @Mapping(target = "certificateNoHash", source = "certificateNoMd5")
    @Mapping(target = "mobileHash", source = "mobileMd5")
    CustomerHashBO convertCustomerHashBO(CustomerHashDto customerHashDto);

    /**œ
     * 转换客户信息
     *
     * @param customerMainDto 客户信息
     * @return CustomerMainBO
     */
    CustomerMainBO convertCustomerMainBO(CustomerMainDto customerMainDto);

    /**
     * 转换客户地址信息
     *
     * @param customerMainDto 客户地址信息
     * @return CustomerAddressBO
     */
    CustomerAddressBO convertCustomerAddressBO(CustomerMainDto customerMainDto);

    /**
     * 转换用户注销信息
     * @param customerCloseCheckResult 用户注销信息
     * @return 用户注销信息对象
     */
    @Mappings({
            @Mapping(target = "checkResult", expression = "java(mapCheckResult(customerCloseCheckResult))"),
    })
    UserCloseCheckInfoBo mapUserCloseCheckInfoBo(CustomerCloseCheckResult customerCloseCheckResult);
    @Named("mapCheckResult")
    default Indicator mapCheckResult(CustomerCloseCheckResult customerCloseCheckResult) {
        Boolean finalResult = customerCloseCheckResult.getCloseCheckPassed();
        return finalResult ? Indicator.Y : Indicator.N;
    }
}
