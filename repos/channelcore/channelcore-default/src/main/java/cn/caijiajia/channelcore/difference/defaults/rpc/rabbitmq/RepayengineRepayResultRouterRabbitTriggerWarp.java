package cn.caijiajia.channelcore.difference.defaults.rpc.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.rpc.rabbitmq.RabbitMsgLegalityVerifier;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RepayengineRepayResultRouterRabbitTriggerWarp extends GetwayRouterRabbitTrigger {
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private Configs configs;

    public class ReRepayResultVerifier implements RabbitMsgLegalityVerifier {

        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            List<String> businessTypes = (List<String>) JSONPath.read(bodyData, "$..businessType");
            if (null == businessTypes || businessTypes.isEmpty()) return;

            //遍历获取第一个匹配API的业务类型
            String businessType = businessTypes.stream()
                    .filter(e-> ApiBusinessTypeEnum.API_ASSET.name().equals(e) || ApiBusinessTypeEnum.API_LIGHT.name().equals(e))
                    .findFirst().orElse(null);
            if(StringUtils.isBlank(businessType)){
                return;
            }
            /////// 遍历 orderNo 对应 channel
            List<String> orderNos = (List<String>) JSONPath.read(bodyData, "$..orderNo");
            for (int i = 0; i < orderNos.size(); i++) {
                String orderNo = orderNos.get(i);
                //由于存在重复授信的记录，根据orderNo查询授信通过记录确定渠道
                LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNo(orderNo);
                if (null == lendOrder) continue;
                rabbitMqReq.setRouteName(lendOrder.getChannel());
                if (lendOrder != null) break;
            }
        }

        @Override
        public String[] routeKeyName() {
            return new String[]{"channelcore.queue.repayengine.repayResult" };
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        super.afterPropertiesSet();
        rabbitMsgLegalityVerifiers.add(new ReRepayResultVerifier());
    }
}
