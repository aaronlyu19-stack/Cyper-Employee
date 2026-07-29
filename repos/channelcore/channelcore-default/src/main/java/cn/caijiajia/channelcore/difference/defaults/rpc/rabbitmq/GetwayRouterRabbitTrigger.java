package cn.caijiajia.channelcore.difference.defaults.rpc.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RabbitTriggerWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.rpc.rabbitmq.BaseRabbitMqTrigger;
import cn.caijiajia.channelcore.module.remoting.rpc.rabbitmq.RabbitMsgLegalityVerifier;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.ExceedStatus;
import cn.caijiajia.loan.feignclient.constant.HbStatus;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;

/**
 * <strong> 网关路由触发器 </strong>
 * 目标：接收中台推送过来的事件 。
 * 动作：获取消息 > 验证消息是否合法 > 通过uid 或者 订单号找寻【grouping(服务组)、routeName(商户)】
 * > 消息处理者不在此组,转发direct-exchange(channelcore.exchange.router_event) | 通过消息 routeKey 路由到处理者 ;
 * 异常插入 pipeline组件
 *
 * @author shaowei.duan
 */
@Service
public class GetwayRouterRabbitTrigger extends BaseRabbitMqTrigger implements InitializingBean {
    @Autowired
    private RabbitTriggerWrapMapper rabbitTriggerWrapMapper;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    protected RabbitMqProcessRequest builderRequest(String strBody, Message message) {
        return RabbitMqProcessRequest
                .builder().bodyData(strBody).routeKey(message.getMessageProperties().getConsumerQueue())
                .messageId(message.getMessageProperties().getMessageId())
                .build();
    }

