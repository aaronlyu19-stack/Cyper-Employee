package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.CfgLoanDO;
import cn.caijiajia.loancore.dal.dao.domain.CfgLoanLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgLoanEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgLoanLogEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * ConfigLoanMapper
 * @author zfl
 * @date 2025/6/3 17:05
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface ConfigLoanMapper {
    ConfigLoanMapper INSTANCE = Mappers.getMapper(ConfigLoanMapper.class);

    /**
     * 账务配置领域对象转实体对象
     *
     * @param cfgLoanDO 领域对象
     * @return 实体对象
     */
    CfgLoanEntity convertCfgLoan(CfgLoanDO cfgLoanDO);

    /**
     * 账务配置领域对象转实体对象
     *
     * @param cfgLoanDOList 领域对象
     * @return 实体对象
     */
    List<CfgLoanEntity> convertCfgLoanList(List<CfgLoanDO> cfgLoanDOList);

    /**
     * 账务配置实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    CfgLoanDO convertCfgLoanDomain(CfgLoanEntity po);

    /**
     * 账务配置实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<CfgLoanDO> convertCfgLoanDomainList(List<CfgLoanEntity> pos);

    /**
     * 账务配置日志领域对象转实体对象
     *
     * @param cfgLoanLogDO 领域对象
     * @return 实体对象
     */
    CfgLoanLogEntity convertCfgLoanLog(CfgLoanLogDO cfgLoanLogDO);

    /**
     * 账务配置日志领域对象转实体对象
     *
     * @param cfgLoanLogDOList 领域对象
     * @return 实体对象
     */
    List<CfgLoanLogEntity> convertCfgLoanLogList(List<CfgLoanLogDO> cfgLoanLogDOList);

    /**
     * 账务配置日志实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    CfgLoanLogDO convertCfgLoanLogDomain(CfgLoanLogEntity po);

    /**
     * 账务配置日志实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<CfgLoanLogDO> convertCfgLoanLogDomainList(List<CfgLoanLogEntity> pos);
}
