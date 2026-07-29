package cn.caijiajia.channelcore.openapi.convert.dxm.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/9/29 17:27
 */
public class DxmQueryCreditConvertServiceImplTest {

    @InjectMocks
    private DxmQueryCreditConvertServiceImpl dxmQueryCreditConvertService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void exceptionConvert() {
        String request = "{\"applyNo\":\"7193709238374651664\",\"userId\":\"2575716552648153764\"}";
        dxmQueryCreditConvertService.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getCode(),
                ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getMsg()), JSON.parseObject(request, QueryCreditRequest.class));
    }
}