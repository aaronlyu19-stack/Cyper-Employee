package cn.caijiajia.channelcore.openapi.mq.nwd;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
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
import cn.caijiajia.channelcore.openapi.convert.nwd.NwdLendQueryConvertServiceByInterfaceCodeImpl;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdBenefitOrderInfo;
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
 * 你我贷权益结果消息
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.NWD_ROUTENAME, routeKey = "channelcore.queue.equityOrderStatusChanged", describe = "【消息】权益结果消息")
public class NwdEquityChangeRabbitMqHandler extends AbsRabbitmqHandlerService<EquityOrderStatusChangeRequest, RabbitMqProcessResponse> {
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
    private NwdLendQueryConvertServiceByInterfaceCodeImpl convertService;

    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Autowired
    private ChannelConfigService channelConfigService;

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
        logger.info("你我贷权益结果消息:  {}", JSON.toJSON(request));
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByEquityOrderNo(request.getOrderNo());
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendOrderExt.getSerial(), SystemConstant.NWD_ROUTENAME);

        EquityOrderInfoVO equityOrderInfoVO = equityServiceProxy.queryEquityOrderInfo(lendOrderExt,  lendOrder);
        UserApplyLog applyLog = userApplyLogWrapMapper.getUserApplyLogByUidLatest(lendOrder.getUid(), lendOrder.getChannel());

        // 构建可用额度变更通知对象
        NwdBenefitOrderInfo nwdBenefitOrderInfo = convertService.convertNwdBenefitOrderInfo(equityOrderInfoVO, applyLog.getSerial(), lendOrderExt.getSerial());
        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.NWD_ROUTENAME);
        // 解析渠道配置中的调额通知和渠道别名
        LendConfig lendConfig = channelConfigService.getLendConfig(SystemConstant.NWD_ROUTENAME);
        String equityOpenStatusNotify = lendConfig.getEquityOpenStatusNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 发送调价通知
        configNotifyService.egressPost(SystemConstant.NWD_ROUTENAME, egressAlias, EQUITY_ORDER_STATUS_CHANGE_NOTIFY, equityOpenStatusNotify,
                JSON.toJSONString(nwdBenefitOrderInfo), Maps.newHashMap(), null, true);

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
