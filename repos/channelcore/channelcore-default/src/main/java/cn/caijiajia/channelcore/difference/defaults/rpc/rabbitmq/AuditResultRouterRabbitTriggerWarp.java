package cn.caijiajia.channelcore.difference.defaults.rpc.rabbitmq;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONPath;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.rpc.rabbitmq.RabbitMsgLegalityVerifier;

@Service
public class AuditResultRouterRabbitTriggerWarp extends GetwayRouterRabbitTrigger {
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    /**
     * 授信结果消息解析实现
     */
    public class AuditRepayResultVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> lawids = (List<String>) JSONPath.read(bodyData, "$..lawId");
            String lawid = lawids.get(0);
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogByLawId(lawid);
            if (userApplyLog != null) {
                rabbitMqReq.setRouteName(userApplyLog.getChannel());
            }
        }

        @Override
        public String[] routeKeyName() {
            return new String[]{"channelcore.queue.auditResultMsg"};
        }
    }



    /**
     * (授信)资方审核结果消息解析实现
     */
    public class AuditAssetResultVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> lawids = (List<String>) JSONPath.read(bodyData, "$..lawId");
            String lawid = lawids.get(0);
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogByLawId(lawid);
            if (userApplyLog != null) {
                rabbitMqReq.setRouteName(userApplyLog.getChannel());
            }
        }

        @Override
        public String[] routeKeyName() {
            return new String[]{"channelcore.queue.asset.auditResult"};
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        super.afterPropertiesSet();
        rabbitMsgLegalityVerifiers.add(new AuditRepayResultVerifier());
        rabbitMsgLegalityVerifiers.add(new AuditAssetResultVerifier());
    }
}
