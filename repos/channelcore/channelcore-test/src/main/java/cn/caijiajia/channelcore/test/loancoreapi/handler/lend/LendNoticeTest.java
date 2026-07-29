package cn.caijiajia.channelcore.test.loancoreapi.handler.lend;

import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.lend.LendResultNoticeSendBO;
import cn.caijiajia.channelcoreapi.service.lend.LendNoticeService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 借款通知调用报文网关
 *
 * @author liuchenglong
 * @date 2025-03-03 16:16
 */
class LendNoticeTest extends BaseIntegrationTest {

    @Autowired
    private LendNoticeService lendNoticeService;

    @Test
    void testLendResultNoticeSuccess() {
        LendConfig lendConfig = super.parseObject("lend/lend_config.json", LendConfig.class);
        BaseChannelGwResult baseChannelGwResult =
                lendNoticeService.lendResultNotice(lendConfig.getLendResultNotify(),
                        new LendResultNoticeSendBO()
                                .setCuid("123")
                                .setChannel("test")
                                .setChannelLoanId("test_ChannelLoanId")
                                .setChannelLendSerial("test_ChannelLendSerial"));

        Assertions.assertNotNull(baseChannelGwResult);
        Assertions.assertEquals(ChannelGwStatus.SUCCESS, baseChannelGwResult.getStatus());
    }
}
