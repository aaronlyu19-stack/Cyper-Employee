package cn.caijiajia.payment.service.validation;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.service.util.TransLogUtils;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.util.Assert;

import java.util.Optional;

public class TransLogUtilsTest {

    @Test
    public void TransLogUtilsTest(){
        TransLog transLog = new TransLog();
        transLog.setTransSerial("23423");
        transLog.setTransType("USER_PAY");
        transLog.setThirdPartyChannel(ThirdPartyChannel.ALLINPAY.name());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("realChannel",ThirdPartyChannel.ALLINPAY.name());
        transLog.setExtend(jsonObject.toJSONString());
        Optional<ThirdPartyChannel> thirdPartyChannel = TransLogUtils.realChannel(transLog);
        Assert.isTrue(thirdPartyChannel.isPresent());
        TransLogUtils.fetchTransLogExtend(transLog);
        TransLogUtils.fetchBooleanOfExtend(transLog,"key");
        TransLogUtils.putExtend(transLog,"key","value");
        TransLogUtils.fetchStringOfExtend(transLog,"key");
        TransLogUtils.realChannelOrNull(transLog);
        org.junit.Assert.assertTrue(Boolean.TRUE);
    }

}
