package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.AccessLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.AccessStatusEnum;
import com.google.common.collect.Lists;
import org.junit.Assert;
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
 * @date 2024/9/11 14:17
 */
public class AccessLogServiceImplTest {

    @InjectMocks
    private AccessLogServiceImpl accessLogService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private AccessLogWrapMapper accessLogWrapMapper;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ChannelConfig channelConfig = new ChannelConfig();
                    AccessConfig accessConfig = new AccessConfig();
                    accessConfig.setCheckAccessReject(true);
                    accessConfig.setCheckAccessRejectDays(30);
                    channelConfig.setAccessConfig(accessConfig);
                    return channelConfig;
                });
    }

    @Test
    public void judgeRejectAccessRepeat() {
        Boolean judgeRejectAccessRepeat = accessLogService.judgeRejectAccessRepeat("1111", "111");
        Assert.assertFalse(judgeRejectAccessRepeat);

        Mockito.when(accessLogWrapMapper.getAccessLogByMd5(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<AccessLog> list = Lists.newArrayList();
                    AccessLog accessLog = new AccessLog();
                    accessLog.setStatus(AccessStatusEnum.REJECT.name());
                    accessLog.setCreatedAt(new Date());
                    list.add(accessLog);

                    return list;
                });
        judgeRejectAccessRepeat = accessLogService.judgeRejectAccessRepeat("1111", "111");
        Assert.assertTrue(judgeRejectAccessRepeat);
    }
}