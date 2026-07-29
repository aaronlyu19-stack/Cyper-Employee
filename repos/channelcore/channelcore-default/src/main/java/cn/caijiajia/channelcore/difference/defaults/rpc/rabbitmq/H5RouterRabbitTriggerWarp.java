package cn.caijiajia.channelcore.difference.defaults.rpc.rabbitmq;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONPath;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RabbitTriggerWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.rpc.rabbitmq.RabbitMsgLegalityVerifier;

@Service
public class H5RouterRabbitTriggerWarp extends GetwayRouterRabbitTrigger {
    @Autowired
    private RabbitTriggerWrapMapper rabbitTriggerWrapMapper;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;



    public class UserUidCreateVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> channels = (List<String>) JSONPath.read(bodyData, "$..channel");
            String channel = channels.get(0);
            rabbitMqReq.setRouteName(channel);
        }

        @Override
        public String[] routeKeyName() {
            return new String[]{"channelcore.queue.h5api.userUidCreate"};
        }
    }


    public class ApplySubmitVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> applyChannels = (List<String>) JSONPath.read(bodyData, "$..applyChannel");
            for (int i = 0, maxFor = 5; (maxFor > i && i < applyChannels.size()); i++) {
                String applyChannel = applyChannels.get(i);
                if (StringUtils.isBlank(applyChannel)) continue;
                rabbitMqReq.setRouteName(applyChannel);
            }
        }

        @Override
        public String[] routeKeyName() {
            return new String[]{"channelcore.queue.h5api.applySubmit"};
        }
    }

    public class LendSubmitVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            /////// 遍历 uid 对应 channel
            @SuppressWarnings("unchecked")
            List<String> uids = (List<String>) JSONPath.read(bodyData, "$..uid");
            for (int i = 0, maxFor = 5; (maxFor > i && i < uids.size()); i++) {
                String uid = uids.get(i);
                //由于存在重复授信的记录，根据uid查询授信通过记录确定渠道
                UserApply userApply=rabbitTriggerWrapMapper.getUserApplyPass(uid);
                if (null == userApply){
                    continue;
                }
                rabbitMqReq.setRouteName(userApply.getChannel());
                break;
            }
        }

        @Override
        public String[] routeKeyName() {
            return new String[]{"channelcore.queue.h5api.lendSubmit"};
        }
    }

    public class RepaySubmitVerifier implements RabbitMsgLegalityVerifier {
        @Override
        public void verifier(Request request) throws ServiceException {
            RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
            String bodyData = rabbitMqReq.getBodyData();
            /////// 遍历 uid 对应 channel
            @SuppressWarnings("unchecked")
            List<String> orderNos = (List<String>) JSONPath.read(bodyData, "$..orderNo");
            for (int i = 0, maxFor = 5; (maxFor > i && i < orderNos.size()); i++) {
                String orderNo = orderNos.get(i);
                LendOrder lendOrder = lendOrderWrapMapper
                        .queryByOrderNo(orderNo);
                if (null == lendOrder) {
                    continue;
                }
                rabbitMqReq.setRouteName(lendOrder.getChannel());
                break;
            }
        }

        @Override
        public String[] routeKeyName() {
            return new String[]{"channelcore.queue.h5api.repaySubmit"};
        }
    }


    @Override
    public void afterPropertiesSet() throws Exception {
        super.afterPropertiesSet();
        rabbitMsgLegalityVerifiers.add(new UserUidCreateVerifier());
        rabbitMsgLegalityVerifiers.add(new ApplySubmitVerifier());
        rabbitMsgLegalityVerifiers.add(new LendSubmitVerifier());
        rabbitMsgLegalityVerifiers.add(new RepaySubmitVerifier());
    }
}
