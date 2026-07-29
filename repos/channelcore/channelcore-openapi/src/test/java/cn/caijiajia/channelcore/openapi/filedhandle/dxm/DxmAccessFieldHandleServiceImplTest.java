package cn.caijiajia.channelcore.openapi.filedhandle.dxm;

import cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/8/1 19:13
 */
public class DxmAccessFieldHandleServiceImplTest {

    @InjectMocks
    private DxmAccessFieldHandleServiceImpl dxmAccessFieldHandleService;

    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void accessExpireTime() {

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ChannelConfig channelConfig = new ChannelConfig();
                    AccessConfig accessConfig = new AccessConfig();
                    accessConfig.setCheckAccessRejectDays(30);
                    accessConfig.setCheckAccessSuccessHours(12);
                    channelConfig.setAccessConfig(accessConfig);
                    return channelConfig;
                });

        AccessFieldHandleVo accessFieldHandleVo = new AccessFieldHandleVo();
        accessFieldHandleVo.setResult(RespChannelCoreCode.STATUS_S.getCode());

        String accessExpireTime = dxmAccessFieldHandleService.accessExpireTime(accessFieldHandleVo);
        Assert.assertEquals(StringUtils.substring(accessExpireTime,0,13), StringUtils.substring(DateUtil.convert2Str(new DateTime(new DateTime()).plusHours(12).toDate(),DateUtil.STANDARD_DATE_TIME_FORMAT),0,13));

        accessFieldHandleVo.setResult(RespChannelCoreCode.STATUS_F.getCode());
        accessExpireTime = dxmAccessFieldHandleService.accessExpireTime(accessFieldHandleVo);
        Assert.assertEquals(StringUtils.substring(accessExpireTime,0,13), StringUtils.substring(DateUtil.convert2Str(new DateTime(new DateTime()).plusDays(30).toDate(),DateUtil.STANDARD_DATE_TIME_FORMAT),0,13));

    }
}