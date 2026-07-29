package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundPartner;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.channelcoreapi.domain.fundcore.FundBasicConfigModuleBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.FundConfigFundPartnerBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.FundConfigLendConfigBO;
import com.alibaba.fastjson.JSON;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 资金配置 转换器
 *
 * @author liuchenglong
 * @date 2025-02-26 19:00
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {JSON.class},
        uses = CommonMapping.class)
public interface FundConfigMapping {
    FundConfigMapping INSTANCE = Mappers.getMapper(FundConfigMapping.class);

    /**
     * 转换 资金配置对象
     *
     * @param fundConfigFundPartner 资金配置对象
     * @return FundConfigFundPartnerBO
     */
    FundConfigFundPartnerBO convertFundConfigFundPartnerBO(FundConfigFundPartner fundConfigFundPartner);

    /**
     * 转换 资金配置对象
     *
     * @param fundConfigFundPartnerList 资金配置对象
     * @return FundConfigFundPartnerBO
     */
    List<FundConfigFundPartnerBO> convertFundConfigFundPartnerBO(List<FundConfigFundPartner> fundConfigFundPartnerList);

    /**
     * 转换 资金配置对象
     *
     * @param fundBasicConfigModule 资金基础配置区
     * @return FundBasicConfigModuleBO
     */
    FundBasicConfigModuleBO convertFundBasicConfigModuleBO(FundBasicConfigModule fundBasicConfigModule);

    /**
     * 转换 资金配置对象
     *
     * @param fundConfigLendConfig 资金放款配置区
     * @return FundConfigLendConfigBO
     */
    FundConfigLendConfigBO convertFundConfigLendConfigBO(FundConfigLendConfig fundConfigLendConfig);

}
