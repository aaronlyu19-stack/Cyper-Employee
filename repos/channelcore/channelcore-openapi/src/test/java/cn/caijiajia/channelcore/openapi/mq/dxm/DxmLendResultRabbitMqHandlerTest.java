package cn.caijiajia.channelcore.openapi.mq.dxm;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 14:10
 */
@Ignore
public class DxmLendResultRabbitMqHandlerTest {

    @InjectMocks
    private DxmLendResultRabbitMqHandler dxmLendResultRabbitMqHandler;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private BizFlowExeService bizFlowExeService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void handle() {
        LendResultRabbitMqRequest request = new LendResultRabbitMqRequest();
        request.setInnerSerial("123456");
        request.setOrderNo("11111");
        request.setFirstOrderNo("11111");
        Mockito.when(lendOrderExtWrapMapper.queryExtByInnerSerial(Mockito.anyString())).thenReturn(null);
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(Mockito.anyString())).thenReturn(null);
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(Mockito.anyString())).thenReturn(null);
        Mockito.when(bizFlowExeService.callBackBizFlow(Mockito.anyString(), Mockito.anyMap())).thenReturn(null);

        dxmLendResultRabbitMqHandler.handle(request);

    }
}