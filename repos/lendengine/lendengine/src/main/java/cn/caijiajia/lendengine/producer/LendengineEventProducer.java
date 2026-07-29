package cn.caijiajia.lendengine.producer;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.mq.LendengineMsgTopic;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.lendengine.constant.LeEventSdkEnum;
import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * lendengine 事件发布
 *
 * @author 付晓飞
 * @date 2023/10/23 10:12 上午
 */
@Slf4j
@Service
public class LendengineEventProducer {

    @Autowired
    private EventProducer eventProducer;

    public void sendLendStepMonitorMsg(MonitorStepEnum step, Object monitorObj, String uid) {
        sendLendStepEvent(step, monitorObj, uid);
    }

    public void sendLendStepEvent(MonitorStepEnum step, Object monitorMsg, String uid) {
        LeEventSdkEnum eventEnum = null;
        try {
            switch (step) {
                case CREATE_ORDER:
                    eventEnum = LeEventSdkEnum.USR_LOAN_SBM_SUC;
                    break;
                case ORDER_RESULT:
                    eventEnum = LeEventSdkEnum.USR_LOAN;
                    break;
                default:
                    eventEnum = null;
            }
            if (eventEnum != null) {
                log.info(eventEnum.getExchange() + " send event : {}", monitorMsg);
                eventProducer.send(eventEnum.getCode(), (new Date()).getTime(), uid, monitorMsg);
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("上报事件消息异常", step, monitorMsg));
        }
    }

}
