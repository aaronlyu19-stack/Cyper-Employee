package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanCodePo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 账务码相关转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanCodeConvert {

    LoanCodeConvert INSTANCE = Mappers.getMapper(LoanCodeConvert.class);

    /**
     * 账务配置领域对象转实体对象
     *
     * @param loanCodeDO 领域对象
     * @return 实体对象
     */
    LoanCodePo convertLoanCode(LoanCodeDO loanCodeDO);

    /**
     * copyLoanCode
     *
     * @param loanCodeDO 领域对象
     * @return 实体对象
     */
    LoanCodeDO copyLoanCode(LoanCodeDO loanCodeDO);

    /**
     * 账务配置领域对象转实体对象
     *
     * @param loanCodeDOList 领域对象
     * @return 实体对象
     */
    List<LoanCodePo> convertLoanCodeList(List<LoanCodeDO> loanCodeDOList);

    /**
     * 账务配置实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    LoanCodeDO convertLoanCodeDomain(LoanCodePo po);

    /**
     * 账务配置实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<LoanCodeDO> convertLoanCodeDomainList(List<LoanCodePo> pos);
}
