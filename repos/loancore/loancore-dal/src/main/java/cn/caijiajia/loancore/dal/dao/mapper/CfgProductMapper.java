package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.CfgProductDO;
import cn.caijiajia.loancore.dal.dao.domain.CfgProductLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgProductEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgProductLogEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 配置产品Mapper
 * @author zfl
 * @date 2025/6/3 16:30
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface CfgProductMapper {
    CfgProductMapper INSTANCE = Mappers.getMapper(CfgProductMapper.class);

    /**
     * 产品配置领域对象转实体对象
     *
     * @param cfgProductDO 领域对象
     * @return 实体对象
     */
    CfgProductEntity convertCfgProduct(CfgProductDO cfgProductDO);

    /**
     * 产品配置领域对象转实体对象
     *
     * @param cfgProductDOList 领域对象
     * @return 实体对象
     */
    List<CfgProductEntity> convertCfgProductList(List<CfgProductDO> cfgProductDOList);

    /**
     * 产品配置实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    CfgProductDO convertCfgProductDomain(CfgProductEntity po);

    /**
     * 产品配置实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<CfgProductDO> convertCfgProductDomainList(List<CfgProductEntity> pos);

    /**
     * 产品配置日志领域对象转实体对象
     *
     * @param cfgProductLogDO 领域对象
     * @return 实体对象
     */
    CfgProductLogEntity convertCfgProductLog(CfgProductLogDO cfgProductLogDO);

    /**
     * 产品配置日志领域对象转实体对象
     *
     * @param cfgProductLogDOList 领域对象
     * @return 实体对象
     */
    List<CfgProductLogEntity> convertCfgProductLogList(List<CfgProductLogDO> cfgProductLogDOList);

    /**
     * 产品配置日志实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    CfgProductLogDO convertCfgProductLogDomain(CfgProductLogEntity po);

    /**
     * 产品配置日志实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<CfgProductLogDO> convertCfgProductLogDomainList(List<CfgProductLogEntity> pos);
}