    /**
     * <strong>验证器*针对uid的数据校验</strong>
     *
     * @author shaowei.duan
     */
    public class UidRabbitMsgLegalityVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> uids = (List<String>) JSONPath.read(bodyData, "$..uid");
            for (int i = 0, maxFor = 5; (maxFor > i && i < uids.size()); i++) {
                String uid = uids.get(i);
                List<UserInfo> user = rabbitTriggerWrapMapper
                        .findByUid(uid);
                if (null == user || user.isEmpty()) continue;
                rabbitMqReq.setRouteName(user.get(0).getChannel());
                if (!user.isEmpty()) break;
            }
        }

        @Override
        public String[] routeKeyName() {
            return new String[] {"default"};
        }
    }


    /**
     * 授信结果消息解析实现
     */
    public class LawidRabbitMsgLegalityVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> lawids = (List<String>) JSONPath.read(bodyData, "$..lawId");
            String lawid = lawids.get(0);
            List<UserApply> userApply = userApplyWrapMapper.findByLawid(lawid);
            if (!CollectionUtils.isEmpty(userApply)) {
                rabbitMqReq.setRouteName(userApply.get(0).getChannel());
            }
        }

        @Override
        public String[] routeKeyName() {
            return new String[] {"channelcore.queue.auditResultMsg"};
        }
    }

    /**
     * 借款结果消息解析实现
     */
    public class FirstOrderNoRabbitMsgLegalityVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> firstOrderNos = (List<String>) JSONPath.read(bodyData, "$..firstOrderNo");
            String firstOrderNo = firstOrderNos.get(0);
            LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNo(firstOrderNo);
            if (lendOrder != null) {
                rabbitMqReq.setRouteName(lendOrder.getChannel());
            }
        }

        @Override
        public String[] routeKeyName() {
            return new String[] {"channelcore.queue.lendResult" , "default"};
        }
    }

    /**
     * 权益状态变更消息解析实现
     */
    public class EquityOrderStatusChangedRabbitMsgLegalityVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> firstOrderNos = (List<String>) JSONPath.read(bodyData, "$..orderNo");
            String firstOrderNo = firstOrderNos.get(0);
            LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByEquityOrderNo(firstOrderNo);
            if (lendOrderExt != null) {
                rabbitMqReq.setRouteName(lendOrderExt.getChannel());
            }
        }

        @Override
        public String[] routeKeyName() {
            return new String[] {"channelcore.queue.equityOrderStatusChanged" , "default"};
        }
    }

    /**
     * 还款结果消息解析实现
     */
    public class ChannelRabbitMsgLegalityVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> channels = (List<String>) JSONPath.read(bodyData, "$..orderNo");
            String channel = channels.get(0);
            rabbitMqReq.setRouteName(channel);
        }

        @Override
        public String[] routeKeyName() {
            return new String[] {"channelcore.queue.repayResult"};
        }
    }

    /**
     * 代扣消息解析实现
     */
    public class StageOrderNoRabbitMsgLegalityVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> stageOrderNos = (List<String>) JSONPath.read(bodyData, "$..stageOrderNo");
            String stageOrderNo = stageOrderNos.get(0);
            LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNo(stageOrderNo);
            if (lendOrder != null) {
                rabbitMqReq.setRouteName(lendOrder.getChannel());
            }
        }
        @Override
        public String[] routeKeyName() {
            return new String[] {"channelcore.queue.tradeMsg"};
        }
    }

    /**
     * 逾期消息解析实现
     */
    public class ExceedMsgVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> businessTypes = (List<String>) JSONPath.read(bodyData, "$..businessType");
            String businessType = businessTypes.get(0);
            @SuppressWarnings("unchecked")
            List<String> maxExceedStatus = (List<String>) JSONPath.read(bodyData, "$..maxExceedStatus");
            String exceedStatus = maxExceedStatus.get(0);
            final boolean match = Arrays.stream(ApiBusinessTypeEnum.values())
                    .anyMatch(apiBusinessTypeEnum -> apiBusinessTypeEnum.name().equals(businessType));
            if (match && !ExceedStatus.M0.name().equals(exceedStatus)) {
                rabbitMqReq.setRouteName("default");
            } else {
                rabbitMqReq.setRouteName(null);
            }
        }

        @Override
        public String[] routeKeyName() {
            return new String[] {"channelcore.queue.userExceed"};
        }
    }

    /**
     * 轻资产结清消息解析实现
     */
    public class apiLightOrderPayOffVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> stageOrderNos = (List<String>) JSONPath.read(bodyData, "$..orderNo");
            String stageOrderNo = stageOrderNos.get(0);
            @SuppressWarnings("unchecked")
            List<String> orderStatus = (List<String>) JSONPath.read(bodyData, "$..orderStatus");
            String status = orderStatus.get(0);
            if (StringUtils.isNoneBlank(stageOrderNo, status) && HbStatus.PAY_OFF.name().equals(status)) {
                LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(stageOrderNo);
                if (lendOrderExt != null && ApiBusinessTypeEnum.API_LIGHT.name().equals(lendOrderExt.getBusinessType())) {
                    rabbitMqReq.setRouteName("default");
                    return;
                }
            }
            rabbitMqReq.setRouteName(null);
        }
        @Override
        public String[] routeKeyName() {
            return new String[] {"channelcore.queue.fundcore.light.orderPayOff"};
        }
    }


    /**
     * 管制码
     */
    public class BlockCodeMsgVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            rabbitMqReq.setRouteName("default");
        }

        @Override
        public String[] routeKeyName() {
            return new String[] {"channelcore.queue.blockCode"};
        }
    }

    /**
     * API渠道发放优惠券
     */
    public class CreateCouponMsgVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> couponIds = (List<String>) JSONPath.read(bodyData, "$..couponId");
            String couponId = CollectionUtils.isEmpty(couponIds) ? null : couponIds.get(0);
            @SuppressWarnings("unchecked")
            List<String> applyToApps = (List<String>) JSONPath.read(bodyData, "$..applyToApp");
            String applyToApp = CollectionUtils.isEmpty(applyToApps) ? null : applyToApps.get(0);
            if (StringUtils.isNoneBlank(couponId, applyToApp)) {
                rabbitMqReq.setRouteName("default");
                return;
            }
            rabbitMqReq.setRouteName(null);
        }

        @Override
        public String[] routeKeyName() {
            return new String[] {"channelcore.queue.createCoupon"};
        }
    }

    /**
     * 重资产账户有效期过期
     */
    public class AccountExpireMsgVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> channels = (List<String>) JSONPath.read(bodyData, "$..channel");
            String channel = CollectionUtils.isEmpty(channels) ? null : channels.get(0);
            @SuppressWarnings("unchecked")
            List<String> activatedStatusList = (List<String>) JSONPath.read(bodyData, "$..activatedStatus");
            String activatedStatus = CollectionUtils.isEmpty(activatedStatusList) ? null : activatedStatusList.get(0);
            final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
            if (channelConfig != null && StringUtils.isNotBlank(channelConfig.getChannel()) && "INACTIVE".equals(activatedStatus)) {
                rabbitMqReq.setRouteName("default");
                return;
            }
            rabbitMqReq.setRouteName(null);
        }

        @Override
        public String[] routeKeyName() {
            return new String[] {"channelcore.exchange.accountExpire"};
        }
    }


    @Override
    public void afterPropertiesSet() throws Exception {
        rabbitMsgLegalityVerifiers.add(new UidRabbitMsgLegalityVerifier());
        rabbitMsgLegalityVerifiers.add(new LawidRabbitMsgLegalityVerifier());
        rabbitMsgLegalityVerifiers.add(new FirstOrderNoRabbitMsgLegalityVerifier());
        rabbitMsgLegalityVerifiers.add(new ChannelRabbitMsgLegalityVerifier());
        rabbitMsgLegalityVerifiers.add(new StageOrderNoRabbitMsgLegalityVerifier());
        rabbitMsgLegalityVerifiers.add(new ExceedMsgVerifier());
        rabbitMsgLegalityVerifiers.add(new apiLightOrderPayOffVerifier());
        rabbitMsgLegalityVerifiers.add(new BlockCodeMsgVerifier());
        rabbitMsgLegalityVerifiers.add(new CreateCouponMsgVerifier());
        rabbitMsgLegalityVerifiers.add(new AccountExpireMsgVerifier());
        rabbitMsgLegalityVerifiers.add(new EquityOrderStatusChangedRabbitMsgLegalityVerifier());
    }
}
