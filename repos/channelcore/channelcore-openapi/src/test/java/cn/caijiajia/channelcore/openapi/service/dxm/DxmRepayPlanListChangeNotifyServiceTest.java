package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmChangeType;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.repayengine.common.resp.QueryRepayApplyResp;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import org.apache.commons.compress.utils.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2024/12/10 16:01
 */
public class DxmRepayPlanListChangeNotifyServiceTest {

    @InjectMocks
    private DxmRepayPlanListChangeNotifyService repayPlanListChangeNotifyService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private RepayFeignClient repayFeignClient;

    @Mock
    private DxmCallBackService dxmCallBackService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString()))
                .thenAnswer(e -> {
                    ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
                    channelBaseConfig.setAppId("1202");
                    channelBaseConfig.setEgressAlias("egress_api_dxm");
                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setChannelBaseConfig(channelBaseConfig);

                    CreditConfig creditConfig = new CreditConfig();
                    creditConfig.setFileDownloadNotify("/extrisk/distr/t/instCommonCallback");
                    channelConfig.setCreditConfig(creditConfig);

                    RepayConfig repayConfig = new RepayConfig();
                    channelConfig.setRepayConfig(repayConfig);

                    return channelConfig;
                });
    }

    @Test
    public void repayPlanListChangeNotify() {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setCuid("123456789");
        lendOrder.setUid("04c102ee-a6db-4c10-8cfd-4d204b978049");
        repayPlanListChangeNotifyService.repayPlanListChangeNotify(lendOrder, DxmChangeType.OVERDUE);

        Mockito.when(repayFeignClient.queryRepayApplyForDataManage(Mockito.any()))
                        .thenAnswer(invocationOnMock -> {
                            QueryRepayApplyResp queryRepayApplyResp = new QueryRepayApplyResp();
                            List<RepayApplyVo> repayApplyVoList = Lists.newArrayList();
                            repayApplyVoList.add(new RepayApplyVo());
                            queryRepayApplyResp.setRepayApplyVoList(repayApplyVoList);
                            return queryRepayApplyResp;
                        });
        repayPlanListChangeNotifyService.repayPlanListChangeNotify(lendOrder, DxmChangeType.OVERDUE);
    }
}