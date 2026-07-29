package cn.caijiajia.channelcore.test.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq.LendResultRabbitMqHandler;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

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
public class LendResultRabbitMqHandlerTest extends PowerMockBaseTest {
@InjectMocks
private LendResultRabbitMqHandler lendResultRabbitMqHandler;

    @Mock
    private IUserService iUserService;
    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private CommonService commonService;
    @Test
    public void handle() throws Exception {
        LendResultRabbitMqRequest mqRequest=new LendResultRabbitMqRequest();
        LendOrder lendOrder =new LendOrder();
        lendOrder.setLoanStatus("LEND_SUCCESS");
        lendOrder.setUpdatedAt(new Date());
        when(iLendBasicService,"dealLendResult",any()).thenReturn(lendOrder);

        when(iLendBasicService,"queryBySerialAndChannel",any(),any()).thenReturn(lendOrder);

        lendResultRabbitMqHandler.handle(mqRequest);
    }
}

