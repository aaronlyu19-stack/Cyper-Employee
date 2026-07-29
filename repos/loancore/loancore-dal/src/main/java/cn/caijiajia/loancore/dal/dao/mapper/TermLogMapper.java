package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.SubTermLogDO;
import cn.caijiajia.loancore.dal.dao.domain.TermLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubTermLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermLogEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 分期日志相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface TermLogMapper {

    TermLogMapper INSTANCE = Mappers.getMapper(TermLogMapper.class);

    /**
     * 分期日志领域对象转实体对象
     *
     * @param termLogDO 分期日志领域对象
     * @return 分期日志实体对象
     */
    ClsTermLogEntity convertTermLog(TermLogDO termLogDO);

    /**
     * 分期日志领域对象列表转实体对象列表
     *
     * @param termLogDOList 分期日志领域对象列表
     * @return 分期日志实体对象列表
     */
    List<ClsTermLogEntity> convertTermLog(List<TermLogDO> termLogDOList);

    /**
     * 分期日志实体对象转领域对象
     *
     * @param clsTermLogEntity 分期日志实体对象
     * @return 分期日志领域对象
     */
    TermLogDO convertTermLogDomain(ClsTermLogEntity clsTermLogEntity);

    /**
     * 分期日志实体对象列表转领域对象列表
     *
     * @param clsTermLogEntityList 分期日志实体对象列表
     * @return 分期日志领域对象列表
     */
    List<TermLogDO> convertTermLogDomain(List<ClsTermLogEntity> clsTermLogEntityList);

    /**
     * 分期日志子项领域对象转实体对象
     *
     * @param subTermLogDO 分期日志子项领域对象
     * @return 分期日志子项实体对象
     */
    ClsSubTermLogEntity convertSubTermLog(SubTermLogDO subTermLogDO);

    /**
     * 分期日志子项实体对象转领域对象
     *
     * @param subTermLogEntity 分期日志子项实体对象
     * @return 分期日志子项领域对象
     */
    SubTermLogDO convertSubTermLog(ClsSubTermLogEntity subTermLogEntity);

    /**
     * 分期日志子项领域对象列表转实体对象列表
     *
     * @param subTermLogDOList 分期日志子项领域对象列表
     * @return 分期日志子项实体对象列表
     */
    List<ClsSubTermLogEntity> convertSubTermLogEntity(List<SubTermLogDO> subTermLogDOList);

    /**
     * 分期日志子项实体对象列表转领域对象列表
     *
     * @param subTermLogDOList 分期日志子项实体对象列表
     * @return 分期日志子项领域对象列表
     */
    List<SubTermLogDO> convertSubTermLogDO(List<ClsSubTermLogEntity> subTermLogDOList);
}
