package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermExtLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.req.LoanSyncReq;
import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 账务流水同步相关参数转换
 *
 * @author wangzhicheng
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class,
        imports = {cn.caijiajia.loancore.function.util.BigDecimalUtil.class})
public interface LoanSyncMapper {

    LoanSyncMapper INSTANCE = Mappers.getMapper(LoanSyncMapper.class);

    /**
     * LoanSyncReq转换为LoanLogSyncTaskDO
     *
     * @param req 账务流水同步请求
     * @return 借据日志同步任务DO
     */
    @Mapping(target = "shEventId", source = "req.shEventId")
    @Mapping(target = "handleStatus", constant = "INIT")
    @Mapping(target = "shardTotal", source = "shardTotal")
    @Mapping(target = "termLog", source = "req.termLogs")
    @Mapping(target = "termExtLog", source = "req.termExtLogs")
    LoanLogSyncTaskDO convertToLoanLogSyncTaskDO(LoanSyncReq req, Integer shardTotal);

    /**
     * 在映射完成后，统一设置adjustId
     *
     * @param loanLogSyncTaskDO 映射后的领域对象
     * @param req 源请求对象
     */
    @AfterMapping
    default void afterConvertToLoanLogSyncTaskDO(@MappingTarget LoanLogSyncTaskDO loanLogSyncTaskDO, LoanSyncReq req) {
        // 计算adjustId值
        String adjustId = req.getLendBizSerial() != null && !req.getLendBizSerial().isEmpty()
                ? req.getLendBizSerial()
                : (req.getLoanLog() != null ? req.getLoanLog().getAdjustId() : null);

        // 设置LoanLogSyncTaskDO的adjustId
        loanLogSyncTaskDO.setAdjustId(adjustId);
        // 设置loanLog的adjustId
        loanLogSyncTaskDO.getLoanLog().setAdjustId(adjustId);

        // 为termLog列表中的每个元素设置adjustId
        List<TermLogDTO> termLogs = loanLogSyncTaskDO.getTermLog();
        if (termLogs != null && !termLogs.isEmpty()) {
            for (TermLogDTO termLog : termLogs) {
                termLog.setAdjustId(adjustId);
            }
        }

        // 为termExtLog列表中的每个元素设置adjustId
        List<TermExtLogDTO> termExtLogs = loanLogSyncTaskDO.getTermExtLog();
        if (termExtLogs != null && !termExtLogs.isEmpty()) {
            for (TermExtLogDTO termExtLog : termExtLogs) {
                termExtLog.setAdjustId(adjustId);
            }
        }
    }

    LogIncomeContext convertContext(LoanLogSyncTaskDO loanLogSyncTaskDO);

    /**
     * convertLoanBO
     * @param loanLogDTO loanLogDTO
     * @return LoanBO
     */
    @Mapping(target = "billNo", source = "billNo")
    @Mapping(target = "assetId", source = "assetId")
    @Mapping(target = "productCd", source = "productCd")
    @Mapping(target = "channel", source = "channel")
    @Mapping(target = "cutOverDueStage", source = "postCutdayExceedStatus")
    LoanBO convertLoanBO(LoanLogDTO loanLogDTO);

    /**
     * TermLogDTO转TermBO
     *
     * @param termLogDTO termLogDTO
     * @return TermBO
     */
    @Named("convertTermBO")
    @Mappings({
            @Mapping(target = "cycleDays", ignore = true),
            @Mapping(target = "originPrincipal", source = "postOrigSchdPrin"),
            @Mapping(target = "originInterest", source = "postOrigSchdInt"),
            @Mapping(target = "originGuaranteeFee", source = "postOrigSchdGuarFee"),
            @Mapping(target = "originPenalty", source = "postOrigSchdPen"),
            @Mapping(target = "principal", source = "postSchdTotalPrin"),
            @Mapping(target = "interest", source = "postSchdTotalInt"),
            @Mapping(target = "guaranteeFee", source = "postSchdTotalGuarFee"),
            @Mapping(target = "penalty", source = "postSchdTotalPen"),
            @Mapping(target = "unpaidPrincipal", source = "postUnpaidPrin"),
            @Mapping(target = "unpaidInterest", source = "postUnpaidInt"),
            @Mapping(target = "unpaidGuaranteeFee", source = "postUnpaidGuarFee"),
            @Mapping(target = "unpaidPenalty", source = "postUnpaidPen"),
            @Mapping(target = "adjustPenalty", source = "postAdjPen"),
            @Mapping(target = "couponInterest", source = "postCoupInt"),
            @Mapping(target = "couponGuaranteeFee", source = "postCoupGuarFee"),
    })
    TermBO convertTermBO(TermLogDTO termLogDTO);

    @IterableMapping(qualifiedByName = "convertTermBO")
    List<TermBO> convertTermBOList(List<TermLogDTO> termLogDTOList);

    /**
     * TermLogDTO转TermBO（冲销场景，原始成分置为0）
     *
     * @param termLogDTO termLogDTO
     * @return TermBO
     */
    @Named("convertReverseTermBO")
    @Mappings({
            @Mapping(target = "cycleDays", ignore = true),
            @Mapping(target = "originPrincipal", constant = "0"),
            @Mapping(target = "originInterest", constant = "0"),
            @Mapping(target = "originGuaranteeFee", constant = "0"),
            @Mapping(target = "originPenalty", constant = "0"),
            @Mapping(target = "principal", source = "postSchdTotalPrin"),
            @Mapping(target = "interest", source = "postSchdTotalInt"),
            @Mapping(target = "guaranteeFee", source = "postSchdTotalGuarFee"),
            @Mapping(target = "penalty", source = "postSchdTotalPen"),
            @Mapping(target = "unpaidPrincipal", source = "postUnpaidPrin"),
            @Mapping(target = "unpaidInterest", source = "postUnpaidInt"),
            @Mapping(target = "unpaidGuaranteeFee", source = "postUnpaidGuarFee"),
            @Mapping(target = "unpaidPenalty", source = "postUnpaidPen"),
            @Mapping(target = "adjustPenalty", source = "postAdjPen"),
            @Mapping(target = "couponInterest", source = "postCoupInt"),
            @Mapping(target = "couponGuaranteeFee", source = "postCoupGuarFee"),
            @Mapping(target = "rebateInterest", source = "postSchdTotalRebateInt"),
            @Mapping(target = "rebateGuaranteeFee", source = "postSchdTotalRebateGuarFee"),
    })

    TermBO convertReverseTermBO(TermLogDTO termLogDTO);

    @IterableMapping(qualifiedByName = "convertReverseTermBO")
    List<TermBO> convertReverseTermBOList(List<TermLogDTO> termLogDTOList);
}
