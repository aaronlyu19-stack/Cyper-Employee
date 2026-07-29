package cn.caijiajia.channelcore.difference.tckj.service.credit;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 18:24
 */
public class TckjCreditSubmitServiceImplTest {

    @InjectMocks
    private TckjCreditSubmitServiceImpl tckjCreditSubmitService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private TckjUserImageNewService tckjUserImageNewService;

    @Mock
    private TckjUserImageService tckjUserImageService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void beforeCreditSubmit() {

        Mockito.when(tckjUserImageNewService.getUserImages(Mockito.anyString(), Mockito.anyString(),
                Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(Lists.newArrayList());

        Map<String, ImageInfoReq> userImages = Maps.newHashMap();
        userImages.put("certFrontImageId",new ImageInfoReq());
        userImages.put("certBackImageId",new ImageInfoReq());
        userImages.put("faceReconImageId",new ImageInfoReq());

        Mockito.when(tckjUserImageService.getUserImages(Mockito.anyString(), Mockito.anyString(),
                        Mockito.anyString()))
                .thenReturn(userImages);

        // Prepare test data
        CreditApplyRequest applyRequest = new CreditApplyRequest();
        applyRequest.setChannel("channel");
        applyRequest.setUid("uid");
        applyRequest.setExtendData(new HashMap<>());
        IdentificationInfoReq identificationInfoBO = new IdentificationInfoReq();
        applyRequest.setIdentificationInfoBO(identificationInfoBO);


        Map<String, Object> extendData = Maps.newHashMap();

        String req = "{\"addInfo\":{\"device\":{\"brand\":\"OPPOR11sPlus\",\"deviceId\":\"dDaIwkLISrOAjEk4fWJWW1ZMaM2Bs3iNbhoC3BUmDH4q+N3Utz6IRfXISWGuONwJ\",\"imei\":\"868400038082692\",\"ip\":\"36.162.211.79\",\"lat\":\"29.647763\",\"lon\":\"91.074864\",\"mac\":\"\",\"model\":\"\",\"networkType\":\"NETWORK_WIFI\",\"os\":\"android\",\"osVersion\":\"25\",\"resolutionRatio\":\"1080x2160\",\"ua\":\"Mozilla / 5.0(Linux; Android 7.1 .1; OPPO R11s Plus Build / NMF26X; wv)\"},\"extendInfo\":{\"isHighQuality\":0},\"idcardInfo\":{\"backCardRect\":\"{\\\"rb\\\":{\\\"x\\\":792,\\\"y\\\":595},\\\"rt\\\":{\\\"x\\\":765,\\\"y\\\":96},\\\"lb\\\":{\\\"x\\\":-8,\\\"y\\\":593},\\\"lt\\\":{\\\"x\\\":-8,\\\"y\\\":101}}\",\"backCompleteness\":\"1\",\"backLegality\":\"{\\\"Screen\\\":0,\\\"Edited\\\":0,\\\"ID_Photo_Threshold\\\":0.8,\\\"Temporary_ID_Photo\\\":0,\\\"Photocopy\\\":0.009,\\\"ID_Photo\\\":0.991}\",\"frontCardRect\":\"{\\\"rb\\\":{\\\"x\\\":825,\\\"y\\\":585},\\\"rt\\\":{\\\"x\\\":772,\\\"y\\\":55},\\\"lb\\\":{\\\"x\\\":-87,\\\"y\\\":625},\\\"lt\\\":{\\\"x\\\":-95,\\\"y\\\":82}}\",\"frontCompleteness\":\"1\",\"frontLegality\":\"{\\\"Screen\\\":0.001,\\\"Edited\\\":0,\\\"ID_Photo_Threshold\\\":0.8,\\\"Temporary_ID_Photo\\\":0,\\\"Photocopy\\\":0,\\\"ID_Photo\\\":0.999}\",\"idBack\":\"https://pic1.58cdn.com.cn/mobile/big/xx.jpg\",\"idFront\":\"https://pic1.58cdn.com.cn/mobile/big/x.jpg\",\"ocrAddress\":\"{\\\"result\\\":\\\"XX市龙XX路19号\\\",\\\"rect\\\":{\\\"rb\\\":{\\\"x\\\":453,\\\"y\\\":403},\\\"rt\\\":{\\\"x\\\":449,\\\"y\\\":331},\\\"lb\\\":{\\\"x\\\":96,\\\"y\\\":417},\\\"lt\\\":{\\\"x\\\":94,\\\"y\\\":344}},\\\"logic\\\":0,\\\"quality\\\":0.802}\",\"ocrGender\":\"{\\\"result\\\":\\\"男\\\",\\\"rect\\\":{\\\"rb\\\":{\\\"x\\\":126,\\\"y\\\":244},\\\"rt\\\":{\\\"x\\\":125,\\\"y\\\":214},\\\"lb\\\":{\\\"x\\\":97,\\\"y\\\":245},\\\"lt\\\":{\\\"x\\\":96,\\\"y\\\":215}},\\\"logic\\\":0,\\\"quality\\\":0.884}\",\"ocrIdcardNo\":\"{\\\"result\\\":\\\"110110190001010000\\\",\\\"rect\\\":{\\\"rb\\\":{\\\"x\\\":712,\\\"y\\\":529},\\\"rt\\\":{\\\"x\\\":710,\\\"y\\\":497},\\\"lb\\\":{\\\"x\\\":228,\\\"y\\\":549},\\\"lt\\\":{\\\"x\\\":227,\\\"y\\\":517}},\\\"logic\\\":0,\\\"quality\\\":0.389}\",\"ocrIssuedBy\":\"{\\\"result\\\":\\\"XX市公安局XX分局\\\",\\\"rect\\\":{\\\"rb\\\":{\\\"x\\\":619,\\\"y\\\":480},\\\"rt\\\":{\\\"x\\\":618,\\\"y\\\":450},\\\"lb\\\":{\\\"x\\\":317,\\\"y\\\":480},\\\"lt\\\":{\\\"x\\\":317,\\\"y\\\":450}},\\\"logic\\\":0,\\\"quality\\\":0.66}\",\"ocrName\":\"{\\\"result\\\":\\\"卫佳琪\\\",\\\"rect\\\":{\\\"rb\\\":{\\\"x\\\":198,\\\"y\\\":173},\\\"rt\\\":{\\\"x\\\":196,\\\"y\\\":139},\\\"lb\\\":{\\\"x\\\":101,\\\"y\\\":176},\\\"lt\\\":{\\\"x\\\":100,\\\"y\\\":142}},\\\"logic\\\":0,\\\"quality\\\":0.895}\",\"ocrNationality\":\"{\\\"result\\\":\\\"汉\\\",\\\"rect\\\":{\\\"rb\\\":{\\\"x\\\":300,\\\"y\\\":235},\\\"rt\\\":{\\\"x\\\":299,\\\"y\\\":207},\\\"lb\\\":{\\\"x\\\":271,\\\"y\\\":236},\\\"lt\\\":{\\\"x\\\":269,\\\"y\\\":208}},\\\"logic\\\":0,\\\"quality\\\":0.914}\",\"ocrValidDateEnd\":\"{\\\"result\\\":\\\"20340928\\\",\\\"rect\\\":{\\\"rb\\\":{\\\"x\\\":640,\\\"y\\\":546},\\\"rt\\\":{\\\"x\\\":638,\\\"y\\\":518},\\\"lb\\\":{\\\"x\\\":318,\\\"y\\\":545},\\\"lt\\\":{\\\"x\\\":317,\\\"y\\\":517}},\\\"logic\\\":0,\\\"quality\\\":0.676}\",\"ocrValidDateStart\":\"{\\\"result\\\":\\\"20140928\\\",\\\"rect\\\":{\\\"rb\\\":{\\\"x\\\":640,\\\"y\\\":546},\\\"rt\\\":{\\\"x\\\":638,\\\"y\\\":518},\\\"lb\\\":{\\\"x\\\":318,\\\"y\\\":545},\\\"lt\\\":{\\\"x\\\":317,\\\"y\\\":517}},\\\"logic\\\":0,\\\"quality\\\":0.676}\"},\"livingInfo\":{\"attackResult\":\"false\",\"attackScore\":\"5.5358732E-6\",\"attackThreshold\":\"0.5\",\"attack_result\":\"{\\\"result\\\":\\\"false\\\",\\\"score\\\":\\\"5.5358732E-6\\\",\\\"threshold\\\":\\\"0.5\\\"}\",\"confidence\":\"78.74538\",\"creditResult\":\"1\",\"livingPhoto\":\"http://pic.58.com/bodyauth/n_v269e969ebe45543de80ad17d735759d6a.jpg\",\"livingScore\":\"78.74538\",\"oneE3\":\"62.168713\",\"oneE4\":\"69.31534\",\"oneE5\":\"74.39926\",\"oneE6\":\"78.038055\",\"result_code\":\"1000\",\"thresholds\":\"{\\\"1e-6\\\":\\\"78.038055\\\",\\\"1e-5\\\":\\\"74.39926\\\",\\\"1e-4\\\":\\\"69.31534\\\",\\\"1e-3\\\":\\\"62.168713\\\"}\"},\"userInfo\":{\"address\":\"望京地区\",\"area\":\"朝阳\",\"city\":\"北京\",\"company\":\"58金融\",\"education\":\"3\",\"income\":\"4\",\"marriage\":1,\"nature\":\"1\",\"province\":\"北京\",\"purpose\":0,\"relation\":[{\"relationName\":\"张三\",\"relationPhone\":\"13921213434\",\"relationShip\":\"0\"},{\"relationName\":\"李四\",\"relationPhone\":\"13821213434\",\"relationShip\":\"6\"}]}},\"openId\":\"a0e7271d-8a7d-4242-8bd3-a42c1a6ade42\",\"orderId\":426123451231,\"orderInfo\":{\"createTime\":1550643177,\"idCard\":\"420101199506225081\",\"phone\":\"15879595005\",\"productId\":30039,\"userName\":\"卫佳琪\"}}";
        // Arrange
        TckjCreditApplyRequest creditApplyRequest = JSON.parseObject(req, TckjCreditApplyRequest.class);

        extendData.put("originRequest",creditApplyRequest);
        applyRequest.setExtendData(extendData);

        // Mock dependencies
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(true);
        // Call the method under test
        Boolean result = tckjCreditSubmitService.beforeCreditSubmit(applyRequest);


        applyRequest.setFaceInfoBO(new FaceInfoReq());
        // Mock dependencies
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(false);
        result = tckjCreditSubmitService.beforeCreditSubmit(applyRequest);

    }
}