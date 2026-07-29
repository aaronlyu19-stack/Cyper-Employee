package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderPayVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.constant.xykd.XykdBenefitStatus;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdLendQuery2Data;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang.time.DateUtils;
import org.springframework.stereotype.Service;
import cn.caijiajia.channelcore.utils.DateUtil;

import java.util.Collections;
import java.util.Date;
import java.util.Optional;

/**
 * 小赢卡贷转换类
 *
 * @author shaowei.duan
 * @date 2025-07-30
 */
@Service("xykdLendQuery2ConvertServiceImpl")
public class LendQuery2ConvertServiceImpl extends BaseConvertService implements IConvertService{

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    @Override
    public String scene() {
        return RouteKey.LEND_QUERY_V2;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        LendQueryRequest request = (LendQueryRequest) requestBody;
        String reqJson = req.toString();
        // 小赢用户标识
        final Object xyUserId = JSONPath.read(reqJson, "$.content.xyUserId");
        // 借款提现订单号
        final Object loanOrderId = JSONPath.read(reqJson, "$.content.loanOrderId");
        // 权益包id
        final Object benefitId = JSONPath.read(reqJson, "$.content.benefitId");
        // 购买权益交易流水号
        final Object benefitTransNo = JSONPath.read(reqJson, "$.content.benefitTransNo");
        PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(xyUserId), () -> new ParamCheckException("xyUserId不能为空"));
        PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(loanOrderId), () -> new ParamCheckException("loanOrderId不能为空"));
        PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(benefitId), () -> new ParamCheckException("benefitId"));
        request.setUserId(Convert.toStr(xyUserId));
        request.setThirdOrderNo(Convert.toStr(loanOrderId));
        request.setChannelEquityOrderNo(Convert.toStr(benefitTransNo));
        return request;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        LendQueryResponse response = (LendQueryResponse) responseBody;
        EquityOrderInfoVO equityOrderInfoVO = response.getEquityOrderInfo();
        XykdLendQuery2Data.BenefitBill.BenefitBillBuilder  benefitBill =
                XykdLendQuery2Data.BenefitBill.builder();
        XykdLendQuery2Data.RepayPlanInfo.RepayPlanInfoBuilder repayPlanInfo =
                XykdLendQuery2Data.RepayPlanInfo.builder();
        XykdLendQuery2Data xykdLendQuery =
        Optional.ofNullable(equityOrderInfoVO).map(equityOrderInfo -> {
            EquityInfoVO vo = equityOrderInfo.getEquityInfo();
            EquityOrderPayVO payInfo = equityOrderInfo.getPayInfo();
            if (vo == null) {
                return null;
            }
            XykdLendQuery2Data.XykdLendQuery2DataBuilder xykdLendQuery2Data
                    = XykdLendQuery2Data.builder();
            xykdLendQuery2Data.benefitName(vo.getProductName())
                    .benefitPrice(Convert.toLong(vo.getAmount()))
                    .benefitStatus(XykdBenefitStatus.valueFromXykdCode(equityOrderInfoVO.getEquityStatus()))
                    .benefitInstalmentPeriod(Constants.DEFAULT_EQUITY_ORDER_STAGE)
                    .createTime(DateUtil.dateTo10DigitTimestamp(equityOrderInfoVO.getCreatedAt()))
                    .effectTime(0L)
                    .expireTime(0L)
                    ;
            if (XykdBenefitStatus.isOpened(equityOrderInfoVO.getEquityStatus())) {
                xykdLendQuery2Data
                        .effectTime(DateUtil.dateTo10DigitTimestamp(equityOrderInfoVO.getOpenAt()))
                        .expireTime(Optional.ofNullable(vo.getEquityValidDays())
                                .map(equityValidDays -> {
                                    Date effectTime = equityOrderInfoVO.getOpenAt();
                                    if (effectTime == null) {
                                        return null;
                                    }
                                    return DateUtil.dateTo10DigitTimestamp(DateUtils.addDays(effectTime, equityValidDays));
                                }).orElse( null));
            }
            benefitBill.toRepayAmount(Convert.toLong(vo.getAmount()));
            XykdBenefitStatus benefitStatus = XykdBenefitStatus.valueFromObject(equityOrderInfoVO.getEquityStatus());
            // 已开通权益赋值 “权益使用页面”
            if (XykdBenefitStatus.isOpened(equityOrderInfoVO.getEquityStatus())) {
                benefitBill.benefitUsePage(equityOrderInfoVO.getEquityUserUrl())
                        .toRepayAmount(0L)
                        .payoffTime(DateUtil.dateTo10DigitTimestamp(equityOrderInfoVO.getOpenAt()));
            }
            // 已退款赋值 退款金额、退款时间
            if (benefitStatus == XykdBenefitStatus.REFUND) {
                EquityOrderRefundVO refundVO = equityOrderInfoVO.getRefundInfo();
                repayPlanInfo.refundAmount(Optional.ofNullable(refundVO)
                                .map(EquityOrderRefundVO::getAmount).orElse( null))
                        .refundTime(Optional.ofNullable(refundVO)
                                .map(EquityOrderRefundVO::getRefundAt).map(DateUtil::dateTo10DigitTimestamp)
                                .orElse( null))
                        ;
            }
            repayPlanInfo
                    .termStatus(XykdBenefitStatus.valueFromTermStatus(equityOrderInfoVO.getEquityStatus()))
                    .planPayAmount(Convert.toStr(vo.getAmount()))
                    .planPayDate(Optional.ofNullable(equityOrderInfoVO.getLoanDate())
                            .map(item -> DateUtil.formatDate(item, "yyyy-MM-dd")).orElse( null))
                    .planPayLastDate(Optional.ofNullable(equityOrderInfoVO.getLoanDate())
                            .map(loanDate -> {
                                final Date loanDateTime = equityOrderInfoVO.getLoanDate();
                                return DateUtil.formatDate(DateUtils.addDays(loanDateTime,31), "yyyy-MM-dd") ;
                            }).orElse( null))
                    .paidTime(DateUtil.dateTo10DigitTimestamp(equityOrderInfoVO.getOpenAt()))
                    .paidAmount(Optional.ofNullable(payInfo).map(EquityOrderPayVO::getAmount).map(Convert::toLong).orElse(0L))
                    ;
            benefitBill.repayPlanInfoList(Collections.singletonList(repayPlanInfo.build()));
            xykdLendQuery2Data.benefitBill(benefitBill.build());
            return xykdLendQuery2Data.build();
        }).orElse(null);
        return super.success(xykdLendQuery);
    }

}
