package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.CfgParameterLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgParameterLogPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 参数片配置相关转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface CfgParameterLogConvert {

    CfgParameterLogConvert INSTANCE = Mappers.getMapper(CfgParameterLogConvert.class);

    /**
     * 参数片领域对象转实体对象
     *
     * @param cfgParameterLogDO 领域对象
     * @return 实体对象
     */
    CfgParameterLogPo convertCfgParameterLog(CfgParameterLogDO cfgParameterLogDO);

    /**
     * 参数片领域对象转实体对象
     *
     * @param cfgParameterLogDOList 领域对象
     * @return 实体对象
     */
    List<CfgParameterLogPo> convertCfgParameterLogList(List<CfgParameterLogDO> cfgParameterLogDOList);

    /**
     * 参数片实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    CfgParameterLogDO convertCfgParameterLogDomain(CfgParameterLogPo po);

    /**
     * 参数片实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<CfgParameterLogDO> convertCfgParameterLogDomainList(List<CfgParameterLogPo> pos);
}
