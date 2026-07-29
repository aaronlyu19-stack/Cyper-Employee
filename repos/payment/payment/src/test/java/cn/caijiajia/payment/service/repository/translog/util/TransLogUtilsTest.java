package cn.caijiajia.payment.service.repository.translog.util;

import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.service.util.TransLogUtils;
import org.junit.Assert;
import org.junit.Test;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019/9/25
 */
public class TransLogUtilsTest {

    @Test
    public void testRealChannel() {
        Optional<ThirdPartyChannel> channel;
        TransLog transLog = new TransLog();
        transLog.setThirdPartyChannel(ThirdPartyChannel.ALLINPAY.name());

        transLog.setExtend("{}");
        channel = TransLogUtils.realChannel(transLog);
        Assert.assertEquals(ThirdPartyChannel.ALLINPAY, channel.orElse(null));

        transLog.setExtend("{\"optimize\": true, \"realChannel\": \"ALLINCONTRACTPAY\"}");
        channel = TransLogUtils.realChannel(transLog);
        Assert.assertEquals(ThirdPartyChannel.ALLINCONTRACTPAY, channel.orElse(null));

        transLog.setExtend("{\"optimize\": true, \"realChannel\": \"BAIDUFULLCARDPAY\"}");
        channel = TransLogUtils.realChannel(transLog);
        Assert.assertEquals(ThirdPartyChannel.BAIDUFULLCARDPAY, channel.orElse(null));

        transLog.setExtend("{\"optimize\": true, \"realChannel\": \"BAIDUPAY\"}");
        channel = TransLogUtils.realChannel(transLog);
        Assert.assertEquals(ThirdPartyChannel.ALLINPAY, channel.orElse(null));

        transLog.setExtend("{\"optimize\": true, \"channel\": \"BAOFOOPAY\"}");
        channel = TransLogUtils.realChannel(transLog);
        Assert.assertEquals(ThirdPartyChannel.ALLINPAY, channel.orElse(null));

        transLog.setThirdPartyChannel(ThirdPartyChannel.KUAIQIANPAY.name());
        transLog.setExtend("{\"optimize\": true, \"realChannel\": \"BAIDUFULLCARDPAY\"}");
        channel = TransLogUtils.realChannel(transLog);
        Assert.assertEquals(ThirdPartyChannel.BAIDUFULLCARDPAY, channel.orElse(null));

        transLog.setThirdPartyChannel("haha");
        transLog.setExtend("{\"optimize\": true, \"channel\": \"BAIDUFULLCARDPAY\"}");
        channel = TransLogUtils.realChannel(transLog);
        Assert.assertFalse(channel.isPresent());
    }
}
