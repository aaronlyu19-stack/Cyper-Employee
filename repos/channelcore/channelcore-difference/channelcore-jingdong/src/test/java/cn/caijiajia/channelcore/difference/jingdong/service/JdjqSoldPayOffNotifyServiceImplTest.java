package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq.JingdongRepayengineResultRabbitMqHandler;
import cn.caijiajia.channelcore.service.common.logmonitor.LogMonitorService;
import cn.caijiajia.channelcore.service.common.repay.impl.SoldPayOffService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/12/13 18:16
 */
public class JdjqSoldPayOffNotifyServiceImplTest {

    @InjectMocks
    private JdjqSoldPayOffNotifyServiceImpl service;

    @Mock
    private JingdongRepayengineResultRabbitMqHandler handler;

    @Mock
    private SoldPayOffService soldPayOffService;

    @Mock
    private LogMonitorService logMonitorService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getChannel() {
        service.getChannel();
    }

    @Test
    public void soldPayOffNotify() {

        Mockito.when(handler.notifyResult(Mockito.any(), Mockito.any(), Mockito.any()))
                        .thenReturn(new JingdongResponseBody());

        service.soldPayOffNotify(null,new LendOrder());
    }
}