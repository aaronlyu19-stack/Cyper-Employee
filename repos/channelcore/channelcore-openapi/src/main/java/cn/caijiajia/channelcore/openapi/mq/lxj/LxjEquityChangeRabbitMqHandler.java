package cn.caijiajia.channelcore.openapi.mq.lxj;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.mqdto.EquityOrderStatusChangeRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.convert.lxj.LxjLendQueryConvertServiceByInterfaceCodeImpl;
import cn.caijiajia.channelcore.openapi.entity.lxj.LxjEquityChangeNotify;
import cn.caijiajia.channelcore.openapi.entity.lxj.PrivilegeOrder;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.config.constants.RouteKey.EQUITY_ORDER_STATUS_CHANGE_NOTIFY;

/**
 * 乐享借权益结果消息
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.LXJ_ROUTENAME, routeKey = "channelcore.queue.equityOrderStatusChanged", describe = "【消息】权益结果消息")
public class LxjEquityChangeRabbitMqHandler extends AbsRabbitmqHandlerService<EquityOrderStatusChangeRequest, RabbitMqProcessResponse> {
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
    private PaymentDelegator paymentDelegator;

    @Autowired
    private LxjLendQueryConvertServiceByInterfaceCodeImpl lxjLendQueryConvertServiceByInterfaceCode;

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
        logger.info("乐享借权益结果消息:  {}", JSON.toJSON(request));
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByEquityOrderNo(request.getOrderNo());
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendOrderExt.getSerial(), HttpReqContextLocal.getChannel());
        EquityOrderInfoVO equityOrderInfoVO = equityServiceProxy.queryEquityOrderInfo(lendOrderExt,  lendOrder);
        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.LXJ_ROUTENAME);
        // 解析渠道配置中的调额通知和渠道别名
        LendConfig lendConfig = channelConfigService.getLendConfig(SystemConstant.LXJ_ROUTENAME);
        String equityOpenStatusNotify = lendConfig.getEquityOpenStatusNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 订单状态变更通知
        PrivilegeOrder privilegeOrder = lxjLendQueryConvertServiceByInterfaceCode.convertBenefitOrderInfo(equityOrderInfoVO, null, lendOrderExt.getSerial());
        LxjEquityChangeNotify equityChangeNotify = LxjEquityChangeNotify.builder().privilegeOrder(privilegeOrder).build();
        // 发送调价通知
        configNotifyService.egressPost(SystemConstant.LXJ_ROUTENAME, egressAlias, EQUITY_ORDER_STATUS_CHANGE_NOTIFY, equityOpenStatusNotify,
                JSON.toJSONString(equityChangeNotify), Maps.newHashMap(), null, true);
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
