package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.eleme.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.H5CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.track.action.TrackActionUploadService;
import cn.caijiajia.channelcore.service.config.Configs;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ElemeApplySubmitRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    ElemeApplySubmitRabbitMqHandler elemeApplySubmitRabbitMqHandler;
    @Mock
    private Configs configs;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private TrackActionUploadService trackActionUpload;
    @Mock
    private ICreditResultService creditResultService;
    @Mock
    private CommonService commonService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;

    @Before
    public void setUp() throws Exception {
        HttpReqContextLocal.creation();

        try {
            UserInfo userInfo =new UserInfo();
            when(userInfoWrapMapper, "queryByUidAndChannel", any(),any()).thenReturn(userInfo);

            //2
//            PowerMockito.doNothing().when(userApplyLogWrapMapper).insertSelective(new UserApplyLog());
        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    @Test
    public void verifyParameter() {
        elemeApplySubmitRabbitMqHandler.verifyParameter(new H5CreditApplyRequest());
    }

    @Test
    public void handle() {
        H5CreditApplyRequest request=new H5CreditApplyRequest();
        HttpReqContextLocal.creation();

        H5CreditApplyRequest.ApplyInfoBO applyInfoBO =new H5CreditApplyRequest.ApplyInfoBO ();
        H5CreditApplyRequest.UserBaseInfoBO userBaseInfoBO= new H5CreditApplyRequest.UserBaseInfoBO();
        userBaseInfoBO.setMobile("18721988798");
        applyInfoBO.setUserBaseInfoBO(userBaseInfoBO);
        request.setApplyInfoBO(applyInfoBO);
        elemeApplySubmitRabbitMqHandler.handle(request);
    }

    @Test
    public void saveApplyInfo() {
        H5CreditApplyRequest request=new H5CreditApplyRequest();
        HttpReqContextLocal.creation();

        H5CreditApplyRequest.ApplyInfoBO applyInfoBO =new H5CreditApplyRequest.ApplyInfoBO ();
        H5CreditApplyRequest.UserBaseInfoBO userBaseInfoBO= new H5CreditApplyRequest.UserBaseInfoBO();
        userBaseInfoBO.setMobile("18721988798");
        applyInfoBO.setUserBaseInfoBO(userBaseInfoBO);
        request.setApplyInfoBO(applyInfoBO);
        elemeApplySubmitRabbitMqHandler.saveApplyInfo(request);
    }

    @Test
    public void convertToDo() {
        elemeApplySubmitRabbitMqHandler.convertToDo(new H5CreditApplyRequest());
    }

    @Test
    public void convertToDto() {
        elemeApplySubmitRabbitMqHandler.convertToDto(new Object());
    }
}