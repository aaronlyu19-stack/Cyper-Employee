package cn.caijiajia.channelcore.openapi.mq.dxm;

import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 14:02
 */
@Ignore
public class DxmCreditAssetResultRabbitMqHandlerTest {

    @InjectMocks
    private DxmCreditAssetResultRabbitMqHandler dxmCreditAssetResultRabbitMqHandler;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private BizFlowExeService bizFlowExeService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "DXM");

        // Arrange
        CreditAssetResultRabbitMqRequest request = new CreditAssetResultRabbitMqRequest();
        request.setLawId("requestNo");
        request.setResult(CreditStatusEnum.ACCEPTED.name());

        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setChannel("channel");

        Mockito.when(configsUtil.fetchChannelConfig(Mockito.anyString(), Mockito.anyString(), Mockito.any())).thenReturn(channelConfig);
        Mockito.when(bizFlowExeService.callBackBizFlow(Mockito.anyString(), Mockito.anyMap())).thenReturn(null);

        // Act
        dxmCreditAssetResultRabbitMqHandler.handle(request);


    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}