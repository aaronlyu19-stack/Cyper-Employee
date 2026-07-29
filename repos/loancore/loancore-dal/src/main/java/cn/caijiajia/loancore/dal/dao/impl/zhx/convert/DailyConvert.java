package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.KbSystemStatusPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * 日切转换
 *
 * @author zfl
 * @date 2025/3/8 15:52
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface DailyConvert {

    DailyConvert INSTANCE = Mappers.getMapper(DailyConvert.class);

    /**
     * 系统状态领域对象转实体对象
     *
     * @param systemStatus 系统状态
     * @return 系统状态Po
     */
    KbSystemStatusPo convertSystemStatus(SystemStatusDO systemStatus);

    /**
     * 系统状态实体对象转领域对象
     *
     * @param systemStatusPo 系统状态Po
     * @return 系统状态
     */
    SystemStatusDO convertSystemStatusDomain(KbSystemStatusPo systemStatusPo);
}
