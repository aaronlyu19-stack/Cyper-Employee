package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongLendResultRabbitMqHandlerTest extends PowerMockBaseTest{

    @InjectMocks
    BairongLendResultRabbitMqHandler bairongLendResultRabbitMqHandler;
    @Mock
    private Configs configs;

    @Mock
    private IUserService userService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private CommonService commonService;
    @Mock
    private ICreditQueryService creditQueryService;

    @Test
    public void verifyParameter() {
        LendResultRabbitMqRequest request=new LendResultRabbitMqRequest();
        bairongLendResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        LendResultRabbitMqRequest request=new LendResultRabbitMqRequest();
        UserApply ua = new UserApply();
        try {
            //1
            when(creditQueryService, "getUserApplyPass", any(),any()).thenReturn(ua);
            //2
            LendOrder lendOrder =new LendOrder();
            lendOrder.setSerial("100000");
            lendOrder.setAmount(2212L);
            lendOrder.setLentTime(DateUtil.getNewDate());
            when(lendBasicService, "dealLendResult", any()).thenReturn(lendOrder);

        } catch (Exception e) {
            e.printStackTrace();
        }
        request.setCustomerIRR(BigDecimal.TEN);
        bairongLendResultRabbitMqHandler.handle(request);
    }

    @Test
    public void handle01() {
        HttpReqContextLocal.creation();
        LendResultRabbitMqRequest request=new LendResultRabbitMqRequest();
        bairongLendResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        bairongLendResultRabbitMqHandler.convertToDo(new LendResultRabbitMqRequest());
    }

    @Test
    public void convertToDto() {
        bairongLendResultRabbitMqHandler.convertToDto(new Object());
    }
}