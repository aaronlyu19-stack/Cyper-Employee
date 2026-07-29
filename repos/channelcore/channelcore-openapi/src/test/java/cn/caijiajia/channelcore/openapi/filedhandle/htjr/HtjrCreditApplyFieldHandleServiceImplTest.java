package cn.caijiajia.channelcore.openapi.filedhandle.htjr;

import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import com.google.common.collect.Lists;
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
 * @date 2024/8/12 18:12
 */
public class HtjrCreditApplyFieldHandleServiceImplTest {

    @InjectMocks
    private HtjrCreditApplyFieldHandleServiceImpl htjrCreditApplyFieldHandleService;

    @Mock
    private BlockCodeFeignClient blockCodeFeignClient;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(blockCodeFeignClient.listBlockCodes(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<BlockCodeQueryResp> blockCodeQueryResps = Lists.newArrayList();
                    blockCodeQueryResps.add(new BlockCodeQueryResp());
                    return blockCodeQueryResps;
                })
                .thenAnswer(invocationOnMock -> Lists.newArrayList());
    }

    @Test
    public void creditStatus() {
        CreditApplyFieldHandleVo handleVo = new CreditApplyFieldHandleVo();
        handleVo.setAccountStatus("ACTIVE");
        String creditStatus = htjrCreditApplyFieldHandleService.creditStatus(handleVo);
        Assert.assertEquals("FREEZE", creditStatus);

        creditStatus = htjrCreditApplyFieldHandleService.creditStatus(handleVo);
        Assert.assertEquals("ACTIVE", creditStatus);


        handleVo.setAccountStatus("INACTIVE");
        creditStatus = htjrCreditApplyFieldHandleService.creditStatus(handleVo);
        Assert.assertEquals("EXPIRED", creditStatus);

        handleVo.setAccountStatus("FROZEN");
        creditStatus = htjrCreditApplyFieldHandleService.creditStatus(handleVo);
        Assert.assertEquals("FREEZE", creditStatus);

    }
}