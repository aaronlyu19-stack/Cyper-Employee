package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/9/14 14:11
 */
public class JingdongSyncCardAgreementNoServiceTest {

    @InjectMocks
    private JingdongSyncCardAgreementNoService syncCardAgreementNoService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private ValidationFeignClient validationFeignClient;

    @Mock
    private CommonService commonService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void queryAndSync() {
        String param = "{\"uid\":\"07ed9112-e3eb-43c5-9bc3-187fcac0a3fe\",\"serial\":\"21221124613798507\",\"channel\":\"JDJQ\",\"userId\":\"0b0f7a510f2d4e87b2079bcc57705063\"}";

        Mockito.when(configsUtil.getChannelParam(Mockito.any()))
                        .thenAnswer(invocationOnMock -> {
                            String result = "{\"signUrlPrefix\":\"https://c.sit.lattebank.com\",\"appOrderinfoShow\":false,\"assetBankMap\":{\"YILLION\":\"huanbei_001_yl01\"},\"appContractShow\":false,\"desKey\":\"0101010101010101\",\"stageList\":[3,6,12],\"checkAccessReject\":true,\"accessBizFlowNo\":\"PF-20210715172333\",\"lendSource\":[\"API_JDJQ\"],\"sceneCodes\":[\"APPLY_STEP\",\"LOAN_STEP\",\"BINDCARD_STEP\"],\"asyncSumbitApplyMaxIsDone\":\"true\",\"creditTemplate\":\"JDJQ_APPLY\",\"creditResultNotify\":\"/inv/crpl/loan/v2\",\"contractUrl\":\"https://c.sit.lattebank.com/channelcore\",\"availableQuotaChangeNotify\":\"/inv/crpl/loan/v2\",\"supplier\":\"TC\",\"appId\":\"CRPLV2_HUANBEI\",\"accessTypeList\":[\"LOCAL_WHITELIST\",\"AUDIT_CORE\"],\"lendProduct\":\"API_ASSET_SELF\",\"isNewContract\":true,\"cardSystemCode\":\"JDJQ\",\"egressAlias\":\"egress_API_JDJQ\",\"creditInfoQuery\":\"/inv/crpl/loan/v2\",\"productId\":\"jingdongchannel\",\"applyChannel\":\"JDJQ\",\"canPrepay\":1,\"repayPlanNotify\":\"/inv/crpl/loan/v2\",\"getPublicKey\":\"/inv/crpl/loan/v2\",\"bindCardBizFlowNo\":\"PF-20200729153525\",\"lendResultNotify\":\"/inv/crpl/loan/v2\",\"merchId\":\"102011503011\",\"repayResultNotify\":\"/inv/crpl/loan/v2\",\"creditApplyBizFlowNo\":\"PF-20211101153839\",\"appBindCardShow\":false,\"checkAccessRejectDays\":30,\"channelName\":\"京东借钱\",\"businessType\":[\"API_ASSET\"],\"cardFunction\":\"JDJQ\",\"accessBizflowResult\":\"accessBizflowResult\",\"creditCoreTokenId\":\"f4a089cf-617e-42de-837e-a0c814e534fe\",\"queryBankCardInfo\":\"/inv/crpl/loan/v2\"}";
                            return JSON.parseObject(result);
                        });
        Mockito.when(commonService.egressPost(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                        .thenAnswer(invocationOnMock -> {
                            return "{\"sysInfo\":{\"sysCode\":\"00000\",\"sysTime\":\"20240914141846\",\"sysMsg\":\"成功\"},\"bizInfo\":{\"bankCardInfo\":{\"agreementNo\":\"2022112420382123459\",\"bankNo\":\"ICBC\",\"bankName\":\"工商银行\",\"userTel\":\"18202048608\",\"cardNo\":\"6222022435596788189\",\"certificateNo\":\"530823198012284775\",\"certificateType\":\"0\",\"username\":\"练佯郗\"},\"bizMsg\":\"成功\",\"bizCode\":\"00000\"}}";
                        });
        syncCardAgreementNoService.queryAndSync(JSON.parseObject(param,Map.class));

        Mockito.when(commonService.egressPost(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return "{\"sysInfo\":{\"sysCode\":\"00000\",\"sysTime\":\"20240914142043\",\"sysMsg\":\"成功\"},\"bizInfo\":{\"bizMsg\":\"未找到请求数据\",\"bizCode\":\"CRPL0000011\"}}";
                });
        syncCardAgreementNoService.queryAndSync(JSON.parseObject(param,Map.class));

    }
}