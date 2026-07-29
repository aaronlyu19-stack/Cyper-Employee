package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.req.CardForm;
import cn.caijiajia.card.common.resp.PutCardResp;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.impl.BindCardServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.req.ShareSignContractReq;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/12 19:08
 */
public class JingdongBindCardServiceTest {

    @Mock
    private BindCardLocalService bindCardLocalService;

    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;

    @Mock
    private CardFeignClient cardFeignClient;

    @Mock
    private ValidationFeignClient validationFeignClient;

    @InjectMocks
    private JingdongBindCardService jingdongBindCardService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private BindCardServiceImpl bindCardServiceImpl;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void idempCompelBindCard() {
        // Mock input data
        BindCardInBo cardInBo = new BindCardInBo();
        cardInBo.setCuid("testCuid");
        cardInBo.setChannel("testChannel");
        cardInBo.setCardNo("testCardNo");
        cardInBo.setCardType(CardTypeEnum.DEBIT.name());
        cardInBo.setAgreementNo("1111");
        // Mock existing bindCard
        BindCard bindCard = new BindCard();
        bindCard.setCuid(cardInBo.getCuid());
        bindCard.setChannel(cardInBo.getChannel());
        bindCard.setBankCardNo(cardInBo.getCardNo());
        Mockito.when(bindCardWrapMapper.queryByCuidAndChannelAndCardNo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(bindCard);

        // Mock cardForm
        CardForm cardForm = new CardForm();
        cardForm.setUid(String.valueOf(1L));
        cardForm.setCardNo(cardInBo.getCardNo());
        cardForm.setCardType(CardType.CREDIT);
        // Mock cardResp
        PutCardResp cardResp = new PutCardResp();
        cardResp.setCardId("testCardId");
        Mockito.when(cardFeignClient.putCard(Mockito.any())).thenReturn(cardResp);

        // Mock shareSignContractReq
        ShareSignContractReq shareSignContractReq = new ShareSignContractReq();
        Mockito.when(validationFeignClient.batchSaveShareSignContract(Mockito.any())).thenReturn(null);

        // Mock bindCard
        BindCard card = new BindCard();
        card.setCuid(cardInBo.getCuid());
        card.setChannel(cardInBo.getChannel());
        card.setBankCardNo(cardInBo.getCardNo());
        card.setCardId(cardResp.getCardId());
        Mockito.when(bindCardWrapMapper.queryByCuidAndChannelAndCardNo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(card);

        // Mock userInfo
        UserInfo userInfo = new UserInfo();
        Mockito.when(userInfoWrapMapper.queryByUidAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(userInfo);

        JSONObject json = new JSONObject();
        json.put("cardFunction","JDJQ");
        Mockito.when(configsUtil.getChannelParam(Mockito.anyString())).thenReturn(json);

        Mockito.when(configsUtil.commonInGray(CommonGraySwitch.IDEMP_COMPEL_BIND_CARD_V2, cardInBo.getChannel(), cardInBo.getUid()))
                .thenReturn(true)
                .thenReturn(false);

        // Execute the method to be tested
        String result = jingdongBindCardService.idempCompelBindCard(cardInBo);

        result = jingdongBindCardService.idempCompelBindCard(cardInBo);


    }
}