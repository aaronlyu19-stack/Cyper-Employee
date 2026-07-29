package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermExtPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * termExt参数映射
 *
 * @author wangzhicheng
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface TermExtConvert {
    TermExtConvert INSTANCE = Mappers.getMapper(TermExtConvert.class);

    /**
     * TermExtPo 转 TermExtDo
     *
     * @param termExtPo termExtPo
     * @return TermExtDO
     */
    TermExtDO convertTermExtDomain(ClsTermExtPo termExtPo);

    /**
     * TermExtPoList 转 TermExtDoList
     *
     * @param termExtPoList termExtPoList
     * @return TermExtDOList
     */
    List<TermExtDO> convertTermExtDomainList(List<ClsTermExtPo> termExtPoList);

    /**
     * TermExtDo 转 TermExtPo
     *
     * @param termExtDO termExtDO
     * @return TermExtPo
     */
    ClsTermExtPo convertTermExt(TermExtDO termExtDO);
}
