package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanRegDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanRegEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * loanReg相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanRegMapper {

    LoanRegMapper INSTANCE = Mappers.getMapper(LoanRegMapper.class);

    /**
     * loanRegDO 转 loanRegEntity
     *
     * @param loanRegDO loanReg领域对象
     * @return loanReg数据库对象
     */
    ClsLoanRegEntity convertLoanReg(LoanRegDO loanRegDO);

    /**
     * loanRegEntityList 转 loanRegDomainList
     *
     * @param clsLoanRegEntityList loanReg数据库对象列表
     * @return loanReg领域对象列表
     */
    List<LoanRegDO> convertLoanRegDomain(List<ClsLoanRegEntity> clsLoanRegEntityList);

    /**
     * loanRegEntity 转 loanRegDO
     *
     * @param clsLoanRegEntity loanReg数据库对象
     * @return loanReg领域对象
     */
    LoanRegDO convertLoanRegDomain(ClsLoanRegEntity clsLoanRegEntity);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "billNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeLoanRegDO(LoanRegDO source, @MappingTarget LoanRegDO target);

}
