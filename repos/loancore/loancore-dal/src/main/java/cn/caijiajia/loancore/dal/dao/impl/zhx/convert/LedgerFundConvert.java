package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLedgerSeqFundPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 资金台账相关转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LedgerFundConvert {

    LedgerFundConvert INSTANCE = Mappers.getMapper(LedgerFundConvert.class);

    /**
     * 台账事件序列领域对象转实体对象
     *
     * @param ledgerSeqFundDO 领域对象
     * @return 实体对象
     */
    ClsLedgerSeqFundPo convertClsLedgerSeqFund(LedgerSeqFundDO ledgerSeqFundDO);

    /**
     * 台账事件序列领域对象转实体对象
     *
     * @param ledgerSeqFundDOList 领域对象
     * @return 实体对象
     */
    List<ClsLedgerSeqFundPo> convertClsLedgerSeqFundList(List<LedgerSeqFundDO> ledgerSeqFundDOList);

    /**
     * 台账事件序列实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    LedgerSeqFundDO convertClsLedgerSeqFundDomain(ClsLedgerSeqFundPo po);

    /**
     * 台账事件序列实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<LedgerSeqFundDO> convertClsLedgerSeqFundDomainList(List<ClsLedgerSeqFundPo> pos);
}
