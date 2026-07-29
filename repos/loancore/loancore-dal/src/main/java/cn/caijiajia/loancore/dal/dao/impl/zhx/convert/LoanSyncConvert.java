package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanSyncSeqDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanSyncSeqPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 借据同步序列相关转换
 * </pre>
 *
 * @author Claude Code
 * @date 2026/01/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanSyncConvert {

    LoanSyncConvert INSTANCE = Mappers.getMapper(LoanSyncConvert.class);

    /**
     * 借据同步序列领域对象转实体对象
     *
     * @param loanSyncSeqDO 领域对象
     * @return 实体对象
     */
    ClsLoanSyncSeqPo convertClsLoanSyncSeq(LoanSyncSeqDO loanSyncSeqDO);

    /**
     * 借据同步序列实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    LoanSyncSeqDO convertClsLoanSyncSeqDomain(ClsLoanSyncSeqPo po);

    /**
     * 借据同步序列实体对象列表转领域对象列表
     *
     * @param pos 实体对象列表
     * @return 领域对象列表
     */
    List<LoanSyncSeqDO> convertClsLoanSyncSeqDomain(List<ClsLoanSyncSeqPo> pos);
}
