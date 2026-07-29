package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.TermExtLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermExtLogEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 分期扩展日志相关参数映射
 * </pre>
 *
 * @author wangzhicheng
 * @date 2026/1/4
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface TermExtLogMapper {

    TermExtLogMapper INSTANCE = Mappers.getMapper(TermExtLogMapper.class);

    /**
     * 分期扩展日志领域对象转实体对象
     *
     * @param termExtLogDO 分期扩展日志领域对象
     * @return 分期扩展日志实体对象
     */
    ClsTermExtLogEntity convertTermExtLog(TermExtLogDO termExtLogDO);

    /**
     * 分期扩展日志领域对象列表转实体对象列表
     *
     * @param termExtLogDOList 分期扩展日志领域对象列表
     * @return 分期扩展日志实体对象列表
     */
    List<ClsTermExtLogEntity> convertTermExtLog(List<TermExtLogDO> termExtLogDOList);

    /**
     * 分期扩展日志实体对象转领域对象
     *
     * @param clsTermExtLogEntity 分期扩展日志实体对象
     * @return 分期扩展日志领域对象
     */
    TermExtLogDO convertTermExtLogDomain(ClsTermExtLogEntity clsTermExtLogEntity);

    /**
     * 分期扩展日志实体对象列表转领域对象列表
     *
     * @param clsTermExtLogEntityList 分期扩展日志实体对象列表
     * @return 分期扩展日志领域对象列表
     */
    List<TermExtLogDO> convertTermExtLogDomain(List<ClsTermExtLogEntity> clsTermExtLogEntityList);
}
