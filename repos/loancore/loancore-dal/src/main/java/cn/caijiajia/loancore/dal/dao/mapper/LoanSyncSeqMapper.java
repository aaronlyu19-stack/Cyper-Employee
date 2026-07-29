package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanSyncSeqDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanSyncSeqEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 借据同步序列映射器
 * </pre>
 *
 * @author Claude Code
 * @date 2026/01/20
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanSyncSeqMapper {

    LoanSyncSeqMapper INSTANCE = Mappers.getMapper(LoanSyncSeqMapper.class);

    /**
     * 借据同步序列DO转Entity
     *
     * @param loanSyncSeqDO 借据同步序列领域对象
     * @return 借据同步序列实体
     */
    LoanSyncSeqEntity convertLoanSyncSeq(LoanSyncSeqDO loanSyncSeqDO);

    /**
     * 借据同步序列Entity转DO
     *
     * @param loanSyncSeqEntity 借据同步序列实体
     * @return 借据同步序列领域对象
     */
    LoanSyncSeqDO convertLoanSyncSeqDomain(LoanSyncSeqEntity loanSyncSeqEntity);
}
