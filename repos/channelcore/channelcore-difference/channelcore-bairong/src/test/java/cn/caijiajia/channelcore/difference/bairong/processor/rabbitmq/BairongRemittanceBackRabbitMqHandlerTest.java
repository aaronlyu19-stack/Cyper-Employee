package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.mqdto.RemittanceBackRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongRemittanceBackRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    BairongRemittanceBackRabbitMqHandler bairongRemittanceBackRabbitMqHandler;
    @Mock
    private Configs configs;
    @Mock
    private IUserService userService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private CommonService commonService;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private ILendQueryService lendQueryService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Test
    public void verifyParameter() {
        RemittanceBackRabbitMqRequest request=new RemittanceBackRabbitMqRequest();
        bairongRemittanceBackRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        RemittanceBackRabbitMqRequest request=new RemittanceBackRabbitMqRequest();

        UserApply ua =new UserApply();
        try {
            //1
            when(creditQueryService, "getUserApplyPass", any(),any()).thenReturn(ua);
            //2
            LendOrderExt lendOrderExt = new LendOrderExt();
            lendOrderExt.setStatus(LendOrderExtStatusEnum.SUCCESS.name());
            when(lendOrderExtWrapMapper, "queryExtByOrderNo", any()).thenReturn(lendOrderExt);
            //3
            LendOrder lendOrder = new LendOrder();
            lendOrder.setSerial("100001");
            when(lendBasicService, "dealLendResult", any()).thenReturn(lendOrder);
        } catch (Exception e) {
            e.printStackTrace();
        }

        bairongRemittanceBackRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        bairongRemittanceBackRabbitMqHandler.convertToDo(new RemittanceBackRabbitMqRequest());
    }

    @Test
    public void convertToDto() {
        bairongRemittanceBackRabbitMqHandler.convertToDto(new Object());
    }
}