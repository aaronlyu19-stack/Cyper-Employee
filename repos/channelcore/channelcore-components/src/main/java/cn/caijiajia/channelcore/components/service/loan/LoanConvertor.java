package cn.caijiajia.channelcore.components.service.loan;

import cn.caijiajia.channelcore.components.domain.loan.LoanLogBO;
import cn.caijiajia.channelcore.components.domain.loan.LoanSyncBO;
import cn.caijiajia.channelcore.components.domain.loan.TermExtLogBO;
import cn.caijiajia.channelcore.components.domain.loan.TermLogBO;
import cn.caijiajia.channelcore.repository.entity.LoanSyncRecord;
import cn.caijiajia.channelcore.req.LoanSyncRequest;
import cn.caijiajia.channelcore.resp.LoanSyncResponse;
import cn.caijiajia.channelcore.vo.LoanLogVO;
import cn.caijiajia.channelcore.vo.TermExtLogVO;
import cn.caijiajia.channelcore.vo.TermLogVO;
import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermExtLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.req.LoanSyncReq;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * <pre>
 * 账务对接外部接口转换器
 * 负责账务同步相关的对象转换，包括：
 * 1. Request/Response 与 BO 之间的转换
 * 2. BO 与外部接口 DTO 之间的转换
 * 3. BO 与数据库实体之间的转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Mapper(
        componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface LoanConvertor {

    // ==================== Request/Response 转换 ====================

    /**
     * 请求对象转换 Request -> BO
     *
     * @param loanSyncRequest 账务同步请求对象
     * @return 账务同步业务对象
     */
    @Mapping(target = "openId", source = "channelUid")
    @Mapping(target = "uid", ignore = true)
    @Mapping(target = "orderNo", ignore = true)
    @Mapping(target = "lendSerial", ignore = true)
    @Mapping(target = "loanSyncStatus", ignore = true)
    @Mapping(target = "code", ignore = true)
    @Mapping(target = "msg", ignore = true)
    @Mapping(target = "errorEnum", ignore = true)
    @Mapping(target = "errorMessage", ignore = true)
    @Mapping(target = "commonParam", ignore = true)
    @Mapping(target = "bizKey", ignore = true)
    LoanSyncBO convertLoanSyncBO(LoanSyncRequest loanSyncRequest);

    /**
     * 响应对象转换 BO -> Response
     *
     * @param loanSyncBO 账务同步业务对象
     * @return 账务同步响应对象
     */
    @Mapping(target = "status", source = "loanSyncStatus")
    @Mapping(target = "code", source = "code")
    @Mapping(target = "msg", source = "msg")
    LoanSyncResponse convertLoanSyncResp(LoanSyncBO loanSyncBO);

    // ==================== VO 转换 ====================

    /**
     * 借据变更日志转换 VO -> BO
     *
     * @param loanLogVO 借据变更日志VO
     * @return 借据变更日志BO
     */
    @Mapping(target = "orderNo", ignore = true)
    @Mapping(target = "uid", ignore = true)
    @Mapping(target = "bankCardId", ignore = true)
    LoanLogBO convertLoanLogVO(LoanLogVO loanLogVO);

    /**
     * 分期变更日志转换 VO -> BO
     *
     * @param termLogVO 分期变更日志VO
     * @return 分期变更日志BO
     */
    @Mapping(target = "orderNo", ignore = true)
    @Mapping(target = "uid", ignore = true)
    TermLogBO convertTermLogVO(TermLogVO termLogVO);

    /**
     * 分期扩展变更日志转换 VO -> BO
     *
     * @param termExtLogVO 分期扩展变更日志VO
     * @return 分期扩展变更日志BO
     */
    @Mapping(target = "orderNo", ignore = true)
    @Mapping(target = "uid", ignore = true)
    TermExtLogBO convertTermExtLogVO(TermExtLogVO termExtLogVO);

    /**
     * 分期变更日志列表转换 VO -> BO
     *
     * @param termLogVOs 分期变更日志VO列表
     * @return 分期变更日志BO列表
     */
    List<TermLogBO> convertTermLogVOList(List<TermLogVO> termLogVOs);

    /**
     * 分期扩展变更日志列表转换 VO -> BO
     *
     * @param termExtLogVOs 分期扩展变更日志VO列表
     * @return 分期扩展变更日志BO列表
     */
    List<TermExtLogBO> convertTermExtLogVOList(List<TermExtLogVO> termExtLogVOs);

    // ==================== 数据库实体转换 ====================

    /**
     * 账务同步记录转换 BO -> Entity
     * <p>用于将业务对象持久化到数据库</p>
     *
     * @param loanSyncBO 账务同步业务对象
     * @return 账务同步记录实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cuid", source = "openId")
    @Mapping(target = "syncStatus", expression = "java(loanSyncBO.getLoanSyncStatus() != null ? loanSyncBO.getLoanSyncStatus().name() : null)")
    @Mapping(target = "loanSyncInfo", expression = "java(serializeLoanSyncInfo(loanSyncBO))")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    LoanSyncRecord convertLoanSyncRecord(LoanSyncBO loanSyncBO);

    // ==================== 外部接口转换 ====================

    /**
     * 账务同步请求转换 BO -> DTO
     * <p>用于调用数禾 loancore 账务同步接口</p>
     *
     * @param loanSyncBO 账务同步业务对象
     * @return 数禾账务同步请求对象
     */
    @Mapping(target = "lendBizSerial", source = "lendSerial")
    @Mapping(target = "billNo", source = "orderNo")
    @Mapping(target = "shEventId", source = "channelLoanEventId")
    @Mapping(target = "loanLog", source = "loanLog")
    @Mapping(target = "termLogs", source = "termLogs")
    @Mapping(target = "termExtLogs", source = "termExtLogs")
    LoanSyncReq convertLoanSyncReq(LoanSyncBO loanSyncBO);

    /**
     * 借据变更日志转换 BO -> DTO
     * <p>用于数禾接口调用</p>
     *
     * @param loanLogBO 借据变更日志BO
     * @return 数禾借据变更日志DTO
     */
    @Mapping(target = "billNo", source = "orderNo")
    LoanLogDTO convertLoanLog(LoanLogBO loanLogBO);

    /**
     * 分期变更日志转换 BO -> DTO
     * <p>用于数禾接口调用</p>
     *
     * @param termLogBO 分期变更日志BO
     * @return 数禾分期变更日志DTO
     */
    @Mapping(target = "billNo", source = "orderNo")
    @Mapping(target = "termId", ignore = true)
    TermLogDTO convertTermLog(TermLogBO termLogBO);

    /**
     * 分期扩展变更日志转换 BO -> DTO
     * <p>用于数禾接口调用</p>
     *
     * @param termExtLogBO 分期扩展变更日志BO
     * @return 数禾分期扩展变更日志DTO
     */
    @Mapping(target = "billNo", source = "orderNo")
    @Mapping(target = "termId", ignore = true)
    TermExtLogDTO convertTermExtLog(TermExtLogBO termExtLogBO);

    /**
     * 分期变更日志列表转换 BO -> DTO
     *
     * @param termLogBOs 分期变更日志BO列表
     * @return 数禾分期变更日志DTO列表
     */
    List<TermLogDTO> convertTermLogList(List<TermLogBO> termLogBOs);

    /**
     * 分期扩展变更日志列表转换 BO -> DTO
     *
     * @param termExtLogBOs 分期扩展变更日志BO列表
     * @return 数禾分期扩展变更日志DTO列表
     */
    List<TermExtLogDTO> convertTermExtLogList(List<TermExtLogBO> termExtLogBOs);

    // ==================== 辅助方法 ====================

    /**
     * 序列化账务同步信息
     * <p>将关键业务信息序列化为 JSON 字符串存储到数据库</p>
     *
     * @param loanSyncBO 账务同步业务对象
     * @return JSON 字符串
     */
    @Named("serializeLoanSyncInfo")
    default String serializeLoanSyncInfo(LoanSyncBO loanSyncBO) {
        if (loanSyncBO == null) {
            return null;
        }
        try {
            return com.alibaba.fastjson.JSON.toJSONString(loanSyncBO);
        } catch (Exception e) {
            return null;
        }
    }
}

