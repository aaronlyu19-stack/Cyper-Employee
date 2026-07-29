package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.TermTagDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermTagEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 分期标签相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface TermTagMapper {

    TermTagMapper INSTANCE = Mappers.getMapper(TermTagMapper.class);

    /**
     * 分期标签领域对象转实体对象
     *
     * @param termTagDO 分期标签领域对象
     * @return 分期标签实体对象
     */
    ClsTermTagEntity convertTermTag(TermTagDO termTagDO);

    /**
     * 分期标签领域对象列表转实体对象列表
     *
     * @param termTagDOList 分期标签领域对象列表
     * @return 分期标签实体对象列表
     */
    List<ClsTermTagEntity> convertTermTag(List<TermTagDO> termTagDOList);

    /**
     * 分期标签实体对象转领域对象
     *
     * @param clsTermTagEntity 分期标签实体对象
     * @return 分期标签领域对象
     */
    TermTagDO convertTermTagDomain(ClsTermTagEntity clsTermTagEntity);

    /**
     * 分期标签实体对象列表转领域对象列表
     *
     * @param clsTermTagEntityList 分期标签实体对象列表
     * @return 分期标签领域对象列表
     */
    List<TermTagDO> convertTermTagDomain(List<ClsTermTagEntity> clsTermTagEntityList);

    /**
     * TermTagDO对象装换
     * @param source 源对象
     * @param target 目标对象
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "billNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeTermTagDO(TermTagDO source, @MappingTarget TermTagDO target);

}
