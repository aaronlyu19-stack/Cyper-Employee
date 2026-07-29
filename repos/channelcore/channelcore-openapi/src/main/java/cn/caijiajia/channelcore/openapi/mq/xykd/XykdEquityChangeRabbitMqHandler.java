package cn.caijiajia.channelcore.openapi.mq.xykd;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundVO;
import cn.caijiajia.channelcore.entity.mqdto.EquityOrderStatusChangeRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.constant.xykd.XykdBenefitStatus;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdEquityChangeNotify;
import cn.caijiajia.channelcore.openapi.service.xykd.XykdNotifyService;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Optional;

/**
 * 权益结果消息处理器
 *
 * @author shaowei.duan
 * @date 2025/7/31
 */
@RabbitMqHandler(routeName = SystemConstant.XYKD_ROUTENAME, routeKey = "channelcore.queue.equityOrderStatusChanged", describe = "【消息】权益结果消息")
public class XykdEquityChangeRabbitMqHandler extends AbsRabbitmqHandlerService<EquityOrderStatusChangeRequest, RabbitMqProcessResponse> {
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private EquityServiceProxy equityServiceProxy;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private XykdNotifyService notifyService;
    @Override
    public void verifyParameter(EquityOrderStatusChangeRequest request) throws BizException {
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByEquityOrderNo(request.getOrderNo());
        if (lendOrderExt == null) {
            final String errLog = StrUtil.format("权益订单不存在={}",request.getOrderNo());
            logger.info(errLog);
            throw new BizException(errLog);
        }
    }

    @Override
    public RabbitMqProcessResponse handle(EquityOrderStatusChangeRequest request) throws ServiceException {
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByEquityOrderNo(request.getOrderNo());
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendOrderExt.getSerial(), SystemConstant.XYKD_ROUTENAME);
        EquityOrderInfoVO equityOrderInfoVO = equityServiceProxy.queryEquityOrderInfo(lendOrderExt,  lendOrder);
        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.XYKD_ROUTENAME);
        LendConfig lendConfig = channelConfigService.getLendConfig(SystemConstant.XYKD_ROUTENAME);
        String equityOpenStatusNotify = lendConfig.getEquityOpenStatusNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        XykdEquityChangeNotify.XykdEquityChangeNotifyBuilder xykdEquityChangeNotify = XykdEquityChangeNotify.builder()
                ;
        Optional.ofNullable(equityOrderInfoVO).map(orderInfo -> {
            EquityInfoVO equityInfo =  orderInfo.getEquityInfo() ;
            if (equityInfo == null) {
                return null;
            }
            XykdBenefitStatus benefitStatus = XykdBenefitStatus.valueFromObject(equityOrderInfoVO.getEquityStatus());
            xykdEquityChangeNotify
                    .loanOrderId(lendOrder.getSerial())
                    .benefitTransNo(orderInfo.getChannelEquityOrderNo())
                    .benefitId(lendOrderExt.getLendToken())
                    .benefitName(equityInfo.getProductName())
                    .benefitPrice(Convert.toLong(equityInfo.getAmount()))
                    .benefitInstalmentPeriod(Constants.DEFAULT_EQUITY_ORDER_STAGE)
                    .benefitStatus(XykdBenefitStatus.valueFromXykdCode(equityOrderInfoVO.getEquityStatus()))
                    .createTime(DateUtil.dateTo10DigitTimestamp(equityOrderInfoVO.getCreatedAt()))
                    .effectTime(0L)
                    .expireTime(0L)
                    ;
            if (XykdBenefitStatus.isOpened(equityOrderInfoVO.getEquityStatus())) {
                xykdEquityChangeNotify
                        .effectTime(DateUtil.dateTo10DigitTimestamp(equityOrderInfoVO.getOpenAt()))
                        .expireTime(Optional.ofNullable(equityInfo.getEquityValidDays())
                                .map(equityValidDays -> {
                                    Date effectTime = equityOrderInfoVO.getOpenAt();
                                    if (effectTime == null) {
                                        return null;
                                    }
                                    return DateUtil.dateTo10DigitTimestamp(DateUtils.addDays(effectTime, equityValidDays));
                                }).orElse( null))
                ;
            }
            // 已退款赋值 退款金额、退款时间
            if (benefitStatus == XykdBenefitStatus.REFUND) {
                EquityOrderRefundVO refundVO = equityOrderInfoVO.getRefundInfo();
                xykdEquityChangeNotify.refundAmount(Optional.ofNullable(refundVO)
                                .map(EquityOrderRefundVO::getAmount).orElse( null))
                        .refundTime(Optional.ofNullable(refundVO)
                                .map(EquityOrderRefundVO::getRefundAt).map(DateUtil::dateTo10DigitTimestamp)
                                .orElse( null))
                ;
            }
            return xykdEquityChangeNotify;
        });
        notifyService.notify(lendOrder.getChannel(), egressAlias, "xykdEquityChangeNotify",
                equityOpenStatusNotify, channelConfig.getChannelBaseConfig().getAppId(),
                xykdEquityChangeNotify.build());
        // 返回处理结果响应
        return RabbitMqProcessResponse.builder().build();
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
