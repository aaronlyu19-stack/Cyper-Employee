package cn.caijiajia.channelcore.difference.yqg.processor.rabbitmq;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.yqg.entity.Lend.YqgRightInfoResponse;
import cn.caijiajia.channelcore.difference.yqg.service.YqgNotifyService;
import cn.caijiajia.channelcore.difference.yqg.service.lend.YqgLendQueryConvertServiceByInterfaceCodeImpl;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.mqdto.EquityOrderStatusChangeRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

/**
 * 洋钱罐权益结果消息
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.YQG_ROUTENAME, routeKey = "channelcore.queue.equityOrderStatusChanged", describe = "【消息】权益结果消息")
public class YqgEquityChangeRabbitMqHandler extends AbsRabbitmqHandlerService<EquityOrderStatusChangeRequest, RabbitMqProcessResponse> {
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private EquityServiceProxy equityServiceProxy;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Resource
    private ILendBasicService lendBasicService;

    @Autowired
    private ConfigNotifyService configNotifyService;

    @Autowired
    private ChannelConfigService channelConfigService;

    @Autowired
    private YqgNotifyService yqgNotifyService;


    @Autowired
    private YqgLendQueryConvertServiceByInterfaceCodeImpl yqgLendQueryConvertServiceByInterfaceCode;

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
        logger.info("YQG权益结果消息:  {}", JSON.toJSON(request));
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByEquityOrderNo(request.getOrderNo());
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendOrderExt.getSerial(), HttpReqContextLocal.getChannel());
        EquityOrderInfoVO equityOrderInfoVO = equityServiceProxy.queryEquityOrderInfo(lendOrderExt,  lendOrder);
        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.YQG_ROUTENAME);
        // 解析渠道配置中的调额通知和渠道别名
        LendConfig lendConfig = channelConfigService.getLendConfig(SystemConstant.YQG_ROUTENAME);
        String equityOpenStatusNotify = lendConfig.getEquityOpenStatusNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 订单状态变更通知
        YqgRightInfoResponse yqgRightInfoResponse = yqgLendQueryConvertServiceByInterfaceCode.convertBenefitOrderInfo(equityOrderInfoVO, null, lendOrderExt.getSerial(), Math.toIntExact(lendOrder.getAmount()), lendOrder.getUid());
        final String appId = channelConfig.getChannelBaseConfig().getAppId();
        // 发送调价通知
        yqgNotifyService.notify(egressAlias, equityOpenStatusNotify, appId, JSON.toJSONString(yqgRightInfoResponse));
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
