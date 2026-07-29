package cn.caijiajia.channelcore.test.service.card;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.cardengine.common.resp.ResumeBindDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentFeignClient;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.common.card.impl.BindCardServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:28
*/
@Ignore
public class BindCardServiceTest extends PowerMockBaseTest {
@InjectMocks
private BindCardServiceImpl bindCardServiceImpl;

    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;
    @Mock
    private UserInfoLocalService userInfoLocalService;
    @Mock
    private CardFeignClient cardFeignClient;
    @Mock
    private PaymentFeignClient paymentFeignClient;
    @Mock
    private BindCardLocalService bindCardLocalService;
    @Mock
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Mock
    private Configs configs;
    @Test
    public void bindCard() throws Exception {
        BindCardInBo cardInBo=new BindCardInBo();
        cardInBo.setCardType("DEBIT");
        bindCardServiceImpl.bindCard(cardInBo);
    }
    @Test
    public void startBindCardBizFlow() throws Exception {
        JSONObject channelParam=new JSONObject();
        channelParam.put("accessTypeList", Lists.newArrayList());
        channelParam.put("bindCardBizFlowNo","1111");
        channelParam.put("test",channelParam);

        when(configs,"getChannelParams").thenReturn(channelParam);
        bindCardServiceImpl.startBindCardBizFlow("test",Maps.newHashMap(),new BizContext());
    }
    @Test
    public void setDefaultCard() throws Exception {
        when(userInfoWrapMapper,"queryByCuidAndChannel",any(),any()).thenReturn(new UserInfo());
        when(userInfoLocalService,"updateByPrimaryKeySelective",any()).thenReturn(1);

        bindCardServiceImpl.setDefaultCard("","","");
    }
    @Test
    public void verifyCard() throws Exception {
    bindCardServiceImpl.verifyCard(new BindCardInBo());
    }
    @Test
    public void verifyCreditCard() throws Exception {

        when(paymentFeignClient,"bankName",any(),any()).thenReturn(ImmutableMap.of("bankName","111"));

        bindCardServiceImpl.verifyCreditCard("");
    }
    @Test
    public void sendCardSigningCode() throws Exception {
        when(iLendBasicService,"getUserLendData",any(),any()).thenReturn(new LendGetUserLendDataResp());
        PreBindDebitCardResp preBindDebitCardResp=new PreBindDebitCardResp();
        preBindDebitCardResp.setStatus(SignCardResultCode.SUCCESS);
        when(signDebitCardFeignClient,"preBindDebitCard",any()).thenReturn(preBindDebitCardResp);

        bindCardServiceImpl.sendCardSigningCode(new BindCardInBo());
    }
    @Test
    public void cardSigning() throws Exception {
        when(bindCardWrapMapper,"queryByCuidAndChannelAndCardNo",any(),any(),any()).thenReturn(new BindCard());

        ResumeBindDebitCardResp resumeBindDebitCardResp=new ResumeBindDebitCardResp();
        resumeBindDebitCardResp.setStatus(SignCardResultCode.SUCCESS);
        when(signDebitCardFeignClient,"resumeBindDebitCard",any()).thenReturn(resumeBindDebitCardResp);
        when(userInfoWrapMapper,"queryByCuidAndChannel",any(),any()).thenReturn(new UserInfo());
        when(userInfoLocalService,"updateByPrimaryKeySelective",any()).thenReturn(1);

        bindCardServiceImpl.cardSigning(new CardSigningInBo());
    }
}

