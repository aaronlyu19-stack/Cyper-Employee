package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.CfgChangeRecordDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgChangeRecordPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 配置变更记录相关转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface CfgChangeRecordConvert {

    CfgChangeRecordConvert INSTANCE = Mappers.getMapper(CfgChangeRecordConvert.class);

    /**
     * 配置变更记录领域对象转实体对象
     *
     * @param cfgChangeRecordDO 领域对象
     * @return 实体对象
     */
    CfgChangeRecordPo convertCfgChangeRecord(CfgChangeRecordDO cfgChangeRecordDO);

    /**
     * 配置变更记录领域对象转实体对象
     *
     * @param cfgChangeRecordDOList 领域对象
     * @return 实体对象
     */
    List<CfgChangeRecordPo> convertCfgChangeRecordList(List<CfgChangeRecordDO> cfgChangeRecordDOList);

    /**
     * 配置变更记录实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    CfgChangeRecordDO convertCfgChangeRecordDomain(CfgChangeRecordPo po);

    /**
     * 配置变更记录实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<CfgChangeRecordDO> convertCfgChangeRecordDomainList(List<CfgChangeRecordPo> pos);
}
