package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanCodeConfigEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanCodeEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 账务码配置Mapper
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanCodeMapper {

    LoanCodeMapper INSTANCE = Mappers.getMapper(LoanCodeMapper.class);

    /**
     * 账务码配置实体转DO
     *
     * @param loanCodeConfigEntityList 账务码配置
     * @return 账务码配置领域对象
     */
    List<LoanCodeConfigDO> convertLoanCodeConfigDomain(List<LoanCodeConfigEntity> loanCodeConfigEntityList);

    @Mappings({
            @Mapping(target = "targetAmtType", source = "targetAmtType"),
            @Mapping(target = "condition", source = "condition")
    })
    LoanCodeConfigDO convertLoanCodeConfigDomain(LoanCodeConfigEntity loanCodeConfigEntity);

    /**
     * 账务码配置DO转实体
     *
     * @param loanCodeConfigDO 账务码配置领域对象
     * @return 账务码配置
     */
    @Mappings({
            @Mapping(target = "targetAmtType", source = "targetAmtType"),
            @Mapping(target = "condition", source = "condition")
    })
    LoanCodeConfigEntity convertLoanCodeConfig(LoanCodeConfigDO loanCodeConfigDO);

    /**
     * 账务码领域对象转实体对象-集合
     *
     * @param loanCodeDOList 账务码领域对象
     * @return 账务码实体对象
     */
    List<LoanCodeEntity> convertLoanCode(List<LoanCodeDO> loanCodeDOList);

    /**
     * 账务码实体对象转领域对象-集合
     * @param loanCodeDOList
     * @return
     */
    List<LoanCodeDO> convertLoanCodeDO(List<LoanCodeEntity> loanCodeDOList);


    @Mappings({
            @Mapping(target = "componentList", ignore = true),
            @Mapping(target = "statusComponentList", ignore = true),
            @Mapping(target = "targetAmtTypeMap", ignore = true)
    })
    void mergeCodeConfig(LoanCodeConfigDO source, @MappingTarget LoanCodeConfigDO target);

}
