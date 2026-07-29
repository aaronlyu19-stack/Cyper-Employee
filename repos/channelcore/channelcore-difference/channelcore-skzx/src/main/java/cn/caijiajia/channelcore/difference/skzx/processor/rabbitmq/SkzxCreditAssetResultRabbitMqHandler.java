package cn.caijiajia.channelcore.difference.skzx.processor.rabbitmq;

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
 * 360数科智信结果推送处理器
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "channelcore.queue.asset.auditResult", describe = "【消息】360数科智信授信资方审核结果通知")
public class SkzxCreditAssetResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditAssetResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private BizFlowExeService bizFlowExeService;

    @Override
    public void verifyParameter(CreditAssetResultRabbitMqRequest request) {

    }

    @Override
    public RabbitMqProcessResponse handle(CreditAssetResultRabbitMqRequest request) {
        logger.info("360数科智信接收授信资方审核结果消息:{}", JSON.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();
        String requestNo = request.getLawId();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(channel, requestNo, CommonGraySwitch.CREDIT_CONFIG);
        if (StringUtils.isBlank(channelConfig.getChannel())) {
            logger.warn("360数科智信接收授信资方审核结果->非api渠道:{}..", channel);
            throw new TerminationException(RabbitMqProcessResponse.builder().build());
        }
        if (!CreditStatusEnum.ACCEPTED.name().equals(request.getResult()) && !CreditStatusEnum.DENIED.name().equals(request.getResult())) {
            logger.warn("360数科智信接收授信资方审核结果->非终态:{}..", channel);
            throw new TerminationException(RabbitMqProcessResponse.builder().build());
        }
        // 回调业务流
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(BizFact.CREDIT_RESULT.getCode(), Indicator.Y.name());
        facts.put(BizFact.CREDIT_RESULT_REQUEST.getCode(), request);
        bizFlowExeService.callBackBizFlow(requestNo, facts);
        return RabbitMqProcessResponse.builder().build();

    }

    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}
