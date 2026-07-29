package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.vivo.conver.lend.VivoLendSubmitConvert;
import cn.caijiajia.channelcore.difference.vivo.service.VivoUserImageService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.img.ApplyImageService;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import javax.validation.Validator;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/3/13.
 */
public class VivoLendSubmitConvertTest {

    @InjectMocks
    private VivoLendSubmitConvert vivoLendSubmitConvert;
    @Mock
    private Validator validator;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Mock
    private VivoUserImageService vivoUserImageService;
    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Mock
    private ApplyImageService applyImageService;
    @Mock
    private CreditcoreDelegator creditcoreDelegator;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);
    }

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject());
        Map<String, ImageInfoReq> userImages = new HashMap<>();
        userImages.put("idCardFront", new ImageInfoReq());
        userImages.put("idCardBack", new ImageInfoReq());
        when(vivoUserImageService, "getUserImages", any(), any()).thenReturn(userImages);
        CreditDataCollectResp infoResp = new CreditDataCollectResp();
        infoResp.setCollectStatus(CreditCollectStatusEnum.SUCCESS);
        Map<String,Object> data = new HashMap<>();
        data.put("LbsGetGeo","{}");
        infoResp.setData(data);
        Mockito.doNothing().when(creditcoreDelegator).dataCollect(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any());
        final UserApplyLog userApplyLog = new UserApplyLog();
        String applyInfo = "{\"applyNo\":\"vivo2024022118321001\",\"channel\":\"VIVO\",\"channelParams\":{\"api_appen_audit_apply_vivo_flow_type\":\"2\",\"api_appen_audit_apply_vivo_high_quality\":0,\"api_appen_audit_apply_ip_info_mark\":1,\"api_appen_audit_apply_vivo_blue_score_map\":{\"V1\":\"A\",\"V4\":\"B\"},\"api_append_access_outs\":{\"idt_cty\":\"杭州\",\"if_strategyError_flg\":\"0\",\"bizType\":\"API_ADMIT_APPLY_AUDIT\",\"add_code\":\"API0001\",\"channel\":\"VIVO\",\"if_blk\":\"0\",\"if_lgt_ent_flg\":\"0\",\"reqSerialNo\":\"ba8cec61-bcea-43aa-bc86-e74d46215109\",\"idt_prv\":\"浙江\",\"lightList\":[],\"result\":\"SUCCESS\",\"uid\":\"00000000-0000-0000-0000-000000000000\",\"businessNo\":\"b341f9a1-0d00-42c5-8ad2-ff9304b43c8b\",\"bizSerialNo\":\"b341f9a1-0d00-42c5-8ad2-ff9304b43c8b\",\"if_blk_lxr\":\"0\",\"qm_mdl_lvl\":\"5\",\"api_cus_flg\":\"a\",\"if_ent_flg\":\"1\",\"riskAuditRouteBizScene\":\"DF_API_ADMIT_APPLY_AUDIT\",\"mobile\":\"15302474491\",\"mob_cty\":\"杭州\",\"extendInfo\":{},\"if_blc_cod\":\"0\",\"mob_prv\":\"浙江\",\"desc\":\"SUCCESS\"},\"api_appen_audit_nation\":\"汉\"},\"contactInfoBO\":{\"closeMobile\":\"13678900000\",\"closeName\":\"张四\"},\"cuid\":\"testvivo2024022118321001\",\"deviceInfoBO\":{\"brand\":\"VIVO\",\"channel\":\"VIVO\",\"clientIp\":\"183.251.120.178\",\"deviceId\":\"32Tyuiu898932\",\"osType\":\"ANDROID\"},\"extendData\":{\"originRequest\":{\"userInfo\":{\"contactMobile\":\"13678900000\",\"userSex\":\"F\",\"validThrough\":\"20300405\",\"nation\":\"汉\",\"contactName\":\"张四\",\"openId\":\"testvivo2024022118321001\",\"bankMobile\":\"15302474491\",\"degree\":\"04\",\"contactRelationship\":\"03\",\"dateOfBirth\":\"19710523\",\"dwellingPlace\":{\"province\":\"重庆市\",\"city\":\"重庆市\",\"detailedAddress\":\"三牌楼112号\",\"district\":\"高新区\"},\"userName\":\"平益冉\",\"idNo\":\"42010119720921191X\",\"authority\":\"南京市公安局\",\"nativePlace\":{\"province\":\"江苏省1\",\"city\":\"南京市1\",\"detailedAddress\":\"三牌楼112号\",\"district\":\"鼓楼区1\"},\"validThroughStart\":\"20100405\"},\"creditRefNo\":\"vivo2024022118321001\",\"openId\":\"testvivo2024022118321001\",\"businessTime\":\"20221026 110351\",\"extendInfo\":{\"phone\":\"VIVO\",\"jobNature\":\"02\",\"hive_imei_abnormal_score\":1,\"faceConfidence\":92.243,\"hive_imei_stability_score\":1,\"jobType\":\"02\",\"deviceId\":\"32Tyuiu898932\",\"hive_openid_abnormal_score\":1,\"androidId\":\"32edfdfggh4324erg4\",\"hive_openid_stability_score\":1,\"flowType\":2}},\"diversionFlag\":false},\"identificationInfoBO\":{\"identificationAddress\":\"重庆市重庆市高新区三牌楼112号\",\"identificationNo\":\"42010119720921191X\",\"issueGroup\":\"南京市公安局\",\"name\":\"平益冉\",\"nation\":\"汉\",\"validDate\":\"20100405-20300405\"},\"lbsInfoBO\":{},\"uid\":\"fde92cbd-8472-4501-a283-d2b3fd11aab2\",\"userBaseInfoBO\":{\"auditMobile\":\"15302474491\",\"birthDay\":\"19710523\",\"educationEnum\":\"JUNIOR_COLLEGE\",\"identificationNo\":\"42010119720921191X\",\"mobile\":\"15302474491\",\"name\":\"胡奎\",\"sex\":\"女\",\"workType\":\"企业主\"}}";
        userApplyLog.setApplyInfo(applyInfo);
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(), any()).thenReturn(userApplyLog);
        vivoLendSubmitConvert.convertorToRequest(JSONObject.parseObject("{\"repaymentMethod\":\"PS001\",\"loanUse\":\"08\",\"openId\":\"1001003082090637277265929\",\"ifSetDefaultBankCard\":\"1\",\"extendInfo\":{\"income\":\"5001-6000\",\"spmList\":{\"h5Spm\":\"19_1_2_50_78_20200527_new\",\"fSpm\":\"1_44_159_145_12_20210106\"},\"bankCard\":{},\"nation\":\"汉\",\"jobNature\":\"01\",\"openId\":\"1001003082090637277265929\",\"companyName\":\"铨丰涂料厂\",\"childrenOrNot\":\"01\",\"bankMobile\":\"159***70\",\"contactRelationship\":\"05\",\"dwellingPlace\":{\"province\":\"河南省\",\"city\":\"信阳市\",\"detailedAddress\":\"庙仙乡蒋洼村***南组\",\"district\":\"罗山县\"},\"idNo\":\"42010119720921191X\",\"hive_imei_vblue_score\":\"A\",\"marryStatus\":\"02\",\"industryType\":\"07\",\"loanBankId\":\"01101\",\"emergencyRelationship\":\"1\",\"validThroughStart\":\"20070919\",\"homeAddress\":{\"province\":\"广东省\",\"city\":\"深圳市\",\"district\":\"宝安区\",\"detailedAddress\":\"广东省深圳市***2号\"},\"contactMobile\":\"133***62\",\"userSex\":\"M\",\"faceRecordNo\":\"695222469954401280461386\",\"validThrough\":\"20270919\",\"emergencyContactName\":\"小路\",\"bankCardNo\":\"623***12\",\"contactName\":\"莹莹\",\"degree\":\"03\",\"dateOfBirth\":\"19790407\",\"userName\":\"胡奎\",\"hive_imei_vblue_score_map\":{\"V1\":\"A\"},\"firstLoanByPartner\":\"false\",\"emergencyContactPhone\":\"136***06\",\"h5Spm\":\"19_1_2_50_78_20200527_new\",\"companyAddress\":{\"province\":\"广东省\",\"city\":\"深圳市\",\"district\":\"宝安区\",\"detailedAddress\":\"广东省深圳市***2号\"},\"authority\":\"罗山县公安局\",\"loanAreaInfo\":{\"province\":\"福建省\",\"city\":\"厦门市\"},\"loanSource\":\"qb_xdzc_04_new\",\"firstLoanByUser\":\"false\",\"nativePlace\":{\"province\":\"河南省\",\"city\":\"信阳市\",\"detailedAddress\":\"庙仙乡蒋洼村***南组\",\"district\":\"罗山县\"},\"imei\":\"865569047690191\",\"hive_imei_vblue_score_map\":{\"V1\":\"A\",\"V4\":\"B\"}},\"bankCardInfo\":{\"bankCardId\":\"623***12\",\"bankCode\":\"105\",\"bankName\":\"中国建设银行\",\"cardNo\":\"623***12\",\"isDefaultCard\":true,\"mobilePhoneNo\":\"159***70\",\"userName\":\"胡奎\"},\"creditRefNo\":\"7581337673816064\",\"loanApplyTime\":\"20240313 104606\",\"transAmt\":\"3700.00\",\"installTotalCnt\":12,\"transRefNo\":\"LT14138207646796800\"}"));
    }
}
