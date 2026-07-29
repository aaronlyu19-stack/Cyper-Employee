package cn.caijiajia.channelcore.difference.skzx.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.RepayStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.RepayTypeEnum;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.SKZXBenChangeNotice;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.SKZXBenRefundNotice;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepayResultNotify;
import cn.caijiajia.channelcore.difference.skzx.service.equity.SkzxEquityService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderPayVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundVO;
import cn.caijiajia.channelcore.entity.mqdto.EquityOrderStatusChangeRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.channelcore.difference.skzx.constants.SkzxEquityConstants.*;
import static cn.caijiajia.channelcore.utils.DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE;

/**
 * 360数科智信权益信息变更推送处理器
 *
 * @author liuchenglong
 * @date 2025-07-29 17:25
 */
@RabbitMqHandler(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "channelcore.queue.equityOrderStatusChanged", describe = "【消息】360数科智信权益信息变更通知")
public class SkzxEquityChangeRabbitMqHandler extends AbsRabbitmqHandlerService<EquityOrderStatusChangeRequest, RabbitMqProcessResponse> {
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private CommonService commonService;
    @Autowired
    private EquityServiceProxy equityServiceProxy;
    @Autowired
    private SkzxEquityService skzxEquityService;

    /**
     * 权益信息变更通知
     */
    private static final String BEN_CHANGE_NOTICE = "benChangeNotice";
    /**
     * 权益退费通知
     */
    private static final String BEN_REFUND_NOTICE = "benRefundNotice";

    /**
     * 权益开通通知 -- 使用3.4.5 还款通知-权益的还款
     */
    private static final String NOTICE_REPAYMENT = "noticeRepayment";


