package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanRegDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanRegPo;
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
public interface LoanRegConvert {

    LoanRegConvert INSTANCE = Mappers.getMapper(LoanRegConvert.class);

    /**
     * ClsLoanRegPo 转 LoanRegDO
     *
     * @param loanRegPo 数据库对象
     * @return 领域对象
     */
    LoanRegDO convertLoanRegDomain(ClsLoanRegPo loanRegPo);

    /**
     * ClsLoanRegPo 转 LoanRegDO
     *
     * @param loanRegPoList 数据库对象
     * @return 领域对象
     */
    List<LoanRegDO> convertLoanRegDomainList(List<ClsLoanRegPo> loanRegPoList);

    /**
     * loanRegDO 转 ClsLoanRegPo
     *
     * @param loanRegDO 领域对象
     * @return 数据库对象
     */
    ClsLoanRegPo convertLoanReg(LoanRegDO loanRegDO);

    /**
     * loanRegDO 转 ClsLoanRegPo
     *
     * @param loanRegDOList 领域对象
     * @return 数据库对象
     */
    List<ClsLoanRegPo> convertLoanRegList(List<LoanRegDO> loanRegDOList);
}
