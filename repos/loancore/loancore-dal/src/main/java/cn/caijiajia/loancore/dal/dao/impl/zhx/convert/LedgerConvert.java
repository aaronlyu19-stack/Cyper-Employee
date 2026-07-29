package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLedgerSeqPo;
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
public interface LedgerConvert {

    LedgerConvert INSTANCE = Mappers.getMapper(LedgerConvert.class);

    /**
     * 台账事件序列领域对象转实体对象
     *
     * @param ledgerSeqDO
     * @return
     */
    ClsLedgerSeqPo convertClsLedgerSeq(LedgerSeqDO ledgerSeqDO);

    /**
     * 台账事件序列实体对象转领域对象
     *
     * @param po
     * @return
     */
    LedgerSeqDO convertClsLedgerSeqDomain(ClsLedgerSeqPo po);

    /**
     * 台账事件序列实体对象转领域对象
     *
     * @param pos
     * @return
     */
    List<LedgerSeqDO> convertClsLedgerSeqDomain(List<ClsLedgerSeqPo> pos);
}