    @Override
    public void verifyParameter(EquityOrderStatusChangeRequest request) throws BizException {
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByEquityOrderNo(request.getOrderNo());
        if (lendOrderExt == null) {
            logger.warn("未找到指定权益订单号，拒绝处理....");
            throw new BizException("未找到指定权益订单号，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(EquityOrderStatusChangeRequest request) throws ServiceException {
        logger.info("360数科智信权益结果消息:  {}", JSON.toJSON(request));

        // 查询订单
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByEquityOrderNo(request.getOrderNo());
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendOrderExt.getSerial(), SystemChannel.SKZX.getChannel());
        if (lendOrder == null) {
            logger.warn("订单信息不存在，拒绝处理....，serial:{}", lendOrderExt.getSerial());
            throw new BizException("订单信息不存在，拒绝处理，拒绝处理....");
        }

        // 查询权益订单信息
        EquityOrderInfoVO equityOrderInfoVO = equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder);
        if (equityOrderInfoVO == null) {
            logger.warn("查询权益订单信息为空，拒绝处理....");
            throw new BizException("查询权益订单信息为空，拒绝处理.....serial:{}", lendOrderExt.getSerial());
        }

        // 获取权益订单状态
        String equityStatus = equityOrderInfoVO.getEquityStatus();
        String method;
        Request notifyRequest;
        // 退款先推送退款结果，再推送订单状态变更结果
        if (Objects.equals(equityStatus, REFUND)) {
            // 退款
            notifyRequest = assembleBenRefundNotice(lendOrder, equityOrderInfoVO);
            method = BEN_REFUND_NOTICE;
            notifyEquity(method, notifyRequest);
        }
        // 订单状态变更
        notifyRequest = assembleBenChangeNotice(lendOrder, lendOrderExt, equityOrderInfoVO);
        method = BEN_CHANGE_NOTICE;
        notifyEquity(method, notifyRequest);

        // 权益开通时，除了上述通知，还需要通过还款通知告知渠道
        if (Objects.equals(equityStatus, OPEN)) {
            SkzxRepayResultNotify repayResultNotify = assembleEquityRepayResultNotify(lendOrder, equityOrderInfoVO);
            if (repayResultNotify != null) {
                // 权益通知第三方
                HttpReqContextLocal.creation();
                HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, NOTICE_REPAYMENT);
                commonService.egressPost(lendOrder.getChannel(), "repayResultNotify", repayResultNotify, null, null);
            }
        }
        // 返回处理结果响应
        return RabbitMqProcessResponse.builder().build();
    }


    private void notifyEquity(String method, Request notifyRequest) {
        if (notifyRequest == null) {
            logger.warn("360数科智信权益结果消息构建结果为空，method:{}", method);
            return;
        }
        // 权益通知第三方
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, method);
        commonService.egressPost(SystemChannel.SKZX.getChannel(), method, notifyRequest, null, null);
    }

    private SKZXBenChangeNotice assembleBenChangeNotice(LendOrder lendOrder,
                                                        LendOrderExt lendOrderExt,
                                                        EquityOrderInfoVO equityOrderInfoVO) {
        EquityInfoVO equityInfoVO = equityOrderInfoVO.getEquityInfo();

        // 权益生效时间 -- 开通成功时间，到秒
        String effectiveTime = equityOrderInfoVO.getOpenAt() == null ? null : DateUtil.convert2Str(equityOrderInfoVO.getOpenAt(), SIMPLE_DATE_TIME_FORMAT_ONE);

        // 权益失效时间 -- 订单关闭时间和退款时间，取更早的时间
        String expirationTime = skzxEquityService.getExpirationTime(equityOrderInfoVO);

        // 权益详情链接
        String benefitsLink = skzxEquityService.getBenefitsLink(equityOrderInfoVO, lendOrderExt);

        return SKZXBenChangeNotice.builder()
                .loanApplyNo(lendOrder.getSerial())
                .userId(lendOrder.getCuid())
                .benefitValue(NumberUtil.fen2Yuan(equityInfoVO.getAmount()))
                .providerName(equityInfoVO.getEquityProvider())
                .providerPhoneNo(equityInfoVO.getEquityProviderContact())
                .effectiveTime(effectiveTime)
                .expirationTime(expirationTime)
                .benefitsLink(benefitsLink)
                .build();
    }

    private SKZXBenRefundNotice assembleBenRefundNotice(LendOrder lendOrder, EquityOrderInfoVO equityOrderInfoVO) {
        if (equityOrderInfoVO == null) {
            return null;
        }
        EquityOrderRefundVO refundInfo = equityOrderInfoVO.getRefundInfo();
        if (refundInfo == null) {
            return null;
        }
        return SKZXBenRefundNotice.builder()
                .partnerRefundNo(refundInfo.getRefundId())
                .refundTime(DateUtil.convert2Str(refundInfo.getRefundAt(), SIMPLE_DATE_TIME_FORMAT_ONE))
                .refundType("1")
                .refundTerms("1")
                .loanApplyNo(lendOrder.getSerial())
                .userId(lendOrder.getCuid())
                .refundAmt(NumberUtil.fen2Yuan(Math.toIntExact(refundInfo.getAmount())))
                .serviceFeePlanInfoList(skzxEquityService.buildServiceFeePlanInfoList(lendOrder, equityOrderInfoVO))
                .build();
    }

    private SkzxRepayResultNotify assembleEquityRepayResultNotify(LendOrder lendOrder, EquityOrderInfoVO equityOrderInfoVO) {
        if (equityOrderInfoVO == null) {
            return null;
        }
        EquityInfoVO equityInfoVO = equityOrderInfoVO.getEquityInfo();
        EquityOrderPayVO payInfo = equityOrderInfoVO.getPayInfo();
        if (equityInfoVO == null || payInfo == null) {
            logger.info("equityInfoVO or payInfo is null, orderNo:{}", lendOrder.getOrderNo());
            return null;
        }
        String amount = Optional.ofNullable(equityInfoVO.getAmount()).map(it -> NumberUtil.fen2Yuan(Math.toIntExact(it))).orElse("0");
        String payAmount = Optional.ofNullable(payInfo.getAmount()).map(it -> NumberUtil.fen2Yuan(Math.toIntExact(it))).orElse("0");
        String lendOrderSerial = lendOrder.getSerial();
        Date payOrOpenTime = Optional.ofNullable(payInfo.getPayAt()).orElse(equityOrderInfoVO.getOpenAt());
        String repayTime = payOrOpenTime == null ? null : DateUtil.convert2Str(payOrOpenTime, DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE);
        return SkzxRepayResultNotify.builder()
                .userId(lendOrder.getCuid())
                .loanApplyNo(lendOrderSerial)
                .partnerLoanNo(lendOrderSerial)
                .partnerRepayNo(lendOrderSerial)
                .repayTime(repayTime)
                .repayType(RepayTypeEnum.BY_STAGE.getCode())
                .repayStatus(RepayStatusEnum.SUCCESS.getCode())
                .totalAmtDue(amount)
                .totalAmt(payAmount)
                .serviceFeeAmt(payAmount)
                .serviceFeeRpyFlag(SERVICE_FEE_REPAY_ONLY)
                .serviceFeePlanInfoList(skzxEquityService.buildServiceFeePlanInfoList(lendOrder, equityOrderInfoVO))
                .build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
