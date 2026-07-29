package cn.caijiajia.channelcore.openapi.filedhandle.ksqb;

import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import com.google.common.collect.Lists;
import org.joda.time.DateTime;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2024/8/2 10:03
 */
public class KsqbCreditApplyFieldHandleServiceImplTest {

    @InjectMocks
    private KsqbCreditApplyFieldHandleServiceImpl ksqbCreditApplyFieldHandleService;

    @Mock
    private BlockCodeFeignClient blockCodeFeignClient;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void unfrozenTime() {
        Mockito.when(blockCodeFeignClient.listBlockCodes(Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {return Lists.newArrayList();})
                .thenAnswer(invocationOnMock -> {
                    List<BlockCodeQueryResp> listBlockCodes = Lists.newArrayList();
                    BlockCodeQueryResp blockCodeQueryResp = new BlockCodeQueryResp();
                    blockCodeQueryResp.setExpireDate(new DateTime(DateUtil.convert2Date("2024-07-01",DateUtil.STANDARD_DATE_FORMAT)).plusDays(20).toDate());
                    listBlockCodes.add(blockCodeQueryResp);

                    BlockCodeQueryResp blockCodeQueryResp1 = new BlockCodeQueryResp();
                    listBlockCodes.add(blockCodeQueryResp1);
                    return listBlockCodes;
                }).thenAnswer(invocationOnMock -> {
                    List<BlockCodeQueryResp> listBlockCodes = Lists.newArrayList();
                    BlockCodeQueryResp blockCodeQueryResp = new BlockCodeQueryResp();
                    listBlockCodes.add(blockCodeQueryResp);

                    BlockCodeQueryResp blockCodeQueryResp1 = new BlockCodeQueryResp();
                    listBlockCodes.add(blockCodeQueryResp1);
                    return listBlockCodes;
                }).thenAnswer(invocationOnMock -> {
                    List<BlockCodeQueryResp> listBlockCodes = Lists.newArrayList();
                    BlockCodeQueryResp blockCodeQueryResp = new BlockCodeQueryResp();
                    blockCodeQueryResp.setExpireDate(new DateTime(DateUtil.convert2Date("2024-07-01",DateUtil.STANDARD_DATE_FORMAT)).plusDays(20).toDate());
                    listBlockCodes.add(blockCodeQueryResp);

                    BlockCodeQueryResp blockCodeQueryResp1 = new BlockCodeQueryResp();
                    blockCodeQueryResp1.setExpireDate(new DateTime(DateUtil.convert2Date("2024-07-01",DateUtil.STANDARD_DATE_FORMAT)).plusDays(10).toDate());
                    listBlockCodes.add(blockCodeQueryResp1);
                    return listBlockCodes;
                });

        CreditApplyFieldHandleVo handleVo = new CreditApplyFieldHandleVo();
        handleVo.setUid("1111");
        handleVo.setBusinessType(BusinessTypeEnum.API_ASSET_KSQB.name());
        Long unfrozenTime = ksqbCreditApplyFieldHandleService.unfrozenTime(handleVo);
        Assert.assertTrue(null == unfrozenTime);

        unfrozenTime = ksqbCreditApplyFieldHandleService.unfrozenTime(handleVo);
        Assert.assertTrue(4102329600000L == unfrozenTime);

        unfrozenTime = ksqbCreditApplyFieldHandleService.unfrozenTime(handleVo);
        Assert.assertTrue(4102329600000L == unfrozenTime);

        unfrozenTime = ksqbCreditApplyFieldHandleService.unfrozenTime(handleVo);
        Assert.assertTrue(1721491200000L == unfrozenTime);

    }

    @Test
    public void creditStatus(){

        Mockito.when(blockCodeFeignClient.listBlockCodes(Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {return Lists.newArrayList();})
                .thenAnswer(invocationOnMock -> {
                    List<BlockCodeQueryResp> listBlockCodes = Lists.newArrayList();
                    BlockCodeQueryResp blockCodeQueryResp = new BlockCodeQueryResp();
                    blockCodeQueryResp.setExpireDate(new DateTime(DateUtil.convert2Date("2024-07-01",DateUtil.STANDARD_DATE_FORMAT)).plusDays(20).toDate());
                    listBlockCodes.add(blockCodeQueryResp);

                    BlockCodeQueryResp blockCodeQueryResp1 = new BlockCodeQueryResp();
                    listBlockCodes.add(blockCodeQueryResp1);
                    return listBlockCodes;
                });

        CreditApplyFieldHandleVo handleVo = new CreditApplyFieldHandleVo();
        handleVo.setAccountStatus("ACTIVE");
        String creditStatus = ksqbCreditApplyFieldHandleService.creditStatus(handleVo);
        Assert.assertEquals("ACTIVE", creditStatus);

        creditStatus = ksqbCreditApplyFieldHandleService.creditStatus(handleVo);
        Assert.assertEquals("FROZEN", creditStatus);

        handleVo.setAccountStatus("INACTIVE");
        creditStatus = ksqbCreditApplyFieldHandleService.creditStatus(handleVo);
        Assert.assertEquals("EXPIRED", creditStatus);

        handleVo.setAccountStatus("FROZEN");
        creditStatus = ksqbCreditApplyFieldHandleService.creditStatus(handleVo);
        Assert.assertEquals("FROZEN", creditStatus);

    }
}