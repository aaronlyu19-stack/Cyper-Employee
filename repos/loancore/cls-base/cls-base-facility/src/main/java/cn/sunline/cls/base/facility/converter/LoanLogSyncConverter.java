package cn.sunline.cls.base.facility.converter;

import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermExtLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExtLog;
import cn.sunline.cls.infrastructure.shared.model.ClsTermLog;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 账务流水同步对象转换
 * </pre>
 *
 * @author wangzhicheng
 * @date 2025/12/26
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LoanLogSyncConverter {

    LoanLogSyncConverter INSTANCE = Mappers.getMapper(LoanLogSyncConverter.class);

    /**
     * ClsLoanLog转换为LoanLogDTO
     *
     * @param clsLoanLog CLS借据日志
     * @return 借据日志DTO
     */
    @Mapping(target = "loanTerm", source = "initTerm")
    @Mapping(target = "transDate", source = "createdAt")
    @Mapping(target = "bankCardId", ignore = true)
    @Mapping(target = "lendPurpose", ignore = true)
    @Mapping(target = "adjustTerm", ignore = true)
    @Mapping(target = "isJointLoan", ignore = true)
    @Mapping(target = "whetherAmc", ignore = true)
    @Mapping(target = "amcCompany", ignore = true)
    @Mapping(target = "collaborativeEntity", ignore = true)
    LoanLogDTO toLoanLogDTO(ClsLoanLog clsLoanLog);

    /**
     * ClsTermLog转换为TermLogDTO
     *
     * @param clsTermLog CLS分期日志
     * @return 分期日志DTO
     */
    @Mapping(target = "transTime", source = "createdAt")
    @Mapping(target = "batchNo", ignore = true)
    @Mapping(target = "payChannel", ignore = true)
    TermLogDTO toTermLogDTO(ClsTermLog clsTermLog);

    /**
     * ClsTermLog列表转换为TermLogDTO列表
     *
     * @param clsTermLogs CLS分期日志列表
     * @return 分期日志DTO列表
     */
    List<TermLogDTO> toTermLogDTOList(List<ClsTermLog> clsTermLogs);

    /**
     * ClsTermExtLog转换为TermExtLogDTO
     *
     * @param clsTermExtLog CLS分期扩展日志
     * @return 分期扩展日志DTO
     */
    TermExtLogDTO toTermExtLogDTO(ClsTermExtLog clsTermExtLog);

    /**
     * ClsTermExtLog列表转换为TermExtLogDTO列表
     *
     * @param clsTermExtLogs CLS分期扩展日志列表
     * @return 分期扩展日志DTO列表
     */
    List<TermExtLogDTO> toTermExtLogDTOList(List<ClsTermExtLog> clsTermExtLogs);
}
