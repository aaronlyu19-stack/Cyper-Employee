package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.DataMigrateDetailPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.DataMigrateTaskPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * DataMigrateConvert
 *
 * @author zfl
 * @date 2025/3/20 14:27
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface DataMigrateConvert {

    DataMigrateConvert INSTANCE = Mappers.getMapper(DataMigrateConvert.class);

    DataMigrateDetailDO convertDataMigrateDetailDO(DataMigrateDetailPo dataMigrateDetailPo);

    List<DataMigrateDetailDO> convertDataMigrateDetailDO(List<DataMigrateDetailPo> dataMigrateDetailPos);

    DataMigrateDetailPo convertDataMigrateDetailPo(DataMigrateDetailDO dataMigrateDetailDos);

    List<DataMigrateDetailPo> convertDataMigrateDetailPo(List<DataMigrateDetailDO> dataMigrateDetailDos);

    DataMigrateTaskDO convertDataMigrateTaskDO(DataMigrateTaskPo dataMigrateDetailPo);

    List<DataMigrateTaskDO> convertDataMigrateTaskDO(List<DataMigrateTaskPo> dataMigrateDetailPos);

    DataMigrateTaskPo convertDataMigrateTaskPo(DataMigrateTaskDO dataMigrateTaskDO);

    List<DataMigrateTaskPo> convertDataMigrateTaskPo(List<DataMigrateTaskDO> dataMigrateTaskDOS);


}
