package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanLogPo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * loanLog相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanLogConvert {

    LoanLogConvert INSTANCE = Mappers.getMapper(LoanLogConvert.class);

    /**
     * ClsLoanLogPo 转 LoanLogDO
     *
     * @param loanLogPo 数据库对象
     * @return 领域对象
     */
    @Mapping(target = "lendingDate", source = "withdrawDate")
    LoanLogDO convertLoanLogDomain(ClsLoanLogPo loanLogPo);

    /**
     * ClsLoanLogPo 转 LoanLogDO
     *
     * @param loanLogPoList 数据库对象
     * @return 领域对象
     */
    List<LoanLogDO> convertLoanLogDomainList(List<ClsLoanLogPo> loanLogPoList);


    /**
     * loanLogDO 转 ClsLoanLogPo
     *
     * @param loanLogDO 领域对象
     * @return 数据库对象
     */
    @Mapping(target = "withdrawDate", source = "lendingDate")
    ClsLoanLogPo convertLoanLog(LoanLogDO loanLogDO);

    /**
     * loanLogDO 转 ClsLoanLogPo
     *
     * @param loanLogDOList 领域对象
     * @return 数据库对象
     */
    List<ClsLoanLogPo> convertLoanLogList(List<LoanLogDO> loanLogDOList);
}
