package cn.caijiajia.lendengine.service.lightasset;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.req.LightAssetOrderReq;
import cn.caijiajia.lendengine.common.resp.LightAssetOrderResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.service.impl.lightasset.LightAssetServiceImpl;
import cn.caijiajia.lendengine.service.impl.lightasset.utils.LightAssetProxyService;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendview.ILendViewServiceMockTest;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author handian
 * @Date 2022/5/30 11:14
 * @Description:
 */

public class LightAssetServiceImplMockTest extends BaseMockTest {

    @InjectMocks
    private LightAssetServiceImpl lightAssetService;

    @Mock
    private TLendApplyMapper lendApplyMapper;

    @Mock
    private Configs configs;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private LightAssetProxyService lightAssetProxyService;

    @Test
    public void test() {
        LightAssetOrderReq req = LightAssetOrderReq.builder().uid("uid")
                .orderNos(Lists.newArrayList("orderno"))
                .accountTypes(Lists.newArrayList(BusinessTypeEnum.BALANCE_TRANSFER.name()))
                .build();
        List<TLendApply> tlendApplys = ILendViewServiceMockTest.getTlendApply();
        Mockito.when(lendApplyMapper.selectByExample(Mockito.any())).thenReturn(tlendApplys);
        Mockito.when(configs.getFunGraySwitchNew()).thenReturn(new FunSwitchSmartGrayConfig());
        Mockito.doNothing().when(lightAssetProxyService).handleForSingleLentStatus(Mockito.any());

        List<LightAssetOrderResp> lightAssetOrderResps = lightAssetService.queryLightAssetOrderInfo(req);
        Assert.assertFalse(CollectionUtils.isEmpty(lightAssetOrderResps));


        LightAssetOrderCountInput input = new LightAssetOrderCountInput();
        input.setUid("abc");
        input.setApplyStatus(Lists.newArrayList(LendApplyStatus.lent.name()));
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class))).thenReturn(100L);
        long l = lightAssetService.queryLightAssetOrderCountV2(input);
        Assert.assertNotEquals(0, l);

        lightAssetService.queryLightAssetOrderCount("abc");

    }


}
