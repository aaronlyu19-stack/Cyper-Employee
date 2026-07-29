package cn.caijiajia.channelcore.difference.didi.processor.rabbitmq;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendQueryResponse;
import cn.caijiajia.channelcore.difference.didi.service.DidiLendInfoService;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiLendResultRabbitMqHandlerTest extends PowerMockBaseTest{

    @InjectMocks
    DidiLendResultRabbitMqHandler didiLendResultRabbitMqHandler;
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
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private DidiLendInfoService didiLendInfoService;

    @Test
    public void verifyParameter() {
        LendResultRabbitMqRequest request=new LendResultRabbitMqRequest();
        didiLendResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
          try {
            //1
            UserApply ua = new UserApply();
            when(creditQueryService, "getUserApplyPass", any(),any()).thenReturn(ua);
            //2
            LendOrder lendOrder = new LendOrder();
            when(lendBasicService, "dealLendResult", any()).thenReturn(lendOrder);
            //3
            UserInfo userInfo=new UserInfo();
            when(userInfoWrapMapper, "queryByCuid", any()).thenReturn(userInfo);
            //4
            DidiLendQueryResponse didiLendQueryResponse=new DidiLendQueryResponse();
            when(didiLendInfoService, "getLendInfo").thenReturn(didiLendQueryResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }

        LendResultRabbitMqRequest request=new LendResultRabbitMqRequest();
        request.setLendStatus(LendStatusCode.lent);
        didiLendResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        didiLendResultRabbitMqHandler.convertToDo(new LendResultRabbitMqRequest());
    }

    @Test
    public void convertToDto() {
        didiLendResultRabbitMqHandler.convertToDo(null);
    }

}