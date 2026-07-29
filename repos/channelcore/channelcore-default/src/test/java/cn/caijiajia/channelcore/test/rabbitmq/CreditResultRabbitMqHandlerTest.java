package cn.caijiajia.channelcore.test.rabbitmq;

import cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq.CreditResultRabbitMqHandler;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-11 15:18:12
*/
@Ignore
public class CreditResultRabbitMqHandlerTest extends PowerMockBaseTest {
@InjectMocks
private CreditResultRabbitMqHandler creditResultRabbitMqHandler;

    @Mock
    private ICreditResultService iCreditResultService;
    @Mock
    private ICreditQueryService iCreditQueryService;
    @Mock
    private CommonService commonService;
    @Mock
    private ConfigsUtil configsUtil;
    @Test
    public void handle() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,"test");
        CreditResultRabbitMqRequest mqRequest=new CreditResultRabbitMqRequest();
        JSONObject channelParam=new JSONObject();
        channelParam.put("accessTypeList", Lists.newArrayList());
        channelParam.put("bindCardBizFlowNo","1111");
        channelParam.put("test",channelParam);

        when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);

        creditResultRabbitMqHandler.handle(mqRequest);
    }
}

