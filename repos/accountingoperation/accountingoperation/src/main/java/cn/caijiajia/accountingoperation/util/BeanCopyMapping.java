package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.accountingoperation.bo.RefundPaymentBo;
import cn.caijiajia.accountingoperation.common.msg.BatchChargeUpMsg;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.dto.AresQueryChargeDetailDto;
import cn.caijiajia.accountingoperation.common.dto.OfflineReserveInfoDto;
import cn.caijiajia.accountingoperation.common.req.OfflineRepayReserveTrialReq;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.common.req.ares.AresOfflineRepayTrialReq;
import cn.caijiajia.accountingoperation.common.req.ares.QueryAresReserveInfoReq;
import cn.caijiajia.accountingoperation.common.req.ares.QueryEnjoyOrderReq;
import cn.caijiajia.accountingoperation.common.req.ares.QueryOrderInfoReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayQueryReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayTrialReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayPageQueryReq;
import cn.caijiajia.accountingoperation.common.resp.PlanInfoQueryByUserResp;
import cn.caijiajia.accountingoperation.common.resp.ares.QueryEnjoyOrderResp;
import cn.caijiajia.accountingoperation.common.resp.ares.QueryOrderInfoResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayQueryResp;
import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.accountingoperation.domain.RefundPayment;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import javax.validation.Valid;
import java.util.List;

/**
 * 对象映射
 *
 * @author: wuqingwu
 * @create: 2025/09/03 14:48
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = ChargeUpConstants.class)
public interface BeanCopyMapping {

    BeanCopyMapping INSTANCE = Mappers.getMapper(BeanCopyMapping.class);


    List<RefundPaymentBo> convertRefundPaymentBoList(List<RefundPayment> refundPayments);

    /**
     *  批量挂账消息转换
     * @param overFlowPayments    批量挂账消息
     * @return   批量挂账消息
     */
    List<BatchChargeUpMsg> convertBatchChargeUpMsgList(List<OverFlowPayment> overFlowPayments);

    OrderInfoQueryByUserReq convertOrderInfoQuery(QueryOrderInfoReq req);

    QueryOrderInfoResp convertQueryOrderInfoResp(PlanInfoQueryByUserResp planInfoQueryByUserResp);

    EnjoyOfflineRepayQueryReq convertEnjoyOfflineRepayQueryReq(QueryEnjoyOrderReq queryEnjoyOrderReq);

    QueryEnjoyOrderResp convertQueryEnjoyOrderResp(EnjoyOfflineRepayQueryResp enjoyOfflineRepayQueryResp);

    OfflineRepayReserveTrialReq convertOfflineRepayReserveTrialReq(AresOfflineRepayTrialReq trialReq);

    EnjoyOfflineRepayTrialReq convertEnjoyOfflineRepayTrialReq(EnjoyOfflineRepayTrialReq enjoyOfflineRepayTrialReq);

    List<AresQueryChargeDetailDto> convertAresQueryChargeDetailDtos(List<OverFlowPayment> list);
    @Mapping(target = "transDate",expression = "java(overFlowPayment.getTransDate() == null ? null : DateTransUtil.localDateToString(DateTransUtil.dateToLocalDate(overFlowPayment.getTransDate()), ChargeUpConstants.FORMAT_DATE))")
    @Mapping(target = "transTime",expression = "java(overFlowPayment.getTransDate() == null ? null : DateTransUtil.localTimeToString(DateTransUtil.dateToLocalTime(overFlowPayment.getTransDate()), ChargeUpConstants.FORMAT_TIME))")
    @Mapping(target = "chargeUpDate",expression = "java(overFlowPayment.getChargeUpDate() == null ? null : DateTransUtil.localDateToString(DateTransUtil.dateToLocalDate(overFlowPayment.getChargeUpDate()), ChargeUpConstants.FORMAT_DATE))")
    @Mapping(target = "chargeOffDate",expression = "java(overFlowPayment.getChargeOffDate() == null ? null : DateTransUtil.localDateToString(DateTransUtil.dateToLocalDate(overFlowPayment.getChargeOffDate()), ChargeUpConstants.FORMAT_DATE))")
    AresQueryChargeDetailDto overFlowPaymentToAresQueryChargeDetailDto(OverFlowPayment overFlowPayment);



    @Mapping(target = "pageNo",source = "pageNum")
    @Mapping(target = "name",source = "userName")
    @Mapping(target = "reserveStartDate",source = "startTime")
    @Mapping(target = "reserveEndDate",source = "endTime")
    @Mapping(target = "billNo",source = "orderNo")
    OfflineReserveRepayPageQueryReq convertOfflineReserveRepayPageQueryReq(QueryAresReserveInfoReq req);

    @Mapping(target = "userName",source = "name")
    @Mapping(target = "phoneNum",source = "mobile")
    @Mapping(target = "channel",source = "reserveChannel")
    @Mapping(target = "status",source = "reserveStatus")
    OfflineReserveInfoDto convertOfflineReserveInfoDto(OfflineRepayReserveInfoItem reserveInfoItem);
}
