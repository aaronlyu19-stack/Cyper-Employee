package card;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.vo.CardBinVo;
import cn.caijiajia.customercenter.card.configuration.CardConfigs;
import cn.caijiajia.customercenter.card.po.CardBin;
import cn.caijiajia.customercenter.card.repository.CardBinRepo;
import cn.caijiajia.customercenter.card.service.CardBinService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.List;

import static org.mockito.Mockito.when;

/**
 * cardBinService测试类
 *
 * @author 黄昊
 * @date 2024/5/13 5:43 PM
 */
public class CardBinServiceTest extends BaseMockTest {

    @Mock
    private CardConfigs cardConfigs;

    @Mock
    private CardBinRepo cardBinRepo;

    @InjectMocks
    private CardBinService cardBinService;


    /**
     * 不支持此银行卡
     */
    @Test
    public void testGetCardBinByCardNoNotSupportCardNo() {
        String cardNo = "12345678";
        String cardType = "DEBIT";
        when(cardConfigs.getCardBinLengthLimit()).thenReturn(10);
        ResponseData<CardBinVo> respResponseData = cardBinService.getCardBinByCardNo(cardNo, cardType, true);
        Assert.assertEquals(CodeEnum.ERR_CARD_NO_INVALID.getCode(), respResponseData.getCode());
    }

    @Test
    public void testGetCardBinByCardNoSupportCardNo() {
        String cardNo = "6222023605477761778";
        String cardType = "DEBIT";
        List<CardBin> cardBinList = toList("mockData/card/CardBinList.json", CardBin.class);
        when(cardConfigs.getCardBinLengthLimit()).thenReturn(10);
        when(cardBinRepo.getCardBin(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(cardBinList);
        ResponseData<CardBinVo> respResponseData = cardBinService.getCardBinByCardNo(cardNo, cardType, true);
        Assert.assertEquals("622202", respResponseData.getData().getCardBin());
    }
}
