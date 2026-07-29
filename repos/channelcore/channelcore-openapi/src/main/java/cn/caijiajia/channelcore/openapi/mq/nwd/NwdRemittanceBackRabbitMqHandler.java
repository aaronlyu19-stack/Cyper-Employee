package cn.caijiajia.channelcore.openapi.mq.nwd;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendQueryV2HandlerService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.RemittanceBackRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;


/**
 * 你我贷退汇
 */
@RabbitMqHandler(routeName = SystemConstant.NWD_ROUTENAME, routeKey = "channelcore.queue.remittanceBack", describe = "【消息】你我贷退汇结果通知")
public class NwdRemittanceBackRabbitMqHandler extends AbsRabbitmqHandlerService<RemittanceBackRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private LendQueryV2HandlerService lendQueryV2HandlerService;
    @Override
    public void verifyParameter(RemittanceBackRabbitMqRequest remittanceBackRabbitMqRequest) throws BizException {
        UserInfo userInfo = userService.queryByUid(remittanceBackRabbitMqRequest.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RemittanceBackRabbitMqRequest request) throws ServiceException {
        String reqStr = JSON.toJSONString(request);
        logger.info("接收NWD退汇消息 :{} ", reqStr);
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(request.getOrderNo());
        if (lendOrderExt == null) {
            logger.warn("OrderNo不存在 {}", request.getOrderNo());
            return convertToDto(null);
        }
        if (!LendOrderExtStatusEnum.SUCCESS.name().equals(lendOrderExt.getStatus())) {
            logger.warn("只有借款成功才能退汇");
            return convertToDto(null);
        }
        LendResultRabbitMqRequest lendResultreq = new LendResultRabbitMqRequest();
        lendResultreq.setUid(request.getUid());
        lendResultreq.setOrderNo(request.getOrderNo());
        lendResultreq.setLendStatus(LendStatusCode.lendFailed);
        lendResultreq.setFailedReason("人工发起退汇");
        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(lendResultreq);
        if (lendOrder == null) {
            logger.warn("退汇更新失败.");
            throw new ServiceException(Constants.FAIL_MSG_REMITTANCE);
        }

        HttpReqContextLocal.get().refreshArgument("serviceDataOrder", lendOrder);
        // 处理还款计划请求并获取还款计划响应
        // 处理并获取放款查询响应
        LendQueryResponse lendQueryResponse = lendQueryV2HandlerService.handle(LendQueryRequest.builder()
                .thirdOrderNo(lendOrder.getSerial())
                .userId(lendOrder.getCuid()).build());

        // 从渠道配置中获取通知配置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(request.getChannel());
        String lendResultNotify = channelConfig.getLendConfig().getLendResultNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        // 向指定渠道发送还款计划通知
        configNotifyService.egressPost(lendOrder.getChannel(), egressAlias, lendResultNotify, lendResultNotify,
                JSON.toJSONString(lendQueryResponse), Maps.newHashMap(), null, true);
        return convertToDto(null);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object o) {
        return RabbitMqProcessResponse.builder().build();
    }
}
