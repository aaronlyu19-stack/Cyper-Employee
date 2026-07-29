package cn.caijiajia.channelcore.openapi.mq.dxm;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.entity.mqdto.RemittanceBackRabbitMqRequest;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;


@Ignore
public class DxmRemittanceBackRabbitMqHandlerTest{

    @InjectMocks
    private DxmRemittanceBackRabbitMqHandler dxmRemittanceBackRabbitMqHandler;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private IUserService userService;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void handle() {
        RemittanceBackRabbitMqRequest request = new RemittanceBackRabbitMqRequest();
        request.setUid("941d61d5-875f-41c1-bf22-fce58ac348ad");
        request.setOrderNo("AS202411281000004");
        request.setChannel("DXM");
        Mockito.when(lendOrderExtWrapMapper.queryExtByInnerSerial(Mockito.anyString())).thenReturn(null);
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(Mockito.anyString())).thenReturn(null);
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(Mockito.anyString())).thenReturn(null);
        Mockito.when(userService.queryByUid(Mockito.anyString())).thenReturn(null);
        dxmRemittanceBackRabbitMqHandler.handle(request);

    }
}