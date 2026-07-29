package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanFundLogPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * loanFundLog相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanFundLogConvert {

    LoanFundLogConvert INSTANCE = Mappers.getMapper(LoanFundLogConvert.class);

    /**
     * ClsLoanFundLogPo 转 LoanFundLogDO
     *
     * @param loanFundLogPo 数据库对象
     * @return 领域对象
     */
    LoanFundLogDO convertLoanFundLogDomain(ClsLoanFundLogPo loanFundLogPo);

    /**
     * ClsLoanFundLogPo 转 LoanFundLogDO
     *
     * @param loanFundLogPoList 数据库对象
     * @return 领域对象
     */
    List<LoanFundLogDO> convertLoanFundLogDomainList(List<ClsLoanFundLogPo> loanFundLogPoList);


    /**
     * loanFundLogDO 转 ClsLoanFundLogPo
     *
     * @param loanFundLogDO 领域对象
     * @return 数据库对象
     */
    ClsLoanFundLogPo convertLoanFundLog(LoanFundLogDO loanFundLogDO);

    /**
     * loanFundLogDO 转 ClsLoanFundLogPo
     *
     * @param loanFundLogDOList 领域对象
     * @return 数据库对象
     */
    List<ClsLoanFundLogPo> convertLoanFundLogList(List<LoanFundLogDO> loanFundLogDOList);
}
