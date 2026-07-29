package cn.caijiajia.channelcore.difference.skzx.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ReasonCodeEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ResultStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.MemBenefits;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.ServiceFeePlanInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendQueryRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendQueryResponse;
import cn.caijiajia.channelcore.difference.skzx.service.equity.SkzxEquityService;
import cn.caijiajia.channelcore.difference.skzx.service.lend.SkzxAgreementService;
import cn.caijiajia.channelcore.difference.skzx.service.lend.SkzxLendOrderService;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:10
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "lendQuery")
public class SkzxLendQueryConvert extends SkzxGroovyHttpConvertor {

    @Autowired
    private SkzxAgreementService skzxAgreementService;

    @Autowired
    private SkzxLendOrderService skzxLendOrderService;

    @Autowired
    private SkzxEquityService skzxEquityService;

    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        SkzxLendQueryRequest skzxLendQueryRequest = JSON.parseObject(obj.toString(), SkzxLendQueryRequest.class);
        HttpReqContextLocal.get().getArguments().put("skzxLendQueryRequest", skzxLendQueryRequest);
        ValidateUtil.validate(skzxLendQueryRequest);
        return LendQueryRequest.builder()
                .userId(skzxLendQueryRequest.getUserId())
                .thirdOrderNo(skzxLendQueryRequest.getLoanApplyNo())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        Object serviceDataOrder = HttpReqContextLocal.get().getArguments().get("serviceDataOrder");
        Object serviceData = HttpReqContextLocal.getArgs().get("serviceData");
        SkzxLendQueryRequest skzxLendQueryRequest = (SkzxLendQueryRequest) HttpReqContextLocal.getArgs().get("skzxLendQueryRequest");
        OrdersInfo orderInfoResp = (OrdersInfo) serviceData;
        LendOrder lendOrder = (LendOrder) serviceDataOrder;
        if (Objects.isNull(lendOrder)) {
            return SkzxLendQueryResponse.builder()
                    .userId(skzxLendQueryRequest.getUserId())
                    .loanApplyNo(skzxLendQueryRequest.getLoanApplyNo())
                    .applyResult(ResultStatusEnum.LOSS.getCode())
                    .build();
        }
        SkzxLendQueryResponse skzxLendQueryResponse = SkzxLendQueryResponse.builder()
                .userId(lendOrder.getCuid())
                .loanApplyNo(lendOrder.getSerial())
                .partnerLoanNo(lendOrder.getSerial())
                .applyResult(ResultStatusEnum.SUCCESS.getCode())
                .build();

        converStatus(lendOrder, skzxLendQueryResponse);
        skzxLendQueryResponse.setAgreementList(skzxAgreementService.buildAgreementList(lendOrder, skzxLendQueryResponse.getLoanStatus()));
        skzxLendQueryResponse.setPlanInfoList(skzxLendOrderService.buildPlanInfoList(orderInfoResp, skzxLendQueryResponse.getLoanStatus()));
        skzxLendQueryResponse.setLoanInfo(skzxLendOrderService.buildLoanInfo(orderInfoResp, lendOrder, skzxLendQueryResponse.getLoanStatus()));

        // 放款成功，如果需要，设置权益信息
        if (Objects.equals(skzxLendQueryResponse.getLoanStatus(), ResultStatusEnum.SUCCESS.getCode())) {
            putEquityInfoIfNecessary(lendOrder, obj, skzxLendQueryResponse);
        }
        return skzxLendQueryResponse;
    }

    private void converStatus(LendOrder lendOrder, SkzxLendQueryResponse skzxLendQueryResponse) {
        LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
        switch (lendOrderStatusEnum) {
            case LEND_SUCCESS:
            case PAY_OFF:
            case EXCEED:
                skzxLendQueryResponse.setLoanStatus(ResultStatusEnum.SUCCESS.getCode());
                break;
            case LEND_FAIL:
            case SUBMIT_FAIL:
                skzxLendQueryResponse.setLoanStatus(ResultStatusEnum.FAIL.getCode());
                skzxLendQueryResponse.setReasonCode(ReasonCodeEnum.REJECT.getCode());
                skzxLendQueryResponse.setReasonMsg(lendOrder.getMessage());
                break;
            default:
                skzxLendQueryResponse.setLoanStatus(ResultStatusEnum.PROCESSING.getCode());
                break;
        }
    }

    private void putEquityInfoIfNecessary(LendOrder lendOrder, Object response, SkzxLendQueryResponse skzxLendQueryResponse) {
        if (!(response instanceof LendQueryResponse)) {
            logger.info("非法的响应对象，无法转为LendQueryResponse");
            return;
        }
        LendQueryResponse lendQueryResponse = (LendQueryResponse) response;
        EquityOrderInfoVO equityOrderInfoVO = lendQueryResponse.getEquityOrderInfo();
        if (equityOrderInfoVO == null || equityOrderInfoVO.getEquityInfo() == null) {
            return;
        }
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtBySerialAndChannel(lendOrder.getSerial(), lendOrder.getChannel());

        // 权益信息
        MemBenefits memBenefits = skzxEquityService.buildMemBenefits(lendOrderExt, equityOrderInfoVO);
        if (memBenefits != null) {
            skzxLendQueryResponse.setMemBenefits(memBenefits);
        }

        // 权益扣费计划
        List<ServiceFeePlanInfo> serviceFeePlanInfoList = skzxEquityService.buildServiceFeePlanInfoList(lendOrder, equityOrderInfoVO);
        if (CollectionUtils.isNotEmpty(serviceFeePlanInfoList)) {
            skzxLendQueryResponse.setServiceFeePlanInfoList(serviceFeePlanInfoList);
        }
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        SkzxLendQueryRequest skzxLendQueryRequest = (SkzxLendQueryRequest) HttpReqContextLocal.getArgs().get("skzxLendQueryRequest");
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return SkzxLendQueryResponse.builder()
                        .userId(skzxLendQueryRequest.getUserId())
                        .loanApplyNo(skzxLendQueryRequest.getLoanApplyNo())
                        .applyResult(ResultStatusEnum.LOSS.getCode())
                        .build();
            } else {
                return SkzxLendQueryResponse.builder()
                        .userId(skzxLendQueryRequest.getUserId())
                        .loanApplyNo(skzxLendQueryRequest.getLoanApplyNo())
                        .applyResult(ResultStatusEnum.FAIL.getCode())
                        .reasonCode(ReasonCodeEnum.FAIL.getCode())
                        .reasonMsg(se.getErrorMessage())
                        .build();
            }
        }
        return SkzxLendQueryResponse.builder()
                .userId(skzxLendQueryRequest.getUserId())
                .loanApplyNo(skzxLendQueryRequest.getLoanApplyNo())
                .applyResult(ResultStatusEnum.FAIL.getCode())
                .reasonCode(ReasonCodeEnum.FAIL.getCode())
                .reasonMsg(throwable.getMessage())
                .build();
    }
}