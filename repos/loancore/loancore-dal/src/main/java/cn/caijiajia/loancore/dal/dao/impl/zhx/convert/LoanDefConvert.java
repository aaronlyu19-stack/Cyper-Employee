package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanDefDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanDefPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * loanDef相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanDefConvert {

    LoanDefConvert INSTANCE = Mappers.getMapper(LoanDefConvert.class);

    /**
     * ClsLoanDefPo 转 LoanDefDO
     *
     * @param loanDefPo 数据库对象
     * @return 领域对象
     */
    LoanDefDO convertLoanDefDomain(ClsLoanDefPo loanDefPo);

    /**
     * ClsLoanDefPo 转 LoanDefDO
     *
     * @param loanDefPoList 数据库对象
     * @return 领域对象
     */
    List<LoanDefDO> convertLoanDefDomainList(List<ClsLoanDefPo> loanDefPoList);

    /**
     * loanDefDO 转 ClsLoanDefPo
     *
     * @param loanDefDO 领域对象
     * @return 数据库对象
     */
    ClsLoanDefPo convertLoanDef(LoanDefDO loanDefDO);

    /**
     * loanDefDO 转 ClsLoanDefPo
     *
     * @param loanDefDOList 领域对象
     * @return 数据库对象
     */
    List<ClsLoanDefPo> convertLoanDefList(List<LoanDefDO> loanDefDOList);
}
