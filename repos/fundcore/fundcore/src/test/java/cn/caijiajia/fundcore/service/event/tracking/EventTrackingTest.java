package cn.caijiajia.fundcore.service.event.tracking;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.common.SensorsDataMsgBo;
import cn.caijiajia.fundcore.infrustracture.mq.producer.EventTrackingProducer;
import com.alibaba.fastjson.JSON;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class EventTrackingTest extends BaseTest {

    @Autowired
    EventTrackingProducer eventTrackingProducer;

    @Test
    public void testSendConfirmBindCardFailedMsg() {
        String content = "{\"bankName\":\"XYFUND\",\"assetId\":null,\"assetAttribute\":\"轻资产\",\"uid\":\"72606c8b-79c8-417c-a7da-c54bf6acc896\",\"cardName\":\"邮储银行\",\"transCodeEnum\":\"TRY_BIND_CARD\",\"message\":\"申请状态异常\",\"applyTime\":1726662504623,\"lendAmount\":null,\"stage\":null,\"creditApplyNo\":\"XYCR2024080300000000000000006812\",\"certNo\":\"277158889201352721\",\"bankAccountNo\":null,\"creditNo\":\"XYCR2024080300000000000000006812\"}";
        SensorsDataMsgBo sensorsDataMsgBo = JSON.parseObject(content, SensorsDataMsgBo.class);
        eventTrackingProducer.sendConfirmBindCardFailedMsg(sensorsDataMsgBo);
    }
}
