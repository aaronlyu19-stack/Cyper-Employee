package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanCodeConfigPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 账务码配置相关转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanCodeConfigConvert {

    LoanCodeConfigConvert INSTANCE = Mappers.getMapper(LoanCodeConfigConvert.class);

    /**
     * 账务配置领域对象转实体对象
     *
     * @param loanCodeConfigDO 领域对象
     * @return 实体对象
     */
    LoanCodeConfigPo convertLoanCodeConfig(LoanCodeConfigDO loanCodeConfigDO);

    /**
     * 账务配置领域对象转实体对象
     *
     * @param loanCodeConfigDOList 领域对象
     * @return 实体对象
     */
    List<LoanCodeConfigPo> convertLoanCodeConfigList(List<LoanCodeConfigDO> loanCodeConfigDOList);

    /**
     * 账务配置实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    LoanCodeConfigDO convertLoanCodeConfigDomain(LoanCodeConfigPo po);

    /**
     * 账务配置实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<LoanCodeConfigDO> convertLoanCodeConfigDomainList(List<LoanCodeConfigPo> pos);
}
