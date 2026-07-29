package cn.caijiajia.channelcore.difference.liantong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.liantong.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.annotation.Resource;

import java.math.BigDecimal;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class LiantongLendResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    LiantongLendResultRabbitMqHandler liantongLendResultRabbitMqHandler;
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
        liantongLendResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        LendResultRabbitMqRequest request=new LendResultRabbitMqRequest();

        try {
            UserApply ua = new UserApply();
            when(creditQueryService, "getUserApplyPass", any(),any()).thenReturn(ua);
            //2
            LendOrder lendOrder = new LendOrder();
            lendOrder.setAmount(121313130000L);
            lendOrder.setStage(12);
            lendOrder.setUpdatedAt(DateUtil.getNewDate());
            when(lendBasicService, "dealLendResult", any()).thenReturn(lendOrder);
        } catch (Exception e) {
            e.printStackTrace();
        }

        request.setLendStatus(LendStatusCode.lent);
        request.setLendTime(DateUtil.getNewDate());
        request.setCustomerIRR(BigDecimal.TEN);
        liantongLendResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        LendResultRabbitMqRequest request=new LendResultRabbitMqRequest();
        liantongLendResultRabbitMqHandler.convertToDo(request);
    }

    @Test
    public void convertToDto() {
        liantongLendResultRabbitMqHandler.convertToDto(new Object());
    }
}