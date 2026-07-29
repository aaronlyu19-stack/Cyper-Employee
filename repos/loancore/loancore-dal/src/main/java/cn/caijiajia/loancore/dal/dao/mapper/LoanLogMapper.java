package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubLoanLogEntity;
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
public interface LoanLogMapper {

    LoanLogMapper INSTANCE = Mappers.getMapper(LoanLogMapper.class);

    /**
     * 借据日志领域对象转实体对象
     *
     * @param loanLogDO 借据日志领域对象
     * @return 实体对象
     */
    ClsLoanLogEntity convertLoanLog(LoanLogDO loanLogDO);

    /**
     * 借据日志领域对象转实体对象-集合
     *
     * @param loanLogDOList 借据日志领域对象-集合
     * @return 实体对象-集合
     */
    List<ClsLoanLogEntity> convertLoanLog(List<LoanLogDO> loanLogDOList);

    /**
     * 借据日志实体对象转领域对象
     *
     * @param clsLoanLogEntity 借据日志实体对象
     * @return 借据日志领域对象
     */
    LoanLogDO convertLoanLogDomain(ClsLoanLogEntity clsLoanLogEntity);

    /**
     * 借据日志实体对象转领域对象-集合
     *
     * @param clsLoanLogEntityList 借据日志实体对象-集合
     * @return 借据日志领域对象-集合
     */
    List<LoanLogDO> convertLoanLogDomain(List<ClsLoanLogEntity> clsLoanLogEntityList);

    /**
     * 子借据日志领域对象转实体对象
     *
     * @param subLoanLogDO 子借据日志领域对象
     * @return 实体对象
     */
    ClsSubLoanLogEntity convertSubLoanLog(SubLoanLogDO subLoanLogDO);

    /**
     * 子借据日志领域对象转实体对象-集合
     *
     * @param subLoanLogEntity 子借据日志领域对象-集合
     * @return 实体对象-集合
     */
    SubLoanLogDO convertSubLoanLog(ClsSubLoanLogEntity subLoanLogEntity);

    /**
     * 子借据日志实体对象转领域对象
     *
     * @param subLoanLogDOList 子借据日志实体对象
     * @return 子借据日志领域对象
     */
    List<ClsSubLoanLogEntity> convertSubLoanLogEntity(List<SubLoanLogDO> subLoanLogDOList);

    /**
     * 子借据日志实体对象转领域对象-集合
     *
     * @param clsSubLoanLogEntityList 子借据日志实体对象-集合
     * @return 子借据日志领域对象-集合
     */
    List<SubLoanLogDO> convertSubLoanLogDo(List<ClsSubLoanLogEntity> clsSubLoanLogEntityList);
}
