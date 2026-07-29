package cn.caijiajia.paymentengine.service.card.unbind;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.paymentengine.common.configuration.FundConfigCenter;
import cn.caijiajia.paymentengine.domain.bo.bank.BankInfoBo;
import cn.caijiajia.paymentengine.domain.bo.card.UnSettleOrderBo;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.feign.impl.FundWallClient;
import cn.caijiajia.paymentengine.feign.impl.TradeOrderFeignClient;
import cn.caijiajia.paymentengine.service.bank.IBankService;
import cn.caijiajia.paymentengine.wrapper.card.CardInfoWrapper;
import cn.caijiajia.paymentengine.wrapper.fund.FundAssetInfoBo;
import cn.caijiajia.tradeorder.common.resp.UnSettleStageOrderResp;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

/**
 * 单测
 *
 * @author: wuqingwu
 * @create: 2024/12/24 10:38
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class UnBindCardServiceTest {

    @InjectMocks
    private UnBindCardService unBindCardService;
    @Mock
    private TradeOrderFeignClient tradeOrderFeignClient;
    @Mock
    private FundWallClient fundWallClient;
    @Mock
    private IBankService bankService;
    @Mock
    private CustomerCenterFeignClient customerCenterFeignClient;

    @Test
    public void getUnSettleOrder(){
        //待还订单为空场景
        Mockito.when(tradeOrderFeignClient.queryUnSettleOrderList(Mockito.anyString())).thenReturn(null);
        unBindCardService.getUnSettleOrder("uid", Function.BALANCE_TRANSFER);

        //待还订单不为空 ,还呗渠道
        List<UnSettleOrderBo> orderResp = Lists.newArrayList(UnSettleOrderBo.builder().channel("HB").build());
        Mockito.when(tradeOrderFeignClient.queryUnSettleOrderList(Mockito.anyString())).thenReturn(orderResp);
        unBindCardService.getUnSettleOrder("uid", Function.BALANCE_TRANSFER);

        //待还订单不为空 ,API渠道
        List<UnSettleOrderBo> orderResp1 = Lists.newArrayList(UnSettleOrderBo.builder().channel("HB").build());
        Mockito.when(tradeOrderFeignClient.queryUnSettleOrderList(Mockito.anyString())).thenReturn(orderResp1);
        unBindCardService.getUnSettleOrder("uid", Function.JDJQ);

    }


    @Test
    public void filterNeedCheckOrder(){
        //资金接口异常时，或返回空
        try {
            Mockito.when(fundWallClient.queryFundInfos(Mockito.any())).thenReturn(null);
            unBindCardService.filterNeedCheckOrder(Lists.newArrayList());
        }catch (Exception e){

        }
        FundAssetInfoBo fundAssetInfoBo = FundAssetInfoBo.builder().isOffLine(false).assetId("assetID").build();
        Mockito.when(fundWallClient.queryFundInfos(Mockito.any())).thenReturn(Lists.newArrayList(fundAssetInfoBo));
        unBindCardService.filterNeedCheckOrder(Lists.newArrayList());

        FundAssetInfoBo fundAssetInfoBo1 = FundAssetInfoBo.builder().isOffLine(true).assetId("assetID").assetAttribute("lightAsset").build();
        Mockito.when(fundWallClient.queryFundInfos(Mockito.any())).thenReturn(Lists.newArrayList(fundAssetInfoBo1));
        unBindCardService.filterNeedCheckOrder(Lists.newArrayList());

    }

    @Test
    public void checkOnlyBank(){
        Mockito.when(customerCenterFeignClient.getCardByUid(Mockito.any())).thenReturn(Lists.newArrayList());
        unBindCardService.checkOnlyBank("uid","cardId","HB");

        CardVo cardVo = new CardVo();
        cardVo.setCardId("id");
        List<CardVo> voArrayList = Lists.newArrayList(cardVo);
        Mockito.when(customerCenterFeignClient.getCardByUid(Mockito.any())).thenReturn(voArrayList);
        unBindCardService.checkOnlyBank("uid","cardId","HB");

        CardVo cardVo2 = new CardVo();
        cardVo2.setCardId("id");
        cardVo2.setCardType("DEBIT");
        cardVo2.setBankName("招商银行");
        cardVo2.setBindChannels(Lists.newArrayList("HB"));
        voArrayList.add(cardVo2);
        Mockito.when(customerCenterFeignClient.getCardByUid(Mockito.any())).thenReturn(voArrayList);

        Mockito.when(bankService.queryBankInfo(Mockito.any())).thenReturn(Lists.newArrayList(BankInfoBo.builder().bankShortName("招商银行").build()));
        unBindCardService.checkOnlyBank("uid","cardId","HB");

    }

    @Test
    public void checkDefaultCard(){

        unBindCardService.checkDefaultCard("uid","cardId",Function.BALANCE_TRANSFER,false,Lists.newArrayList(UnSettleOrderBo.builder().businessType("BT").build()));

        Mockito.when(customerCenterFeignClient.queryDefaultCard(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(Lists.newArrayList());
        unBindCardService.checkDefaultCard("uid","cardId",Function.BALANCE_TRANSFER,true,Lists.newArrayList(UnSettleOrderBo.builder().businessType("BT").build()));


        Mockito.when(customerCenterFeignClient.queryDefaultCard(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(Lists.newArrayList(CardInfoWrapper.builder().cardId("cardId").build()));
        unBindCardService.checkDefaultCard("uid","cardId",Function.BALANCE_TRANSFER,true,Lists.newArrayList(UnSettleOrderBo.builder().businessType("BT").build()));

        Mockito.when(customerCenterFeignClient.queryDefaultCard(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(Lists.newArrayList(CardInfoWrapper.builder().cardId("cardId1").build()));
        unBindCardService.checkDefaultCard("uid","cardId",Function.BALANCE_TRANSFER,true,Lists.newArrayList(UnSettleOrderBo.builder().businessType("BT").build()));

    }


}
