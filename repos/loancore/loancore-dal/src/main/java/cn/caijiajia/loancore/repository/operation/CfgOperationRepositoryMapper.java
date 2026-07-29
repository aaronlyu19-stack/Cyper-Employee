package cn.caijiajia.loancore.repository.operation;

import cn.caijiajia.loancore.dal.dao.domain.*;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;


@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CfgOperationRepositoryMapper {

    CfgOperationRepositoryMapper INSTANCE = Mappers.getMapper(CfgOperationRepositoryMapper.class);

    /**
     * 参数片配置转参数片配置日志
     *
     * @param parameter 参数片配置
     * @return 参数片配置日志
     */
    CfgParameterLogDO convertParameterLog(CfgParameterDO parameter);

    /**
     * 账务配置转账务配置日志
     *
     * @param cfgAccounting 账务配置
     * @return 账务配置日志
     */
    CfgLoanLogDO convertCfgAccountingLog(CfgLoanDO cfgAccounting);

    /**
     * 产品配置转产品配置日志
     *
     * @param product 产品配置
     * @return 产品配置日志
     */
    CfgProductLogDO convertCfgProductLog(CfgProductDO product);
}
