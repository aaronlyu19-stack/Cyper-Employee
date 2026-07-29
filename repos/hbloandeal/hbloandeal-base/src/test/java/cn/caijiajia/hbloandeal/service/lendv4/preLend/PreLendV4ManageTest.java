package cn.caijiajia.hbloandeal.service.lendv4.preLend;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.ExecutionItemInfo;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.prelend.AgreePbcAgreementResolver;
import cn.caijiajia.hbloandeal.service.lendv3.prelend.PreLendV3Service;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

public class PreLendV4ManageTest extends BaseMockTest {

    @InjectMocks
    private PreLendV4Manage preLendV4Manage;

    @Mock
    private Configs configs;

    @Mock
    private LendV2CacheService cacheService;

    @Mock
    private PreLendV3Service preLendV3Service;

    @Mock
    private TryLendV4Manage tryLendV4Manage;

    @Mock
    private AgreePbcAgreementResolver agreePbcAgreementResolver;

    private PreLendV2Req buildMockRequest() {
        return toObject("mockData/PreLendReq.json", PreLendV2Req.class);
    }

    private LendMatchV2Resp buildMockLendMatchV2Resp() {
        return toObject("mockData/LendMatchV2Resp.json", LendMatchV2Resp.class);
    }
    private LendMatchResponse buildMockLendMatchResp() {
        return toObject("mockData/LendMatchResp.json", LendMatchResponse.class);
    }


    @Test
    public void preLendProcessManage() {
        PreLendV2Req req = buildMockRequest();
        List<LendResolver<PreLendV2Req,PreLendV2Resp>> result = Lists.newArrayList();
        when(tryLendV4Manage.hitLendV4Gray(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        when(cacheService.queryLendMatchV2(req.getLoanLifeToken())).thenReturn(buildMockLendMatchV2Resp());
        Map<String, ExecutionItemInfo.ItemInfo> lendV4ExecutionItem = Maps.newHashMap();
        lendV4ExecutionItem.put("PEOPLE_CREDIT",ExecutionItemInfo.ItemInfo.builder().order(1).name("agreePbcAgreementResolver").build());
        when(configs.getLendV4ExecutionItem()).thenReturn(lendV4ExecutionItem);
        when(preLendV3Service.get(Mockito.any())).thenReturn(agreePbcAgreementResolver);
        preLendV4Manage.preLendProcessManage(result,req);
    }

    @Test
    public void preLendProcessManage_2() {
        PreLendV2Req req = buildMockRequest();
        List<LendResolver<PreLendV2Req,PreLendV2Resp>> result = Lists.newArrayList();
        when(tryLendV4Manage.hitLendV4Gray(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(false);
        when(cacheService.queryLendMatch(req.getLoanLifeToken())).thenReturn(buildMockLendMatchResp());
        when(preLendV3Service.get(Mockito.any())).thenReturn(agreePbcAgreementResolver);
        preLendV4Manage.preLendProcessManage(result,req);
    }


}