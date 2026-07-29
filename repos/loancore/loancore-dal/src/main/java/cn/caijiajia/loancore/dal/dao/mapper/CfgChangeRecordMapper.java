package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.CfgChangeRecordDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgChangeRecordEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 配置同步
 * @author zfl
 * @date 2025/6/3 16:09
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface CfgChangeRecordMapper {
    CfgChangeRecordMapper INSTANCE = Mappers.getMapper(CfgChangeRecordMapper.class);

    /**
     * 配置变更记录领域对象转实体对象
     *
     * @param cfgChangeRecordDO 领域对象
     * @return 实体对象
     */
    CfgChangeRecordEntity convertCfgChangeRecord(CfgChangeRecordDO cfgChangeRecordDO);

    /**
     * 配置变更记录领域对象转实体对象
     *
     * @param cfgChangeRecordDOList 领域对象
     * @return 实体对象
     */
    List<CfgChangeRecordEntity> convertCfgChangeRecordList(List<CfgChangeRecordDO> cfgChangeRecordDOList);

    /**
     * 配置变更记录实体对象转领域对象
     *
     * @param entity 实体对象
     * @return 领域对象
     */
    CfgChangeRecordDO convertCfgChangeRecordDomain(CfgChangeRecordEntity entity);

    /**
     * 配置变更记录实体对象转领域对象
     *
     * @param entities 实体对象
     * @return 领域对象
     */
    List<CfgChangeRecordDO> convertCfgChangeRecordDomainList(List<CfgChangeRecordEntity> entities);
}
