package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/10/16 19:48
 */
public class QueryCardSignHandlerServiceTest {

    @InjectMocks
    private QueryCardSignHandlerService queryCardSignHandlerService;
    @Mock
    private UserInfoLocalService userInfoLocalService;
    @Mock
    private CardBasicServiceImpl cardBasicService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(userInfoLocalService.getUserByCuidAndChannel(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"channel\":\"DXM\",\"createdAt\":1729069060000,\"cuid\":\"2575716552648153764\",\"defaultLendCard\":\"6226090994998980\",\"defaultRepayCard\":\"6226090994998980\",\"id\":8106,\"md5\":\"f00b9fc7c265ddbc14a215420fdaff3d\",\"mobile\":\"15869038862\",\"name\":\"还呗二\",\"uid\":\"cb101a89-87df-4a2a-8354-dc5462289687\",\"updatedAt\":1729069230000}";
                    return JSON.parseObject(result, UserInfo.class);
                });

        Mockito.when(cardBasicService.getUserCardsByUid(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "[{\"assetBank\":\"DYBANK\",\"bankCardNo\":\"6222023605477761765\",\"bankCode\":\"ICBC\",\"bankName\":\"工商银行\",\"busType\":\"API_ASSET\",\"cardId\":\"21207ed7-2d3e-45b7-a798-c0451728eabc\",\"cardType\":\"DEBIT\",\"channel\":\"DXM\",\"createdAt\":1721040788000,\"cuid\":\"202308311050001\",\"id\":3497,\"idNo\":\"420101199506176750\",\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"serial\":\"330c08bec9e744de835fb7c50a8dc4e8\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"537e0f48-ce30-4b1d-b280-15bebe605e9f\",\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updatedAt\":1721040863000,\"verifySerial\":\"4d9b656d-1929-4225-a0d0-f9ddf1858aa5\",\"verifyToken\":\"mock-trans-serial1721040789020\"},{\"assetBank\":\"PAYMENT\",\"bankCardNo\":\"6222023605477761765\",\"bankCode\":\"ICBC\",\"bankName\":\"工商银行\",\"busType\":\"API_ASSET\",\"cardId\":\"21207ed7-2d3e-45b7-a798-c0451728eabc\",\"cardType\":\"DEBIT\",\"channel\":\"DXM\",\"createdAt\":1721039806000,\"cuid\":\"202308311050001\",\"id\":3494,\"idNo\":\"420101199506176750\",\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"serial\":\"a17feaa3e98644b78721b1e24205da23\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"430ff7a4-201c-472e-aec2-374d08590590\",\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updatedAt\":1721048540000,\"verifySerial\":\"c1f6eace-bcfe-4e02-b6ad-b9c8660ce641\",\"verifyToken\":\"mock-trans-serial1721048525714\"},{\"assetBank\":\"PAYMENT\",\"bankCardNo\":\"6222023605477761766\",\"bankCode\":\"ICBC\",\"bankName\":\"工商银行\",\"busType\":\"API_ASSET\",\"cardId\":\"ed8607fa-c6e0-47a4-9727-330f85247900\",\"cardType\":\"DEBIT\",\"channel\":\"DXM\",\"createdAt\":1693454226000,\"cuid\":\"202308311050001\",\"id\":2522,\"idNo\":\"420101199506176750\",\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"serial\":\"39039970542f42b28c083473ee5a2f33\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"c2f0eccc-7ded-436f-a219-ff753683c078\",\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updatedAt\":1693454245000,\"verifySerial\":\"f6e09ae1-1994-4302-b913-891003209c4c\",\"verifyToken\":\"mock-trans-serial1693454226830\"},{\"assetBank\":\"XYXJ\",\"bankCardNo\":\"6222023605477761766\",\"bankCode\":\"ICBC\",\"bankName\":\"工商银行\",\"busType\":\"API_ASSET\",\"cardId\":\"ed8607fa-c6e0-47a4-9727-330f85247900\",\"cardType\":\"DEBIT\",\"channel\":\"DXM\",\"createdAt\":1693454286000,\"cuid\":\"202308311050001\",\"id\":2523,\"idNo\":\"420101199506176750\",\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"serial\":\"97a72ae453eb415180804ec40483a8b8\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"77d843c4-5c65-4b13-aa3a-1649854c3597\",\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updatedAt\":1693454309000,\"verifySerial\":\"e1e84bf8-08e3-4efb-8c5c-1237a9b6ffac\"},{\"assetBank\":\"DYBANK\",\"bankCardNo\":\"6222023605477761767\",\"bankCode\":\"ICBC\",\"bankName\":\"工商银行\",\"busType\":\"API_ASSET\",\"cardId\":\"283887c5-d9ff-4b27-bcd3-f369034d3317\",\"cardType\":\"DEBIT\",\"channel\":\"DXM\",\"createdAt\":1713173849000,\"cuid\":\"202308311050001\",\"id\":3044,\"idNo\":\"420101199506176750\",\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"serial\":\"d00da1d87f604840a0eca64bb6b497b6\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"dd88cec3-86f5-4c3e-979d-157bee9d8d5c\",\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updatedAt\":1713173876000,\"verifySerial\":\"49ff3d7c-274b-456e-80ac-84d0b6939222\",\"verifyToken\":\"mock-trans-serial1713173849553\"},{\"assetBank\":\"HTBANK\",\"bankCardNo\":\"6222023605477761767\",\"bankCode\":\"ICBC\",\"bankName\":\"工商银行\",\"busType\":\"API_ASSET\",\"cardId\":\"283887c5-d9ff-4b27-bcd3-f369034d3317\",\"cardType\":\"DEBIT\",\"channel\":\"DXM\",\"createdAt\":1719818780000,\"cuid\":\"202308311050001\",\"id\":3433,\"idNo\":\"420101199506176750\",\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"serial\":\"682b0a0dcd9d47798f2e90deb0da24f8\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"63705fdd-6f86-444d-ace9-07414e76e09e\",\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updatedAt\":1719818808000,\"verifySerial\":\"cb8098cc-97a2-405a-91a7-c49271c4f3de\",\"verifyToken\":\"mock-trans-serial1719818780478\"},{\"assetBank\":\"PAYMENT\",\"bankCardNo\":\"6222023605477761767\",\"bankCode\":\"ICBC\",\"bankName\":\"工商银行\",\"busType\":\"API_ASSET\",\"cardId\":\"283887c5-d9ff-4b27-bcd3-f369034d3317\",\"cardType\":\"DEBIT\",\"channel\":\"DXM\",\"createdAt\":1693483085000,\"cuid\":\"202308311050001\",\"id\":2534,\"idNo\":\"420101199506176750\",\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"serial\":\"8e73222262a64cf1b67da84a4b3d8fe0\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"fdb506bf-291d-4874-af26-99d1cf802f20\",\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updatedAt\":1694590319000,\"verifySerial\":\"c79be91e-5608-4a1e-82b1-0ba4d01768e8\",\"verifyToken\":\"mock-trans-serial1694590319166\"},{\"assetBank\":\"XYXJ\",\"bankCardNo\":\"6222023605477761767\",\"bankCode\":\"ICBC\",\"bankName\":\"工商银行\",\"busType\":\"API_ASSET\",\"cardId\":\"283887c5-d9ff-4b27-bcd3-f369034d3317\",\"cardType\":\"DEBIT\",\"channel\":\"DXM\",\"createdAt\":1693564896000,\"cuid\":\"202308311050001\",\"id\":2544,\"idNo\":\"420101199506176750\",\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"serial\":\"0f9b1fbd9f374fc28a2695996c20a82e\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"c26c395d-f6b7-415a-ad1e-60e37ceddc30\",\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updatedAt\":1713173810000,\"verifySerial\":\"fbb0cba6-04ea-46b2-babc-63344ede5a04\"},{\"assetBank\":\"HTBANK\",\"bankCardNo\":\"6222023605477761780\",\"bankCode\":\"ICBC\",\"bankName\":\"工商银行\",\"busType\":\"API_ASSET\",\"cardId\":\"585df920-37d0-44ff-8488-1d0db59730df\",\"cardType\":\"DEBIT\",\"channel\":\"DXM\",\"createdAt\":1728442961000,\"cuid\":\"202308311050001\",\"id\":4021,\"idNo\":\"420101199506176750\",\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"serial\":\"00f53d58e57d4571b6f80ebc86e3cdd8\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"6f29daee-5854-4aee-9bef-549d8a06ebbb\",\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updatedAt\":1728442975000,\"verifySerial\":\"90a98dae-f3d0-4b4e-be21-d5b5f5a8a4eb\",\"verifyToken\":\"mock-trans-serial1728442961265\"},{\"assetBank\":\"PAYMENT\",\"bankCardNo\":\"6222023605477761780\",\"bankCode\":\"ICBC\",\"bankName\":\"工商银行\",\"busType\":\"API_ASSET\",\"cardId\":\"585df920-37d0-44ff-8488-1d0db59730df\",\"cardType\":\"DEBIT\",\"channel\":\"DXM\",\"createdAt\":1728441981000,\"cuid\":\"202308311050001\",\"id\":4020,\"idNo\":\"420101199506176750\",\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"serial\":\"a67bcbbe47674ea2b8b9e2d8e62bce19\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"183a947b-1bea-4070-a33c-f2b31381a111\",\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"updatedAt\":1728442023000,\"verifySerial\":\"284970bc-f131-4595-ab39-1b827e34c0d8\",\"verifyToken\":\"mock-trans-serial1728441981441\"}]";
                    return JSON.parseArray(result, BindCard.class);
                });
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,"VIVO");
        QueryCardRequest queryCardRequest = new QueryCardRequest();
        QueryCardResponse queryCardResponse = (QueryCardResponse) queryCardSignHandlerService.handle(queryCardRequest);
        System.out.println(JSON.toJSONString(queryCardResponse));
    }
}