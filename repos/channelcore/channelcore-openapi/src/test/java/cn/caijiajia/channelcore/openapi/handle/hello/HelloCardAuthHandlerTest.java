package cn.caijiajia.channelcore.openapi.handle.hello;

import cn.caijiajia.channelcore.config.constants.BindCardScene;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.card.BindCardHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.entity.hello.HelloCardAuthRequest;
import cn.caijiajia.channelcore.openapi.entity.hello.HelloCardAuthResponse;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

/**
 * @author wuxiaoxing
 * @date 2024/9/2 10:01
 */
public class HelloCardAuthHandlerTest {

    @InjectMocks
    private HelloCardAuthHandler handler;

    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;

    @Mock
    public CardBasicServiceImpl cardBasicService;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;

    @Mock
    private BindCardHandlerService bindCardHandlerService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        when(userInfoWrapMapper.queryByCuidAndChannel(Mockito.any(), Mockito.any()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"HELLO\",\"createdAt\":1691147315000,\"cuid\":\"123456654214\",\"defaultLendCard\":\"6222023605477761762\",\"defaultRepayCard\":\"6222023605477761762\",\"id\":6174,\"md5\":\"37fee7c2aed561f22b659a82f47504a6\",\"mobile\":\"13004711513\",\"name\":\"萧翔\",\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\",\"updatedAt\":1691412260000}";
                    return JSON.parseObject(str, UserInfo.class);
                });

        when(cardBasicService.queryByCuidAndChannelAndCardNo(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(e -> {
                    BindCard bindCard = new BindCard();
                    bindCard.setSignStatus(CardSignStatusEnum.Y.name());
                    return bindCard;
                });

        when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String param = "{\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"channel\":\"YQG\",\"createdAt\":1685414635000,\"extInfo\":\"{\\\"api_appen_lend_available_limit\\\":9900000}\",\"firstOrderNo\":\"AS202305301000014\",\"id\":1840,\"innerSerial\":\"ddfcfcc2-384b-45da-9f9b-cbede86073c1\",\"message\":\"已放款\",\"orderNo\":\"AS202305301000014\",\"serial\":\"164587660038\",\"status\":\"SUCCESS\",\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685416695000}";
                    return JSON.parseObject(param, LendOrderExt.class);
                });

        when(lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    LendTrailLog lendTrailLog = new LendTrailLog();
                    lendTrailLog.setAssetId("assetId");
                    lendTrailLog.setCuid("123456654214");
                    return lendTrailLog;
                });
        when(bindCardHandlerService.handle(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    BindCardResponse bindCardResponse = new BindCardResponse();
                    bindCardResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
                    bindCardResponse.setSeqNo("123456");
                    return bindCardResponse;
                });
    }

    @Test
    public void handleLend() {
        handler.handle(HelloCardAuthRequest.builder()
                .cardNo("1111")
                .checkId("11111")
                .loanApplyId("11111")
                .sceneType(BindCardScene.LEND.name())
                .build());
    }

    @Test
    public void handleRepay() {
        handler.handle(HelloCardAuthRequest.builder()
                .cardNo("1111")
                .checkId("11111")
                .loanApplyId("11111")
                .sceneType(BindCardScene.REPAY.name())
                .build());
    }

    @Test
    public void handleNoUser() {
        when(userInfoWrapMapper.queryByCuidAndChannel(Mockito.any(), Mockito.any()))
                .thenAnswer(e -> null);
        handler.handle(HelloCardAuthRequest.builder()
                .cardNo("1111")
                .checkId("11111")
                .loanApplyId("11111")
                .sceneType(BindCardScene.LEND.name())
                .build());

    }
    @Test
    public void handleNoCard() {
        when(cardBasicService.queryByCuidAndChannelAndCardNo(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(e -> null);
        handler.handle(HelloCardAuthRequest.builder()
                .cardNo("1111")
                .checkId("11111")
                .loanApplyId("11111")
                .sceneType(BindCardScene.LEND.name())
                .build());
    }

    @Test
    public void handleNoLendTrial() {
        when(lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    return null;
                });
        handler.handle(HelloCardAuthRequest.builder()
                .cardNo("1111")
                .checkId("11111")
                .loanApplyId("11111")
                .sceneType(BindCardScene.LEND.name())
                .build());
    }

    @Test
    public void testHandle_NotFirstBindCard() throws ServiceException {
        // Arrange
        HelloCardAuthRequest request = HelloCardAuthRequest.builder().openId("openId").sceneType(BindCardScene.LEND.name()).build();

        UserInfo userInfo = new UserInfo();
        userInfo.setChannel("HELLO");
        userInfo.setCuid("cuid");

        BindCard bindCard = new BindCard();
        bindCard.setAssetBank(Constants.BIND_CARD_DEFAULT_BANK);
        bindCard.setSignStatus(CardSignStatusEnum.N.name());

        when(userInfoWrapMapper.queryByCuidAndChannel("openId", "HELLO")).thenReturn(userInfo);
        when(cardBasicService.queryByCuidAndChannelAndCardNo("openId", "HELLO", null)).thenReturn(bindCard);

        // Act
        HelloCardAuthResponse response = handler.handle(request);

        // Assert
        assertNotNull(response);
        assertTrue(1 == response.getResultCode());
        assertEquals("未绑定银行卡", response.getCheckMsg());
    }


}