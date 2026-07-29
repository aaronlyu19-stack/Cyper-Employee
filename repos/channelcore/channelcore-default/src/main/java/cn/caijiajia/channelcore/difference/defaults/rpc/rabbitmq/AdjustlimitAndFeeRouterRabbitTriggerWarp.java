package cn.caijiajia.channelcore.difference.defaults.rpc.rabbitmq;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RabbitTriggerWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.rpc.rabbitmq.RabbitMsgLegalityVerifier;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;

@Service
public class AdjustlimitAndFeeRouterRabbitTriggerWarp extends GetwayRouterRabbitTrigger {
    @Autowired
    private RabbitTriggerWrapMapper rabbitTriggerWrapMapper;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private Configs configs;

    /**
     * 调额调价消息解析实现
     */
    public class AdjustlimitAndFeeVerifier implements RabbitMsgLegalityVerifier {

        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> businessTypes = (List<String>) JSONPath.read(bodyData, "$..businessType");
            if (null == businessTypes || businessTypes.isEmpty()) return;
            //////账户类型 CASH BT API_XXXXX
            String businessType = businessTypes.get(0);
            Map<String, JSONObject> channel_params = configs.getChannelParams();
            List<String> configBusiT = new ArrayList<String>();
            channel_params.keySet().stream().forEach(channel -> {
                String b_t = configsUtil.getChannelBusinessType(channel);
                configBusiT.add(b_t);
            });
            /////// businessType 是否包含  消息businessType可能会存在 API_ASSET_PPD这种情况
            boolean hittag = false;
            for (String configBusiType : configBusiT) {
                if (businessType.contains(configBusiType)) {
                    hittag = true;
                    break;
                }
            }
            if (!hittag) {
                log.info("消息 businessType:{} 类型 ,被忽略 !", businessType);
                return;
            }
            /////// 遍历 uid 对应 channel
            @SuppressWarnings("unchecked")
            List<String> uids = (List<String>) JSONPath.read(bodyData, "$..uid");
            for (int i = 0, maxFor = 5; (maxFor > i && i < uids.size()); i++) {
                String uid = uids.get(i);
                UserApply userApply = rabbitTriggerWrapMapper
                        .getUserApplyPass(uid);
                if (null == userApply) {
                    continue;
                } else {
                    rabbitMqReq.setRouteName(userApply.getChannel());
                    break;
                }

            }
            
        }

        

        @Override
        public String[] routeKeyName() {
            return new String[]{"channelcore.queue.adjustlimitAndFee"};
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        super.afterPropertiesSet();
        rabbitMsgLegalityVerifiers.add(new AdjustlimitAndFeeVerifier());
    }
}
