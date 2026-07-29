package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.CfgParameterDO;
import cn.caijiajia.loancore.dal.dao.domain.CfgParameterLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgParameterEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgParameterLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgParameterLogPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 配置参数映射
 * @author zfl
 * @date 2025/6/3 16:49
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface CfgParameterMapper {
    CfgParameterMapper INSTANCE = Mappers.getMapper(CfgParameterMapper.class);

    /**
     * 参数片领域对象转实体对象
     *
     * @param cfgParameterDO 领域对象
     * @return 实体对象
     */
    CfgParameterEntity convertCfgParameter(CfgParameterDO cfgParameterDO);

    /**
     * 参数片领域对象转实体对象
     *
     * @param cfgParameterDOList 领域对象
     * @return 实体对象
     */
    List<CfgParameterEntity> convertCfgParameterList(List<CfgParameterDO> cfgParameterDOList);

    /**
     * 参数片实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    CfgParameterDO convertCfgParameterDomain(CfgParameterEntity po);

    /**
     * 参数片实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<CfgParameterDO> convertCfgParameterDomainList(List<CfgParameterEntity> pos);

    /**
     * 参数片领域对象转实体对象
     *
     * @param cfgParameterLogDO 领域对象
     * @return 实体对象
     */
    CfgParameterLogEntity convertCfgParameterLog(CfgParameterLogDO cfgParameterLogDO);

    /**
     * 参数片领域对象转实体对象
     *
     * @param cfgParameterLogDOList 领域对象
     * @return 实体对象
     */
    List<CfgParameterLogEntity> convertCfgParameterLogList(List<CfgParameterLogDO> cfgParameterLogDOList);

    /**
     * 参数片实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    CfgParameterLogDO convertCfgParameterLogDomain(CfgParameterLogEntity po);

    /**
     * 参数片实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<CfgParameterLogDO> convertCfgParameterLogDomainList(List<CfgParameterLogEntity> pos);
}
