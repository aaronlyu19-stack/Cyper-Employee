package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoClosedMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import com.google.common.collect.Lists;
import org.joda.time.DateTime;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2024/9/20 16:42
 */
public class CloseAccountRabbitMqHandlerTest {

    @InjectMocks
    private CloseAccountRabbitMqHandler closeAccountRabbitMqHandler;

    @Mock
    private RestFulServiceContext restFulServiceContext;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserInfoClosedMapper userInfoClosedMapper;
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void handle() {
        Mockito.when(userApplyWrapMapper.findByUid(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApply> userApplyList = Lists.newArrayList();
                    UserApply userApply = new UserApply();
                    userApply.setStatus(CreditStatusEnum.ACCEPTED.name());
                    userApply.setChannel("DXM");
                    userApply.setCreatedAt(new DateTime(new Date()).minusDays(4).toDate());
                    userApply.setId(3L);
                    userApplyList.add(userApply);

                    UserApply userApply1 = new UserApply();
                    userApply1.setStatus(CreditStatusEnum.ACCEPTED.name());
                    userApply1.setChannel("DXM");
                    userApply1.setCreatedAt(new DateTime(new Date()).minusDays(3).toDate());
                    userApply1.setId(4L);
                    userApplyList.add(userApply1);
                    return userApplyList;
                });

        Mockito.when(userInfoWrapMapper.queryByUidAndChannel(Mockito.any(), Mockito.any()))
                        .thenAnswer(invocationOnMock -> {
                            UserInfo userInfo = new UserInfo();
                            return userInfo;
                        });

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return true;
                });
        closeAccountRabbitMqHandler.closeAccountHandle("[{\"uid\":\"173bb686-45eb-4680-a8b9-ca01d52452a5\",\"mobile\":\"18675871963\",\"closedTime\":1726818848079}]");

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return false;
                });
        closeAccountRabbitMqHandler.closeAccountHandle("[{\"uid\":\"173bb686-45eb-4680-a8b9-ca01d52452a5\",\"mobile\":\"18675871963\",\"closedTime\":1726818848079}]");
    }
}