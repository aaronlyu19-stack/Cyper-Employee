package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.CfgProductLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgProductLogPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 产品配置日志相关转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface CfgProductLogConvert {

    CfgProductLogConvert INSTANCE = Mappers.getMapper(CfgProductLogConvert.class);

    /**
     * 产品配置日志领域对象转实体对象
     *
     * @param cfgProductLogDO 领域对象
     * @return 实体对象
     */
    CfgProductLogPo convertCfgProductLog(CfgProductLogDO cfgProductLogDO);

    /**
     * 产品配置日志领域对象转实体对象
     *
     * @param cfgProductLogDOList 领域对象
     * @return 实体对象
     */
    List<CfgProductLogPo> convertCfgProductLogList(List<CfgProductLogDO> cfgProductLogDOList);

    /**
     * 产品配置日志实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    CfgProductLogDO convertCfgProductLogDomain(CfgProductLogPo po);

    /**
     * 产品配置日志实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<CfgProductLogDO> convertCfgProductLogDomainList(List<CfgProductLogPo> pos);
}
