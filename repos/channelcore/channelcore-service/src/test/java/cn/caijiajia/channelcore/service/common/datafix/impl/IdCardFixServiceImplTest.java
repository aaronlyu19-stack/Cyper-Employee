package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.DataRepairRecordMapper;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.CreditCoreDelegator;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.IdCardOcrResp;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2025/1/10 17:55
 */
public class IdCardFixServiceImplTest {

    @InjectMocks
    private IdCardFixServiceImpl idCardFixService;

    @Mock
    private ImageDataService imageDataService;
    @Mock
    private CreditCoreDelegator creditCoreDelegator;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private DataRepairRecordMapper dataRepairRecordMapper;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"accessConfig\":{\"accessFactor\":\"MD5_MOBILE_CERTIFICATE_NO\",\"accessStrategy\":false,\"accessTimeOut\":5000,\"accessTypeList\":[\"AUDIT_CORE\"],\"accessWhiteList\":{},\"checkAccessReject\":false,\"checkAccessRejectDays\":30},\"cardConfig\":{\"cardFunction\":\"MSXJ\",\"cardNoNeedBindAsset\":false,\"cardSystemCode\":\"MSXJ\",\"lendBindCardImmediately\":false,\"repayBindCardImmediately\":true,\"signAndLendSubmit\":false,\"signAndRepaySubmit\":false,\"signedAndSendCode\":true},\"channel\":\"MSXJ\",\"channelBaseConfig\":{\"appBindCardShow\":true,\"appContractShow\":true,\"appId\":\"DC_HB\",\"appOrderInfoShow\":true,\"businessType\":\"API_ASSET\",\"channelName\":\"马上消金\",\"egressAlias\":\"egress_api_msxj\",\"productId\":\"msxjchannel\",\"publicKey\":\"BMvkz1s7AZhrbnGFQQYwmoiAEEhSV8yxMBYyYXvQ9TLUH/1GCOGRxIeNA4W2zUyBaqlg4xBgV7MkrxN+3Ku/U58u003d\"},\"contractConfig\":{\"bindCard\":\"BINDCARD_STEP\",\"contractMap\":{\"BIND_CARD\":\"BINDCARD_STEP\",\"CREDIT_APPLY\":\"APPLY_STEP\",\"FILTER_CREDIT_APPLY_CODE\":\"\",\"LEND\":\"LOAN_STEP\",\"FILTER_LEND_CODE\":\"\"},\"contractMergeConfigMap\":{\"BIND_CARD\":{\"contractListGroupMap\":{},\"contractMergeInfoMap\":{},\"excludeCodeList\":[],\"merge\":false},\"CREDIT_APPLY\":{\"contractListGroupMap\":{\"API_CREDIT_AGREE\":[\"hb_yhzcfwxy_zhx\",\"bh_grzxsqs\",\"hxjdzqmwtxys\",\"shuhe_cnh\",\"hxjyhrlxxsysqs\",\"hb_yhgrxxbhzc_zhx\",\"hb_yhgrxxgxsqs_zhx\",\"fzxd_zxxxclsqs\",\"zhx_zxxxclsqs\"]},\"contractMergeInfoMap\":{\"API_CREDIT_AGREE\":{\"contractCode\":\"API_CREDIT_AGREE\",\"contractName\":\"还呗授信相关授权协议\"}},\"excludeCodeList\":[],\"merge\":true,\"mergeType\":\"CUSTOM\"},\"LEND\":{\"contractListGroupMap\":{\"API_LEND_AGREE\":[\"people_credit\",\"fzxd_zxxxclsqs\",\"zhx_zxxxclsqs\",\"jkfwxy\"]},\"contractMergeInfoMap\":{\"BQDBANK\":{\"contractCode\":\"BQDBANK_POPUP\",\"contractName\":\"青岛银行借款及相关协议\"},\"NANJINGBANK\":{\"contractCode\":\"NANJINGBANK_POPUP\",\"contractName\":\"南京银行借款及相关协议2\"},\"NJBANK\":{\"contractCode\":\"NJBANK_POPUP\",\"contractName\":\"南京银行借款及相关协议1\"},\"HTBANK\":{\"contractCode\":\"HTBANK_POPUP\",\"contractName\":\"华通银行借款及相关协议\"},\"QINNOBANK\":{\"contractCode\":\"QINNOBANK_POPUP\",\"contractName\":\"秦农银行借款及相关协议\"},\"XIANBANK\":{\"contractCode\":\"XABANK_POPUP\",\"contractName\":\"西安银行借款及相关协议\"},\"API_LEND_AGREE\":{\"contractCode\":\"API_LEND_AGREE\",\"contractName\":\"还呗借款相关授权协议\"},\"DYBANK\":{\"contractCode\":\"DYBANK_POPUP\",\"contractName\":\"东营银行借款及相关协议\"}},\"excludeCodeList\":[],\"merge\":true,\"mergeType\":\"ASSET_BANK_CUSTOM\"}},\"contractUrl\":\"https://c.sit.lattebank.com/channelcore\",\"creditApply\":\"APPLY_STEP\",\"filterCreditApplyCode\":\"\",\"filterLendCode\":\"\",\"forcePopupContractList\":[\"people_credit\",\"NJBANK_POPUP\",\"XABANK_POPUP\",\"BQDBANK_POPUP\",\"QNBANK_POPUP\",\"HTBANK_POPUP\"],\"lend\":\"LOAN_STEP\",\"sceneCodes\":[\"LOAN_STEP\",\"APPLY_STEP\",\"BINDCARD_STEP\"],\"signUrlPrefix\":\"https://c.sit.lattebank.com\"},\"creditConfig\":{\"apiAssetLightWhiteList\":[],\"applyChannel\":\"MSXJ\",\"availableQuotaChangeNotify\":\"openSlsPlat/callback/notice\",\"creditAccessFeatures\":[],\"creditCoreTokenId\":\"f4a089cf-617e-42de-837e-a0c814e534fe\",\"creditResultNotify\":\"openSlsPlat/callback/notice\",\"creditStrategy\":false,\"creditTemplate\":\"MSXJ_APPLY\",\"newContract\":true,\"supplier\":\"TC\"},\"lendConfig\":{\"againRoute\":false,\"lendAgainSubmit\":false,\"lendAuditResultNotify\":\"openSlsPlat/callback/notice\",\"lendProduct\":\"API_ASSET_SELF\",\"lendResultNotify\":\"openSlsPlat/callback/notice\",\"lendSource\":\"API_MSXJ\",\"stageList\":[12]},\"repayConfig\":{\"canPrepay\":1,\"earlyRepay\":true,\"exceedRepay\":false,\"expireRepay\":false,\"repayPlanNotify\":\"openSlsPlat/callback/notice\",\"repayResultNotify\":\"openSlsPlat/callback/notice\"}}";
                    return JSON.parseObject(result, ChannelConfig.class);
                });

        Mockito.when(imageDataService.queryIdCardImageInfo(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                   return Lists.newArrayList();
                })
                .thenAnswer(invocationOnMock -> {
                    List<QueryImageInfoResp> queryImageInfoResps = Lists.newArrayList();
                    queryImageInfoResps.add(QueryImageInfoResp.builder().imgType(ImageTypeEnum.IDCARD_FRONT.name()).build());
                    queryImageInfoResps.add(QueryImageInfoResp.builder().imgType(ImageTypeEnum.IDCARD_BACK.name()).build());
                    return queryImageInfoResps;
                });

        Mockito.when(creditCoreDelegator.idCardFrontOcr(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    IdCardOcrResp idCardOcrResp = new IdCardOcrResp();
                    idCardOcrResp.setCardId("111111");
                    return idCardOcrResp;
                });
    }

    @Test
    public void fixByJob() {
        idCardFixService.fixByJob("{\"fixType\":\"FIX_ID_CARD\",\"fixBy\":\"JOB\",\"uids\":\"8f3d1457-84a5-45de-9869-de60f68123ad\",\"channel\":\"MSXJ\"}");
        idCardFixService.fixByJob("{\"fixType\":\"FIX_ID_CARD\",\"fixBy\":\"JOB\",\"uids\":\"8f3d1457-84a5-45de-9869-de60f68123ad\",\"channel\":\"MSXJ\"}");
    }

    @Test
    public void fixByDp() {
//        idCardFixService.fixByDp("{\"fixType\":\"FIX_ID_CARD\",\"fixBy\":\"DP\",\"bucketName\":\"lattebank-bigdata-dp-ads-app-blacklst-sit\",\"filePath\":\"ads_app_custaccount.db/ads_app_custaccount_cas_s_api_id_card_fix_oss/\",\"fieldList\":\"uid\",\"ossAccount\":\"bigdata\",\"ossFileDelimiter\":\",\",\"nThread\":\"1\",\"maxWaitTaskCount\":\"10\",\"channel\":\"MSXJ\"}");
    }
}