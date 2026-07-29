package cn.caijiajia.channelcore.service.common.credit.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.service.bo.account.FeeRateOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import com.google.common.collect.Lists;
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
 * @date 2024/11/19 18:38
 */
public class CreditQueryServiceImplTest {

    @InjectMocks
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private AccountServiceImpl accountService;

    @Mock
    private PersonasFeignClient personasFeignClient;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        UserApply userApply = new UserApply();
        userApply.setCreatedAt(new Date());
        userApply.setStatus(CreditStatusEnum.ACCEPTED.name());
        userApply.setUpdatedAt(new Date());

        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.any(),Mockito.any()))
                .thenReturn(userApply);

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.any(),Mockito.any()))
                .thenReturn(userApply);

        ChannelConfig channelConfig = new ChannelConfig();
        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessStrategy(true);
        channelConfig.setAccessConfig(accessConfig);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(9,12));
        channelConfig.setLendConfig(lendConfig);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString())).thenReturn(channelConfig);

        Mockito.when(accountService.routeTradBusType(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserTradBusineTypeOutBo userTradBusineTypeOutBo = new UserTradBusineTypeOutBo();
                    return userTradBusineTypeOutBo;
                });

        Mockito.when(accountService.getAccount(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApiAccountOutBo userApiAccountOutBo = new UserApiAccountOutBo();
                    List<FeeRateOutBo> feeRateInfoList = Lists.newArrayList();
                    FeeRateOutBo feeRateOutBo = new FeeRateOutBo();
                    feeRateOutBo.setAnnualFeeRate(0.2399F);
                    feeRateOutBo.setStage(9);
                    feeRateInfoList.add(feeRateOutBo);
                    FeeRateOutBo feeRateOutBo1 = new FeeRateOutBo();
                    feeRateOutBo1.setAnnualFeeRate(0.3599F);
                    feeRateOutBo1.setStage(12);
                    feeRateInfoList.add(feeRateOutBo1);
                    userApiAccountOutBo.setAclFeeRates(feeRateInfoList);
                    return userApiAccountOutBo;
                });

        Mockito.when(personasFeignClient.getUserApplyInfo(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApplyInfoResp> userApplyInfoRespList = Lists.newArrayList();
                    userApplyInfoRespList.add(new UserApplyInfoResp());
                    return userApplyInfoRespList;
                });
    }

    @Test
    public void creditQuery() {
        creditQueryService.creditQuery("","","");
    }
}