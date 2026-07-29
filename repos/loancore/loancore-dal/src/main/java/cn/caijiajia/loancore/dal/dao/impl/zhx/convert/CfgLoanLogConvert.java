package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.CfgLoanLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgLoanLogPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 账务配置日志相关转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface CfgLoanLogConvert {

    CfgLoanLogConvert INSTANCE = Mappers.getMapper(CfgLoanLogConvert.class);

    /**
     * 账务配置日志领域对象转实体对象
     *
     * @param cfgLoanLogDO 领域对象
     * @return 实体对象
     */
    CfgLoanLogPo convertCfgLoanLog(CfgLoanLogDO cfgLoanLogDO);

    /**
     * 账务配置日志领域对象转实体对象
     *
     * @param cfgLoanLogDOList 领域对象
     * @return 实体对象
     */
    List<CfgLoanLogPo> convertCfgLoanLogList(List<CfgLoanLogDO> cfgLoanLogDOList);

    /**
     * 账务配置日志实体对象转领域对象
     *
     * @param po 实体对象
     * @return 领域对象
     */
    CfgLoanLogDO convertCfgLoanLogDomain(CfgLoanLogPo po);

    /**
     * 账务配置日志实体对象转领域对象
     *
     * @param pos 实体对象
     * @return 领域对象
     */
    List<CfgLoanLogDO> convertCfgLoanLogDomainList(List<CfgLoanLogPo> pos);
}
