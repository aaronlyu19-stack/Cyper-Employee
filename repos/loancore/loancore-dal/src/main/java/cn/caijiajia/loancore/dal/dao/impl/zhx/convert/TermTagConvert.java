package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.TermTagDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermTagPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * TermTagConvert
 * @description: TermTagConvert
 * @author: zfl
 * @create: 2025-08-21 11:05
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface TermTagConvert {
    public static TermTagConvert INSTANCE = Mappers.getMapper(TermTagConvert.class);

    /**
     * 期供标签领域对象转实体对象
     *
     * @param termTag 期供标签领域对象
     * @return 期供标签实体对象
     */
    ClsTermTagPo convertTermTagPo(TermTagDO termTag);

    /**
     * 期供标签实体对象转领域对象
     *
     * @param termTagPo 期供标签实体对象
     * @return 期供标签领域对象
     */
    TermTagDO convertTermTagDo(ClsTermTagPo termTagPo);

    /**
     * 期供标签实体对象列表转领域对象列表
     *
     * @param termTagList 期供标签实体对象列表
     * @return 期供标签领域对象列表
     */
    List<ClsTermTagPo> convertTermTagPo(List<TermTagDO> termTagList);

    /**
     * 期供标签实体对象列表转领域对象列表
     *
     * @param termTagList 期供标签实体对象列表
     * @return 期供标签领域对象列表
     */
    List<TermTagDO> convertTermTagDo(List<ClsTermTagPo> termTagList);
}
