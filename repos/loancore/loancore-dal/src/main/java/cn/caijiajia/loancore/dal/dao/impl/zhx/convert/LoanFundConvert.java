package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanFundPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * loanFund相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanFundConvert {

    LoanFundConvert INSTANCE = Mappers.getMapper(LoanFundConvert.class);

    /**
     * ClsLoanFundPo 转 LoanFundDO
     *
     * @param loanFundPo 数据库对象
     * @return 领域对象
     */
    LoanFundDO convertLoanFundDomain(ClsLoanFundPo loanFundPo);

    /**
     * ClsLoanFundPo 转 LoanFundDO
     *
     * @param loanFundPoList 数据库对象
     * @return 领域对象
     */
    List<LoanFundDO> convertLoanFundDomainList(List<ClsLoanFundPo> loanFundPoList);

    /**
     * loanFundDO 转 ClsLoanFundPo
     *
     * @param loanFundDO 领域对象
     * @return 数据库对象
     */
    ClsLoanFundPo convertLoanFund(LoanFundDO loanFundDO);

    /**
     * loanFundDO 转 ClsLoanFundPo
     *
     * @param loanFundDOList 领域对象
     * @return 数据库对象
     */
    List<ClsLoanFundPo> convertLoanFundList(List<LoanFundDO> loanFundDOList);
}
