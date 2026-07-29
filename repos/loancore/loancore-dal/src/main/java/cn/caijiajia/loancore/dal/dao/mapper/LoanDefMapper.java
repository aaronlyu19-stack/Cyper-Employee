package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanDefDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanDefEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * loan相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanDefMapper {

    LoanDefMapper INSTANCE = Mappers.getMapper(LoanDefMapper.class);

    /**
     * 借据定义领域对象转实体对象
     *
     * @param loanDefDO 借据定义领域对象
     * @return 实体对象
     */
    ClsLoanDefEntity convertLoanDef(LoanDefDO loanDefDO);

    /**
     * 借据定义领域对象转实体对象-集合
     *
     * @param loanDefDOList 借据定义领域对象-集合
     * @return 实体对象-集合
     */
    List<ClsLoanDefEntity> convertLoanDef(List<LoanDefDO> loanDefDOList);

    /**
     * 借据定义实体对象转领域对象
     *
     * @param clsLoanDefEntity 借据定义实体对象
     * @return 领域对象
     */
    LoanDefDO convertLoanDefDomain(ClsLoanDefEntity clsLoanDefEntity);

    /**
     * 借据定义实体对象转领域对象-集合
     *
     * @param clsLoanDefEntityList 实体对象-集合
     * @return 领域对象-集合
     */
    List<LoanDefDO> convertLoanDefDomain(List<ClsLoanDefEntity> clsLoanDefEntityList);
}
