package cn.caijiajia.fundcore.feign.customercenter;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

public class FundCoreCustomerCardServiceTest extends BaseMockTest {

    @InjectMocks
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    @Mock
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Test
    public void testGetCardByCardNo_whenCardNoBlank() {
        CustomerCardInfoBo result = fundCoreCustomerCardService.getCardByCardNo("uid123", "");
        Assert.assertNull(result);

        result = fundCoreCustomerCardService.getCardByCardNo("uid123", null);
        Assert.assertNull(result);
    }

    @Test
    public void testGetCardByCardNo_success() {
        CardVo cardVo = new CardVo();
        cardVo.setCardId("cardId001");
        cardVo.setCardNo("6222021234567890");
        cardVo.setMobile("13800138000");
        cardVo.setUid("uid123");
        CardWrapper cardWrapper = new CardWrapper(cardVo);

        when(customerCardFeignClientProxy.getCardByCardNo(eq("6222021234567890"), eq("uid123"), eq(null), eq(true)))
                .thenReturn(cardWrapper);

        CustomerCardInfoBo result = fundCoreCustomerCardService.getCardByCardNo("uid123", "6222021234567890");

        Assert.assertNotNull(result);
        Assert.assertEquals("cardId001", result.getCardId());
        Assert.assertEquals("6222021234567890", result.getCardNo());
        Assert.assertEquals("13800138000", result.getMobile());
        Assert.assertEquals("uid123", result.getUid());
    }

    @Test
    public void testGetCardByCardNo_whenRemoteReturnNull() {
        when(customerCardFeignClientProxy.getCardByCardNo(any(), any(), any(), anyBoolean()))
                .thenReturn(null);

        CustomerCardInfoBo result = fundCoreCustomerCardService.getCardByCardNo("uid123", "6222021234567890");

        Assert.assertNull(result);
    }

    @Test
    public void testGetCardByCardNo_whenRemoteThrowsException() {
        when(customerCardFeignClientProxy.getCardByCardNo(any(), any(), any(), anyBoolean()))
                .thenThrow(new RuntimeException("remote call failed"));

        CustomerCardInfoBo result = fundCoreCustomerCardService.getCardByCardNo("uid123", "6222021234567890");

        Assert.assertNull(result);
    }
}
