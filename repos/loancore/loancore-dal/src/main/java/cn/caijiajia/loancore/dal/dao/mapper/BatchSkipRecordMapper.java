package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.BatchSkipRecordDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.BatchSkipRecordEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 跑批丢弃记录转换层
 * @author zfl
 * @date 2024/10/30 18:10
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface BatchSkipRecordMapper {

    BatchSkipRecordMapper INSTANCE = Mappers.getMapper(BatchSkipRecordMapper.class);

    BatchSkipRecordEntity convertBatchSkipRecordEntity (BatchSkipRecordDO batchSkipRecordDO);

    BatchSkipRecordDO convertBatchSkipRecordDO(BatchSkipRecordEntity entity);

    List<BatchSkipRecordDO> convertBatchSkipRecordDOList(List<BatchSkipRecordEntity> entityList);

    List<BatchSkipRecordEntity> convertBatchSkipRecordEntityList (List<BatchSkipRecordDO> batchSkipRecordDOList);
}
