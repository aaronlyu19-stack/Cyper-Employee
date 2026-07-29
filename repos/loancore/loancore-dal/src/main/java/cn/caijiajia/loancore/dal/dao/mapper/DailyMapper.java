package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.KbSystemStatusEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 日切相关转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface DailyMapper {

    DailyMapper INSTANCE = Mappers.getMapper(DailyMapper.class);

    /**
     * 系统状态领域对象转实体对象
     *
     * @param systemStatus
     * @return
     */
    KbSystemStatusEntity convertSystemStatus(SystemStatusDO systemStatus);

    /**
     * 系统状态实体对象转领域对象
     *
     * @param systemStatusEntity
     * @return
     */
    SystemStatusDO convertSystemStatusDomain(KbSystemStatusEntity systemStatusEntity);
}
