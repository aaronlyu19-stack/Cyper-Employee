package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanTagEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 借据标签相关映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanTagMapper {

    LoanTagMapper INSTANCE = Mappers.getMapper(LoanTagMapper.class);

    /**
     * 借据标签领域对象转实体对象
     *
     * @param loanTag 借据标签领域对象
     * @return 借据标签实体对象
     */
    ClsLoanTagEntity convertLoanTag(LoanTagDO loanTag);

    /**
     * 借据标签实体对象转领域对象
     *
     * @param clsLoanTagEntity 借据标签实体对象
     * @return 借据标签领域对象
     */
    LoanTagDO convertLoanTagDomain(ClsLoanTagEntity clsLoanTagEntity);

    /**
     * 借据标签实体对象转领域对象-集合
     *
     * @param clsLoanTagEntityList 借据标签实体对象-集合
     * @return 借据标签领域对象-集合
     */
    List<LoanTagDO> convertLoanTagDomain(List<ClsLoanTagEntity> clsLoanTagEntityList);

    /**
     * LoanTagDO对象装换
     * @param source 源对象
     * @param target 目标对象
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "billNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeLoanTagDO(LoanTagDO source, @MappingTarget LoanTagDO target);

}
