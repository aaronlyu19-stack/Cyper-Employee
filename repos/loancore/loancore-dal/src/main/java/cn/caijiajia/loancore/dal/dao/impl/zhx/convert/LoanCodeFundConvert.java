package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanCodeFundPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 资金账务码转换
 *
 * @author zfl
 * @date 2025/3/16 15:24
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanCodeFundConvert {
    LoanCodeFundConvert INSTANCE = Mappers.getMapper(LoanCodeFundConvert.class);

    /**
     * 资金账务码转换
     *
     * @param loanCodeFundPo 数据库对象
     * @return 领域对象
     */
    LoanCodeFundDO convertLoanCodeFundDomain(LoanCodeFundPo loanCodeFundPo);

    /**
     * 资金账务码转换
     *
     * @param loanCodeFundPoList 数据库对象
     * @return 领域对象
     */
    List<LoanCodeFundDO> convertLoanCodeFundDomainList(List<LoanCodeFundPo> loanCodeFundPoList);

    /**
     * 资金账务码转换
     *
     * @param loanCodeFundDO 领域对象
     * @return 数据库对象
     */
    LoanCodeFundPo convertLoanCodeFund(LoanCodeFundDO loanCodeFundDO);

    /**
     * 资金账务码转换
     *
     * @param loanCodeFundDO 领域对象
     * @return 数据库对象
     */
    LoanCodeFundDO copyLoanCode(LoanCodeFundDO loanCodeFundDO);

    /**
     * 资金账务码转换
     *
     * @param loanCodeFundDOList 领域对象
     * @return 数据库对象
     */
    List<LoanCodeFundPo> convertLoanCodeFundList(List<LoanCodeFundDO> loanCodeFundDOList);
}
