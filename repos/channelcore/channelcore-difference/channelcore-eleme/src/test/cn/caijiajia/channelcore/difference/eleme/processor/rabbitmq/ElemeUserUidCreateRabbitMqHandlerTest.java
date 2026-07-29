package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.eleme.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.UserUidCreateRabbitMqRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.track.action.TrackActionUploadService;
import cn.caijiajia.channelcore.service.config.Configs;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.annotation.Resource;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ElemeUserUidCreateRabbitMqHandlerTest  extends PowerMockBaseTest {

    @InjectMocks
    ElemeUserUidCreateRabbitMqHandler elemeUserUidCreateRabbitMqHandler;
    @Mock
    private Configs configs;
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private TrackActionUploadService trackActionUpload;
    @Mock
    private UserInfoMapper userInfoMapper;

    @Test
    public void verifyParameter() {
        UserUidCreateRabbitMqRequest request=new UserUidCreateRabbitMqRequest();
        elemeUserUidCreateRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        UserUidCreateRabbitMqRequest request=new UserUidCreateRabbitMqRequest();
        HttpReqContextLocal.creation();

        try {
//            when(userInfoWrapMapper, "queryByCuidAndChannel", any(),any()).thenReturn(userInfo);
        } catch (Exception e) {
            e.printStackTrace();
        }

        elemeUserUidCreateRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        elemeUserUidCreateRabbitMqHandler.convertToDo(new UserUidCreateRabbitMqRequest());
    }

    @Test
    public void convertToDto() {
        elemeUserUidCreateRabbitMqHandler.convertToDto(new Object());
    }
}