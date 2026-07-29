package cn.caijiajia.hbloandeal.service.card.impl;

import cn.caijiajia.hbapplycollector.common.enums.AuditStatus;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.hbloandeal.bo.card.CardQueryBo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryResultBo;
import cn.caijiajia.hbloandeal.bo.configs.UserCardListConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.card.query.CardV2QueryUserCheckNode;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.when;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.service.card.impl
 * @BelongsProject: hbloandeal-parent
 * @date 2023-12-04 18:32
 * @Version 1.0
 */
public class CardV2QueryUserCheckNodeTest extends BaseMockTest {

    @InjectMocks
    private CardV2QueryUserCheckNode cardV2QueryUserCheckNode;

    @Mock
    private SwitchConfigService switchConfigService;

    @Mock
    private CustomerSdkSupportService customerSdkSupportService;

    @Mock
    private ApplyCollectorFeignClient applyCollectorFeignClient;

    @Mock
    private Configs configs;

    @Test
    public void queryCardListTest() throws Exception {
        CardQueryBo cardQueryBo = new CardQueryBo();
        cardQueryBo.setUid("11111");
        UserCardListConfig userCardListConfig = new UserCardListConfig();
        userCardListConfig.setNotRealUserNotApplyUrl("未实名未申请用户卡列表引导链接");
        userCardListConfig.setNotRealDefaultTips("未实名用户卡列表兜底话术");
        userCardListConfig.setNotRealUserAuditingTips("未实名审核中用户卡列表提示");
        userCardListConfig.setNotRealUserDefaultUrl("未实名兜底卡列表引导链接");
        userCardListConfig.setNotRealUserNotApplyTips("未实名未申请用户卡列表提示");
        when(switchConfigService.notRealUserCardBetterFixSwitch()).thenReturn(true);
        when(customerSdkSupportService.getUserRealInfo(cardQueryBo.getUid())).thenReturn(null);
        when(applyCollectorFeignClient.dispatchGetAuditStatus(cardQueryBo.getUid())).thenReturn(AuditStatus.CREATED.name());
        when(configs.getUserCardListConfig()).thenReturn(userCardListConfig);
        CardQueryResultBo cardQueryResultBo = cardV2QueryUserCheckNode.queryCardList(cardQueryBo);

    }

}
