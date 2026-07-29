package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanExtDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanExtensionInfoDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanExtEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * loanExt相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanExtMapper {

    LoanExtMapper INSTANCE = Mappers.getMapper(LoanExtMapper.class);

    /**
     * 借据扩展领域对象转实体对象
     *
     * @param loanExtDO 借据定义领域对象
     * @return 实体对象
     */
    @Mappings({
            @Mapping(target = "extension", expression = "java(com.alibaba.fastjson.JSONObject.toJSONString(loanExtDO.getExtension()))"),
    })
    ClsLoanExtEntity convertLoanExt(LoanExtDO loanExtDO);

    /**
     * 借据扩展领域对象转实体对象-集合
     *
     * @param loanExtDOList 借据定义领域对象-集合
     * @return 实体对象-集合
     */
    List<ClsLoanExtEntity> convertLoanExt(List<LoanExtDO> loanExtDOList);

    /**
     * 借据扩展实体对象转领域对象
     *
     * @param clsLoanExtEntity 借据定义实体对象
     * @return 领域对象
     */

    @Mappings({
            @Mapping(target = "extension", expression = "java(com.alibaba.fastjson.JSONObject.parseObject(clsLoanExtEntity.getExtension(),cn.caijiajia.loancore.dal.dao.domain.LoanExtensionInfoDO.class))"),
    })
    LoanExtDO convertLoanExtDomain(ClsLoanExtEntity clsLoanExtEntity);

    /**
     * 借据扩展实体对象转领域对象-集合
     *
     * @param clsLoanExtEntityList 实体对象-集合
     * @return 领域对象-集合
     */
    List<LoanExtDO> convertLoanExtDomain(List<ClsLoanExtEntity> clsLoanExtEntityList);

    /**
     * 拷贝实体对象
     *
     * @param source 源实体对象
     * @return 目标实体对象
     */
     @Mappings({
            @Mapping(target = "extension", expression = "java(copyLoanExtensionInfoDO(source.getExtension()))"),
    })
    LoanExtDO copyLoanExtDO(LoanExtDO source);

    LoanExtensionInfoDO copyLoanExtensionInfoDO(LoanExtensionInfoDO source);
}
