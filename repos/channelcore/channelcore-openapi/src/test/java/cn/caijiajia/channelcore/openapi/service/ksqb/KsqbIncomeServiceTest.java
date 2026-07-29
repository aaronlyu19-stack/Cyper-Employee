package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import cn.caijiajia.channelcore.config.service.file.vo.LendInfo;
import cn.caijiajia.channelcore.config.service.file.vo.UserInfo;
import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2024/5/16 17:40
 */
public class KsqbIncomeServiceTest {

    @InjectMocks
    private KsqbIncomeService ksqbIncomeService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ConfigNotifyService configNotifyService;
    @Mock
    private ConfigsUtil configsUtil;
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.any(),Mockito.any()))
                .thenAnswer(e->{
                    return  new UserApply();
                });

        ChannelConfig channelConfig = new ChannelConfig();
        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessStrategy(true);
        channelConfig.setAccessConfig(accessConfig);
        CreditConfig creditConfig = new CreditConfig();
        channelConfig.setCreditConfig(creditConfig);
        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString())).thenReturn(channelConfig);

    }

    @Test
    public void incomeNotify() {
        UserInfo userInfo = new UserInfo();
        List<FileInfo> lendInfos = Lists.newArrayList();

        LendInfo lendInfo1 = new LendInfo();
        lendInfo1.setAmount(0);
        lendInfo1.setUserInfo(userInfo);
        lendInfo1.setFirstLend(1);
        lendInfo1.setLentTime("20240516000000");
        lendInfos.add(lendInfo1);

        LendInfo lendInfo2 = new LendInfo();
        lendInfo2.setAmount(10000);
        lendInfo2.setUserInfo(userInfo);
        lendInfo2.setFirstLend(1);
        lendInfo2.setLentTime("20240516000000");
        lendInfos.add(lendInfo2);

        LendInfo lendInfo3 = new LendInfo();
        lendInfo3.setAmount(10000);
        lendInfo3.setUserInfo(userInfo);
        lendInfo3.setFirstLend(2);
        lendInfo3.setLentTime("20240516000000");
        lendInfos.add(lendInfo3);

        ksqbIncomeService.incomeNotify(lendInfos,"20240516","KSQB");
    }
}