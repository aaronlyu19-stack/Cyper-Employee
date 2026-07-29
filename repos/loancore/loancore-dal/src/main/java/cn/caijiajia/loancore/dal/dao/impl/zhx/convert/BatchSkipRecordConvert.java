package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.BatchSkipRecordDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.BatchSkipRecordPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * BatchSkipRecordConvert
 *
 * @author wangzhicheng
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface BatchSkipRecordConvert {
    BatchSkipRecordConvert INSTANCE = Mappers.getMapper(BatchSkipRecordConvert.class);

    /**
     * convertBatchSkipRecordPoList
     *
     * @param batchSkipRecordDOList 领域对象
     * @return 数据库对象
     */
    List<BatchSkipRecordPo> convertBatchSkipRecordPoList(List<BatchSkipRecordDO> batchSkipRecordDOList);
}
