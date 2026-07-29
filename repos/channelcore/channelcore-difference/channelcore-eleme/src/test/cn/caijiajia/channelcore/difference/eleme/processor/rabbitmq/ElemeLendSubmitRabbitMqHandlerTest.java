package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.eleme.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.H5LendSubmitRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.DistributedPipelineServiceImpl;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.processor.pipeline.LendSyncAuditStatusV2Pipeline;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ElemeLendSubmitRabbitMqHandlerTest  extends PowerMockBaseTest {

    @InjectMocks
    ElemeLendSubmitRabbitMqHandler elemeLendSubmitRabbitMqHandler;
    @Mock
    private Configs configs;

    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private IAccountService accountService;
    @Mock
    private IUserService userService;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Mock
    private LendSyncAuditStatusV2Pipeline lendSyncAuditStatusV2Pipeline;
    @Mock
    private DistributedPipelineServiceImpl distributedPipelineService;


    @Test
    public void verifyParameter() {
        H5LendSubmitRequest request=new H5LendSubmitRequest();
        elemeLendSubmitRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        H5LendSubmitRequest request=new H5LendSubmitRequest();

        UserInfo userInfo=new UserInfo();
        try {
            when(userInfoWrapMapper, "queryByUidAndChannel", any(),any()).thenReturn(userInfo);

            //2
            CardWrapper cardWrapper=new CardWrapper();
            CardVo cardVo=new CardVo();
            cardWrapper.setCard(cardVo);
            when(cardBasicService, "getCardByCardId", any()).thenReturn(cardWrapper);
            //3

            AccountsResp account = new AccountsResp();
            when(accountService, "getAccount", any(),any()).thenReturn(account);

        } catch (Exception e) {
            e.printStackTrace();
        }

        request.setLendAmount("2212");
        request.setStage("21");
        elemeLendSubmitRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        H5LendSubmitRequest request=new H5LendSubmitRequest();
        elemeLendSubmitRabbitMqHandler.convertToDo(request);
    }

    @Test
    public void convertToDto() {
        elemeLendSubmitRabbitMqHandler.convertToDto(new Object());
    }
}