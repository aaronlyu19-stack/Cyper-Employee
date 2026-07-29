package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.hbloandeal.bo.CreditLimitExchangeMessage;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.cms.CMSLightLendService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendfacade.common.bo.LendBlockInfo;
import cn.caijiajia.lendfacade.common.req.LendMatchRequest;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.UUID;


/**
 * 更新轻资产资方卡片列表缓存-测试
 *
 * @author 郭永康
 * @date 2021/12/30 6:22 下午
 */
public class DealUpdateLightBankCacheConsumerTest extends BaseMockTest {
    @InjectMocks
    private DealUpdateLightBankCacheConsumer dealUpdateLightBankCacheConsumer;

    @Mock
    private LendMatchManage lendMatchManage;

    @Mock
    private CMSLightLendService cmsLightLendService;

    @Mock
    private LendV2CacheService cacheService;

    @Mock
    private TryLendV4Manage tryLendV4Manage;



    private CreditLimitExchangeMessage buildMockRequest() {
        return toObject("mockData/Creditlimitchanges.json", CreditLimitExchangeMessage.class);
    }


    @Test
    public void test() {
        LendMatchRequest match = new LendMatchRequest();
        match.setUid("uid");
        match.setBizType("CASH");
        match.setLendSource(HbloandealCommonConstant.CHANNEL_NAME_APP);
        match.setBizSerial(UUID.randomUUID().toString());
        match.setServiceVersion("v3");
        match.setAssetType(AssetTypeEnum.LIGHT.name());

        String mockRiskRespCode = "00000";
        LendBlockInfo lendBlockInfo = new LendBlockInfo();
        lendBlockInfo.setRiskRespCode(mockRiskRespCode);

        LendMatchResponse resp = LendMatchResponse.builder().lendBlockInfo(lendBlockInfo).build();

         dealUpdateLightBankCacheConsumer.dealUpdateLightBankCache(buildMockRequest());
        Assert.assertEquals(mockRiskRespCode, resp.getLendBlockInfo().getRiskRespCode());

    }

}