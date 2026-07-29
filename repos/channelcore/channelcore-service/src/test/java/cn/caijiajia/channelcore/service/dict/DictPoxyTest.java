package cn.caijiajia.channelcore.service.dict;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2023-02-23 2:41 下午
 */
@Ignore
public class DictPoxyTest extends PowerMockBaseTest {


    @Mock
    DictPoxy dictPoxy;

    @Test
    public void getDictErrorMsg() throws Exception {
        String str = dictPoxy.getDictErrorMsg(CommonConsts.API_ORDER_SOLD_REPAY_CODE, "AQY", ChannelBusinessErrorEnum.SERVICE_ERROR);
        System.out.println(str);
    }

}
