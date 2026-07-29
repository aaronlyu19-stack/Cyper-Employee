package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcore.req.GuaranteeDeductApplyRequest;
import cn.caijiajia.channelcore.req.GuaranteeDeductSubmitRequest;
import cn.caijiajia.channelcore.req.GuaranteeUnpaidQueryRequest;
import cn.caijiajia.channelcore.resp.GuaranteeDeductApplyResponse;
import cn.caijiajia.channelcore.resp.GuaranteeDeductQueryResponse;
import cn.caijiajia.channelcore.resp.GuaranteeDeductSubmitResponse;
import cn.caijiajia.channelcore.resp.GuaranteeUnpaidQueryResponse;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import cn.caijiajia.channelcoreapi.domain.repay.*;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

/**
 * @author liuchenglong
 * @date 2025-10-10 14:04
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {RepayWayEnum.class, LocalDateTime.class},
        uses = CommonMapping.class)
public interface GuaranteeDeductMapping {

    GuaranteeDeductMapping INSTANCE = Mappers.getMapper(GuaranteeDeductMapping.class);

    /**
     * 待还查询请求 to 待还查询BO
     *
     * @param unpaidQueryRequest 待还查询请求
     * @return 待还查询BO
     */
    GuaranteeUnpaidQueryBO toGuaranteeUnpaidQueryBO(GuaranteeUnpaidQueryRequest unpaidQueryRequest);

    /**
     * 待还查询结果BO to 融担待还查询响应
     *
     * @param guaranteeUnpaidQueryResultBO 待还查询结果BO
     * @return 融担待还查询响应
     */
    @Mapping(target = "code", source = "code")
    @Mapping(target = "msg", source = "msg")
    @Mapping(target = "orderUnpaidInfo", source = "guaranteeUnpaidQueryResultBO")
    GuaranteeUnpaidQueryResponse toGuaranteeUnpaidQueryResponse(GuaranteeUnpaidQueryResultBO guaranteeUnpaidQueryResultBO);

    /**
     * 融担渠道待还查询网关返回结果 to 融担待还查询结果BO
     *
     * @param gwResult 融担渠道待还查询网关返回结果
     * @return 融担待还查询结果BO
     */
    GuaranteeUnpaidQueryResultBO toGuaranteeUnpaidQueryResultBO(GuaranteeUnpaidQueryGwResult gwResult);

    /**
     * 融担代扣申请请求 to 还款提交业务对象
     *
     * @param deductApplyRequest 融担代扣申请请求
     * @return 还款提交业务对象
     */
    @Mapping(target = "repayAmount", source = "deductAmount")
    @Mapping(target = "repaySerial", source = "deductSerial")
    @Mapping(target = "repayWay", expression = "java(RepayWayEnum.MANUAL_DEDUCT)")
    @Mapping(target = "requestSource", constant = "accountingoperation")
    @Mapping(target = "extendInfo.repayApplyTime", expression = "java(LocalDateTime.now())")
    RepaySubmitBO toRepaySubmitBO(GuaranteeDeductApplyRequest deductApplyRequest);

    /**
     * 融担代扣提交请求 to 还款提交业务对象
     *
     * @param deductSubmitRequest 融担代扣提交请求
     * @return 还款提交业务对象
     */
    @Mapping(target = "repaySerial", source = "deductSerial")
    @Mapping(target = "repayWay", expression = "java(RepayWayEnum.MANUAL_DEDUCT)")
    @Mapping(target = "requestSource", constant = "accountingoperation")
    @Mapping(target = "extendInfo.repayApplyTime", expression = "java(LocalDateTime.now())")
    RepaySubmitBO deductSubmitToRepaySubmitBO(GuaranteeDeductSubmitRequest deductSubmitRequest);

    /**
     * 还款提交业务对象 to 融担代扣申请响应
     *
     * @param repaySubmitBO 还款提交业务对象
     * @return 融担代扣申请响应
     */
    @Mapping(target = "deductSerial", source = "repaySerial")
    @Mapping(target = "deductStatus", source = "repayStatus.repayStatus")
    GuaranteeDeductApplyResponse toGuaranteeDeductApplyResponse(RepaySubmitBO repaySubmitBO);

    /**
     * 还款提交业务对象 to 融担代扣提交响应
     *
     * @param repaySubmitBO 还款提交业务对象
     * @return 融担代扣提交响应
     */
    @Mapping(target = "deductSerial", source = "repaySerial")
    @Mapping(target = "submitStatus", source = "repayStatus", qualifiedByName = "toGuaranteeDeductSubmitStatus")
    GuaranteeDeductSubmitResponse toGuaranteeDeductSubmitResponse(RepaySubmitBO repaySubmitBO);

    /**
     * 还款状态 to 融担代扣提交响应状态
     *
     * @param repayStatus 还款状态
     * @return 融担代扣提交响应状态
     */
    @Named("toGuaranteeDeductSubmitStatus")
    default String toGuaranteeDeductSubmitStatus(RepayStatusEnum repayStatus) {
        if (repayStatus == null) {
            return null;
        }
        switch (repayStatus) {
            case SUBMIT_SUCCESS:
            case SUCCESS:
            case PART_SUCCESS:
                return "S";
            case SUBMIT_FAILED:
            case FAILED:
                return "F";
            default:
                return "P";
        }
    }

    /**
     * 融担代扣查询结果BO to 融担代扣查询响应
     *
     * @param deductResultBO 代扣查询结果BO
     * @return 融担代扣查询响应
     */
    GuaranteeDeductQueryResponse toGuaranteeDeductQueryResponse(GuaranteeDeductResultBO deductResultBO);

    /**
     * 还款纪录 to 代扣查询结果BO
     *
     * @param repayRecordBO 还款纪录业务对象
     * @return 代扣查询结果BO
     */
    @Mapping(target = "deductSerial", source = "repaySerial")
    @Mapping(target = "deductStatus", source = "repayStatus.repayStatus")
    @Mapping(target = "deductAmount", source = "repayAmount")
    @Mapping(target = "deductSuccessAmount", source = "incomeAmount")
    @Mapping(target = "msg", source = "message")
    GuaranteeDeductResultBO toGuaranteeDeductResultBO(RepayRecordBO repayRecordBO);

}
