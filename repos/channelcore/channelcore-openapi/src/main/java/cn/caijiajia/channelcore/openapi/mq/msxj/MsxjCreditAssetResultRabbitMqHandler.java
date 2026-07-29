package cn.caijiajia.channelcore.openapi.mq.msxj;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Map;


/**
 * 授信资方审核结果通知
 *
 */
@RabbitMqHandler(routeName = SystemConstant.MSXJ_ROUTENAME, routeKey = "channelcore.queue.asset.auditResult", describe = "【消息】授信资方审核结果通知")
public class MsxjCreditAssetResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditAssetResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private BizFlowExeService bizFlowExeService;

    @Override
    public void verifyParameter(CreditAssetResultRabbitMqRequest request) {

    }

    /**
     * 处理授信资方审核结果的消息。
     *
     * @param request 包含授信资方审核结果的请求对象。
     * @return 返回一个空的RabbitMqProcessResponse对象，表示处理完成。
     */
    @Override
    public RabbitMqProcessResponse handle(CreditAssetResultRabbitMqRequest request) {
        // 记录接收到的授信资方审核结果消息
        logger.info("{}接收授信资方审核结果消息:{}",SystemConstant.MSXJ_ROUTENAME, JSON.toJSON(request));
        // 获取当前渠道信息
        String channel = HttpReqContextLocal.getChannel();
        // 根据渠道和法律ID获取配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(channel, request.getLawId(), CommonGraySwitch.CREDIT_CONFIG);
        // 检查渠道配置是否合法
        if (StringUtils.isBlank(channelConfig.getChannel())) {
            logger.warn("{}资方审核结果->非api渠道:{}..",SystemConstant.MSXJ_ROUTENAME, channel);
            // 非法渠道，终止处理
            throw new TerminationException(RabbitMqProcessResponse.builder().build());
        }
        // 检查审核结果是否为最终状态
        if (!CreditStatusEnum.ACCEPTED.name().equals(request.getResult()) && !CreditStatusEnum.DENIED.name().equals(request.getResult())) {
            logger.warn("{}接收授信资方审核结果->非终态:{}..",SystemConstant.MSXJ_ROUTENAME, channel);
            // 非最终状态，终止处理
            throw new TerminationException(RabbitMqProcessResponse.builder().build());
        }
        // 回调业务流
        String requestNo = request.getLawId();
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(BizFact.CREDIT_RESULT.getCode(), Indicator.Y.name());
        facts.put(BizFact.CREDIT_RESULT_REQUEST.getCode(), request);
        // 执行业务流程回调
        bizFlowExeService.callBackBizFlow(requestNo, facts);
        // 返回空响应对象
        return RabbitMqProcessResponse.builder().build();

    }

    /**
     * 将请求转换为待处理的RabbitMQ响应对象。
     *
     * 此方法目前仅用于构建一个空的RabbitMQ处理响应对象。具体的响应构建逻辑可能根据实际业务需求进行扩展。
     *
     * @param request 来自客户端的请求对象，当前未使用，但保留以备将来可能的使用。
     * @return 返回一个空的RabbitMQ处理响应对象。
     */
    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }


    /**
     * 将给定的值转换为RabbitMqProcessResponse对象。
     * 此方法目前实现在不使用传入值的情况下创建一个空的RabbitMqProcessResponse对象。
     *
     * @param value 传入的值，当前实现中未使用。
     * @return 返回一个新的、空的RabbitMqProcessResponse对象。
     */
    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}
