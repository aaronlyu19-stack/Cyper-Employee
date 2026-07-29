package cn.caijiajia.channelcore.difference.yqg.service.repay;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.repay.YqgRepayPlanResponse;
import cn.caijiajia.channelcore.difference.yqg.service.lend.YqgLendResultService;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.PriceFormatUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;


/**
 * @author wuxiaoxing
 * @date 2023/5/23 13:46
 */
@Slf4j
@Service
public class YqgRepayPlanConvertServiceImpl implements IConvertService {

    @Autowired
    private YqgLendResultService yqgLendResultService;
    @Autowired
    private ILendBasicService lendBasicService;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Override
    public String scene() {
        return YqgMethods.REPAY_PLAN.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        RepayPlanRequest repayPlanRequest = (RepayPlanRequest) requestBody;
        if (StringUtils.isBlank(repayPlanRequest.getThirdOrderNo())) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        // 用渠道借款流水号查订单
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(repayPlanRequest.getThirdOrderNo(), channel());
        final String orderNo = repayPlanRequest.getOrderNo();
        if (lendOrder == null && StringUtils.isNotBlank(orderNo)) {
            // 兼容重建订单场景,渠道借款流水号不存在场景
            lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel());
            if (lendOrder == null) {
                throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
            }
            log.info("渠道借款流水号不存在-兼容更新,订单号:{},渠道订单号:{}", orderNo, repayPlanRequest.getThirdOrderNo());
            // 更新lendOrder
            lendOrder.setSerial(repayPlanRequest.getThirdOrderNo());
            lendBasicService.saveOrUpdateById(lendOrder);
            repayPlanRequest.setUserId(lendOrder.getCuid());
            // 更新lendOrderExt
            final LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderAndChannel(orderNo, channel());
            if (lendOrderExt == null) {
                throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
            }
            lendOrderExt.setSerial(repayPlanRequest.getThirdOrderNo());
            lendBasicService.saveOrUpdateExtById(lendOrderExt);
        }
        if (StringUtils.isEmpty(repayPlanRequest.getUserId())) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceData");
        YqgRepayPlanResponse yqgRepayPlanNotify = JSON.parseObject(JSON.toJSONString(resp), YqgRepayPlanResponse.class);

        yqgRepayPlanNotify.getDetailPlans().forEach(stagePlan -> {
            orderInfoResp.getPlans().forEach(planResponse -> {
                if (stagePlan.getPeriodNo().equals(planResponse.getStageNo())) {
                    // 应还资产管理咨询费
                    Integer amcFee = Optional.ofNullable(planResponse.getAmcFee()).orElse(0);
                    // 剩余待还资产管理咨询费
                    Integer leftAmcFee = Optional.ofNullable(planResponse.getLeftAmcFee()).orElse(0);
                    stagePlan.setBillStatus(yqgLendResultService.convertBillStatus(planResponse.getLendStatus(), planResponse.getExceedStatus()));
                    stagePlan.setOtherFee(planResponse.getLateFee() + planResponse.getPrepaymentFee() + amcFee);
                    stagePlan.setPaidOtherFee(planResponse.getLateFee() + planResponse.getPrepaymentFee() + amcFee - planResponse.getLeftLateFee() - planResponse.getLeftPrepaymentFee() - leftAmcFee);
                    if (StagePlanStatus.PAY_OFF.name().equals(planResponse.getLendStatus())) {
                        stagePlan.setRemark(String.format("含本金%s元，利息%s元，服务费%s元，罚息%s元，债务管理费%s元，其他费用%s元",
                                PriceFormatUtils.getStringFormatValue(planResponse.getPrincipal(), true),
                                PriceFormatUtils.getStringFormatValue(planResponse.getFee(), true),
                                PriceFormatUtils.getStringFormatValue(planResponse.getWarrantyFee(), true),
                                PriceFormatUtils.getStringFormatValue(planResponse.getInterest(), true),
                                PriceFormatUtils.getStringFormatValue(amcFee, true),
                                PriceFormatUtils.getStringFormatValue(planResponse.getLateFee() + planResponse.getPrepaymentFee(), true)
                        ));
                    } else {
                        stagePlan.setRemark(String.format("含本金%s元，利息%s元，服务费%s元，罚息%s元，债务管理费%s元，其他费用%s元",
                                PriceFormatUtils.getStringFormatValue(planResponse.getLeftPrincipal(), true),
                                PriceFormatUtils.getStringFormatValue(planResponse.getLeftFee(), true),
                                PriceFormatUtils.getStringFormatValue(planResponse.getLeftWarrantyFee(), true),
                                PriceFormatUtils.getStringFormatValue(planResponse.getLeftInterest(), true),
                                PriceFormatUtils.getStringFormatValue(leftAmcFee, true),
                                PriceFormatUtils.getStringFormatValue(planResponse.getLeftLateFee() + planResponse.getLeftPrepaymentFee(), true)
                        ));
                    }
                }
            });
        });

        return yqgRepayPlanNotify;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        return YqgResponse.builder().code(YqgResponseEnum.REPAY_ERROR_CODE.getCode()).message(throwable.getMessage()).build();
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}
