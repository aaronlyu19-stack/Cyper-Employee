package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.channelcore.config.constants.InterfaceTypeEnum;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendQueryHandlerService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.config.constants.RouteKey.LEND_RESULT_NOTIFY;

/**
 * 借款结果处理
 * @author wuxiaoxing
 * @date 2022/11/2 15:05
 */
@Slf4j
@Service
public class KsqbLendResultServiceImpl implements ILendResultService {

    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private LendQueryHandlerService lendQueryHandlerService;
    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private InterfaceService interfaceService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.KSQB_ROUTENAME;
    }

    /**
     * 处理借款结果的函数。
     *
     * @param request 借款结果的RabbitMQ请求对象，包含借款的详细信息。
     *
     * 该方法首先会将请求对象转换为JSON字符串并记录日志。
     * 然后调用借呗基础服务处理借款结果，如果处理结果为null，则记录警告日志并返回。
     * 如果处理结果不为null，则调用通知服务通知相关借款信息。
     */
    @Override
    public void dealLendResult(LendResultRabbitMqRequest request) {
        String logJsonStr = JSON.toJSONString(request);
        log.info(getCreditChannel() + "接收借款结果消息 : {}", logJsonStr);

        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            log.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return;
        }
        // 发送通知
        notify(lendOrder);
    }

    /**
     * 放款回调接口。该方法用于处理贷款订单的放款回调操作。当收到放款回调请求时，会首先检查贷款订单的状态，确保其处于创建或处理中状态。
     * 如果订单状态符合条件，则会通过相应的渠道配置，对放款结果进行通知。
     *
     * @param lendOrder 贷款订单对象，包含订单的各种信息如状态、渠道、用户ID等。
     */
    public void notify(LendOrder lendOrder) {
        // 检查订单状态是否为创建或处理中，如果不是，则进行放款结果的通知流程
        if (!LendOrderStatusEnum.CREATED.name().equals(lendOrder.getLoanStatus()) &&
                !LendOrderStatusEnum.PROCESSING.name().equals(lendOrder.getLoanStatus())) {
            // 初始化和刷新请求上下文
            HttpReqContextLocal.creation();
            HttpReqContextLocal.get().refreshArgument("serviceDataOrder", lendOrder);
            // 获取渠道配置信息，用于后续的通知
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendOrder.getChannel());
            // 处理并获取放款查询响应
            LendQueryResponse lendQueryResponse = lendQueryHandlerService.handle(LendQueryRequest.builder()
                    .thirdOrderNo(lendOrder.getSerial())
                    .userId(lendOrder.getCuid()).build());
            // 提取渠道配置中的放款结果通知信息和出金别名
            String lendResultNotify = channelConfig.getLendConfig().getLendResultNotify();
            String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

            InterfaceConfig interfaceConfig = interfaceService.loadInterfaceConfig(lendOrder.getChannel(), InterfaceTypeEnum.HTTP_OUT.name(), LEND_RESULT_NOTIFY);
            String notify = configNotifyService.convertInner2Outer(interfaceConfig,lendOrder.getChannel(),JSON.toJSONString(lendQueryResponse));

            // 发送放款结果通知
            configNotifyService.egressPost(lendOrder.getChannel(), egressAlias, LEND_RESULT_NOTIFY, lendResultNotify,
                    notify, Maps.newHashMap(), null, false);
        }
    }

    @Override
    public void lendAuditResultNotify(String serial, String channel) {
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(serial, channel);
        if (!LendOrderStatusEnum.CREATED.name().equals(lendOrder.getLoanStatus()) &&
                !LendOrderStatusEnum.PROCESSING.name().equals(lendOrder.getLoanStatus())) {
            notify(lendOrder);
        }
    }

    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {
    }

}
