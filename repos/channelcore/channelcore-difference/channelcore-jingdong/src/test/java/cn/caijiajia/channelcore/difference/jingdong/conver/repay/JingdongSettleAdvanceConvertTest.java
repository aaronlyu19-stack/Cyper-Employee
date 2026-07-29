package cn.caijiajia.channelcore.difference.jingdong.conver.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2025/2/18 11:12
 */
public class JingdongSettleAdvanceConvertTest {

    @InjectMocks
    private JingdongSettleAdvanceConvert convert;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
        convert.convertorToRequest("{\"paymentNo\":\"21220713444524766\",\"applyNo\":\"3220713448392241\",\"userId\":\"0dbe3f8d71614ce4be6e28076c5373d6\"}");
    }

    @Test
    public void convertToDto() {
        DefaultResponseBody response = DefaultResponseBody.builder().result(RespChannelCoreCode.STATUS_S.getCode()).build();
        convert.convertToDto(response);

        response = DefaultResponseBody.builder().result(RespChannelCoreCode.STATUS_F.getCode()).build();
        convert.convertToDto(response);
    }
}