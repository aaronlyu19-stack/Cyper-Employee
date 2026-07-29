package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.eleme.PowerMockBaseTest;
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

public class ElemeLendResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    ElemeLendResultRabbitMqHandler elemeLendResultRabbitMqHandler;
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
        LendResultRabbitMqRequest request=new  LendResultRabbitMqRequest();
        elemeLendResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        LendResultRabbitMqRequest request=new  LendResultRabbitMqRequest();
        HttpReqContextLocal.creation();

        try {
            //1
            UserApply ua = new UserApply();
            when(creditQueryService, "getUserApplyPass", any(),any()).thenReturn(ua);

            //2
            LendOrder lendOrder = new LendOrder();
            lendOrder.setLentTime(DateUtil.getNewDate());
            lendOrder.setStage(2);

            when(lendBasicService, "dealLendResult", any()).thenReturn(lendOrder);

        } catch (Exception e) {
            e.printStackTrace();
        }
        request.setCustomerIRR(BigDecimal.TEN);
        request.setLendStatus(LendStatusCode.lent);
        elemeLendResultRabbitMqHandler.handle(request);
    }

    @Test
    public void handle01() {
        LendResultRabbitMqRequest request=new  LendResultRabbitMqRequest();
        HttpReqContextLocal.creation();

        try {
            //1
            UserApply ua = new UserApply();
            when(creditQueryService, "getUserApplyPass", any(),any()).thenReturn(ua);

            //2
            LendOrder lendOrder = new LendOrder();
            lendOrder.setLentTime(DateUtil.getNewDate());
            lendOrder.setStage(2);
            lendOrder.setAmount(12121L);
            lendOrder.setUpdatedAt(DateUtil.getNewDate());
            when(lendBasicService, "dealLendResult", any()).thenReturn(lendOrder);

        } catch (Exception e) {
            e.printStackTrace();
        }
        request.setCustomerIRR(BigDecimal.TEN);
        request.setLendStatus(LendStatusCode.rejected);
        elemeLendResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        elemeLendResultRabbitMqHandler.convertToDo(new  LendResultRabbitMqRequest());
    }

    @Test
    public void convertToDto() {
        elemeLendResultRabbitMqHandler.convertToDto(new Object());
    }
}