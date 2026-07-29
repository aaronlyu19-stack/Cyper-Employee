package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLedgerSeqEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 台账相关转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LedgerMapper {

    LedgerMapper INSTANCE = Mappers.getMapper(LedgerMapper.class);

    /**
     * 台账事件序列领域对象转实体对象
     *
     * @param ledgerSeqDO
     * @return
     */
    ClsLedgerSeqEntity convertClsLedgerSeq(LedgerSeqDO ledgerSeqDO);

    /**
     * 台账事件序列实体对象转领域对象
     *
     * @param clsLedgerSeqEntity
     * @return
     */
    LedgerSeqDO convertClsLedgerSeqDomain(ClsLedgerSeqEntity clsLedgerSeqEntity);

    /**
     * 台账事件序列实体对象转领域对象
     *
     * @param clsLedgerSeqEntityList
     * @return
     */
    List<LedgerSeqDO> convertClsLedgerSeqDomain(List<ClsLedgerSeqEntity> clsLedgerSeqEntityList);

    LedgerSeqDO copy(LedgerSeqDO mainLedgerSeqDO);
}
