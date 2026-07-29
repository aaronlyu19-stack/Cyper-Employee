package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermExtEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 分期扩展相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface TermExtMapper {

    TermExtMapper INSTANCE = Mappers.getMapper(TermExtMapper.class);

    /**
     * 分期日志领域对象转实体对象
     *
     * @param termExtDO 分期日志领域对象
     * @return 分期日志实体对象
     */
    ClsTermExtEntity convertTermExt(TermExtDO termExtDO);

    /**
     * 分期日志领域对象列表转实体对象列表
     *
     * @param termExtDOList 分期日志领域对象列表
     * @return 分期日志实体对象列表
     */
    List<ClsTermExtEntity> convertTermExt(List<TermExtDO> termExtDOList);

    /**
     * 分期日志实体对象转领域对象
     *
     * @param clsTermExtEntity 分期日志实体对象
     * @return 分期日志领域对象
     */
    TermExtDO convertTermExtDomain(ClsTermExtEntity clsTermExtEntity);

    /**
     * 分期日志实体对象列表转领域对象列表
     *
     * @param clsTermExtEntityList 分期日志实体对象列表
     * @return 分期日志领域对象列表
     */
    List<TermExtDO> convertTermExtDomain(List<ClsTermExtEntity> clsTermExtEntityList);
}
