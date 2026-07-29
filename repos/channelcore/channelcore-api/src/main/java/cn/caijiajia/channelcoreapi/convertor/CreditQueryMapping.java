package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditResultResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditLimitQueryResp;
import cn.caijiajia.channelcoreapi.domain.credit.CreditLimitBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditResultBO;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 进件参数对象转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CommonMapping.class)
public interface CreditQueryMapping {

    CreditQueryMapping INSTANCE = Mappers.getMapper(CreditQueryMapping.class);


    /**
     * 额度基本对象转换授信结果对象
     *
     * @param creditLimitBO 额度基本对象
     * @return CreditResultBO
     */
    CreditResultBO convertCreditResultBO(CreditLimitBO creditLimitBO);

    /**
     * 进件基本对象转换
     *
     * @param creditResultBO 授信结果对象
     * @return CreditApplyResultResp
     */
    @Mappings({
            @Mapping(target = "creditStatus", expression = "java(creditResultBO.getCreditStatus().getCreditStatus())"),
    })
    CreditResultResp convertCreditApplyResultResp(CreditResultBO creditResultBO);

    /**
     * 额度基本对象转换额度查询对象
     *
     * @param creditLimitBO 额度基本对象
     * @return CreditLimitQueryResp
     */
    @Mappings({
            @Mapping(target = "blocked", source = "blocked"),
    })
    CreditLimitQueryResp convertCreditLimitQueryResp(CreditLimitBO creditLimitBO);

}
