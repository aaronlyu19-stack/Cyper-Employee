package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeFundDO;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 账务码相关参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/31
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanCodeMapper {

    LoanCodeMapper INSTANCE = Mappers.getMapper(LoanCodeMapper.class);

    /**
     * 账务码转换成资金账务码
     *
     * @param loanCodeDO 账务码
     * @return LoanCodeFundDO
     */
    LoanCodeFundDO convertLoanCodeFund(LoanCodeDO loanCodeDO);

    /**
     * 账务码转换成资金账务码
     *
     * @param loanCodeDOList 账务码列表
     * @return LoanCodeFundDO列表
     */
    List<LoanCodeFundDO> convertLoanCodeFund(List<LoanCodeDO> loanCodeDOList);

    LoanCodeDO convertLoanCode(LoanCodeFundDO loanCodeFundDO);

    List<LoanCodeDO> convertLoanCode(List<LoanCodeFundDO> loanCodeFundDO);
}
