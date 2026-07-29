package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.CfgProductDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgProductPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 产品配置相关转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface CfgProductConvert {

    CfgProductConvert INSTANCE = Mappers.getMapper(CfgProductConvert.class);

    /**
     * 产品配置领域对象转实体对象
     *
     * @param cfgProductDO 领域对象
     * @return 实体对象
     */
    CfgProductPo convertCfgProduct(CfgProductDO cfgProductDO);

    /**
     * 产品配置领域对象转实体对象
     *
     * @param cfgProductDOList 领域对象
     * @return 实体对象
     */
    List<CfgProductPo> convertCfgProductList(List<CfgProductDO> cfgProductDOList);

    /**
     * 产品配置实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    CfgProductDO convertCfgProductDomain(CfgProductPo po);

    /**
     * 产品配置实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<CfgProductDO> convertCfgProductDomainList(List<CfgProductPo> pos);
}
