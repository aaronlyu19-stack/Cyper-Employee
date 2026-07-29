package cn.caijiajia.channelcore.difference.bairong.conver.lend;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongInDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend.BairongLendSubmitRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend.BairongLendSubmitResponse;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.difference.bairong.service.BairongCreditQueryService;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import javax.validation.Validator;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongLendSubmitConvertTest {

    @InjectMocks
    private BairongLendSubmitConvert bairongLendSubmitConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private LendBasicServiceImpl lendBasicService;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private Validator validator;
    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Mock
    private BairongCreditQueryService bairongCreditQueryService;
    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Mock
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Spy
    private LendTrackingService lendTrackingService;

    @Mock
    private TrackingProducer trackingProducer;

    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        LendOrder lendOrder = new LendOrder();
        Mockito.when(lendOrderWrapMapper.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(lendOrder);

        Mockito.when(bairongCreditQueryService.queryAgentIdByApplyId(Mockito.anyString()))
                .thenReturn(3);

        Mockito.when(apiLendPurposeDictService.apiLendPurpose(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn("1");

        BairongInDTO inDto = new BairongInDTO();

        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().setRequest(inDto);

        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(new LendOrder() {
        });

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("bryc_hello_id", "1000");
        jsonObject.put("bryc_zhuanzhuan_id", Lists.newArrayList(3));
        jsonObject.put("stageList", Lists.newArrayList(3));

        when(configsUtil, "getChannelParam", any()).thenReturn(jsonObject);

        UserApplyLog userApplyLog = new UserApplyLog();
        userApplyLog.setApplyInfo("{\"applyNo\":\"1016378980\",\"channel\":\"BRYC\",\"channelParams\":{\"api_appen_audit_bryc_agent_name\":\"钱小乐\",\"api_appen_audit_apply_ip_info_mark\":1,\"api_appen_audit_bryc_pid\":300064,\"api_append_access_outs\":{\"idt_cty\":\"杭州\",\"if_strategyError_flg\":\"0\",\"bizType\":\"API_ADMIT_APPLY_AUDIT\",\"add_code\":\"API0001\",\"channel\":\"BRYC\",\"if_blk\":\"0\",\"if_lgt_ent_flg\":\"0\",\"reqSerialNo\":\"271e88cd-fc2e-4f14-aed5-151b9079f516\",\"idt_prv\":\"浙江\",\"lightList\":[],\"result\":\"SUCCESS\",\"uid\":\"00000000-0000-0000-0000-000000000000\",\"businessNo\":\"0cffd801-34d2-448f-a9d6-3d0aa8ea9df8\",\"bizSerialNo\":\"0cffd801-34d2-448f-a9d6-3d0aa8ea9df8\",\"if_blk_lxr\":\"0\",\"qm_mdl_lvl\":\"5\",\"api_cus_flg\":\"a\",\"if_ent_flg\":\"1\",\"riskAuditRouteBizScene\":\"DF_API_ADMIT_APPLY_AUDIT\",\"mobile\":\"17816091245\",\"mob_cty\":\"杭州\",\"extendInfo\":{},\"if_blc_cod\":\"0\",\"mob_prv\":\"浙江\",\"desc\":\"SUCCESS\"},\"api_appen_audit_bryc_agent_id\":1000,\"api_appen_audit_nation\":\"汉\"},\"contactInfoBO\":{\"closeMobile\":\"13987776666\",\"closeName\":\"王有胜\",\"commonMobile\":\"16666667777\",\"commonName\":\"李有才\",\"contactRelFst\":\"父亲\",\"contactRelSec\":\"同事\"},\"cuid\":\"9d50b16bac311b98cec0202c40288da4\",\"deviceInfoBO\":{\"androidId\":\"8ccfff09c485df1b\",\"channel\":\"BRYC\",\"clientIp\":\"210.22.160.170\",\"clientMac\":\"3c:6a:48:3f:d8:e7\",\"imei\":\"\",\"imsi\":\"\",\"isJailBreak\":\"null\",\"isRoot\":\"false\",\"isVirtual\":\"false\",\"latitude\":\"31.134232\",\"longitude\":\"121.437970\",\"model\":\"NZA-AL00(NZA-AL00)\",\"networkType\":\"WIFI\",\"osName\":\"Android\",\"osType\":\"ANDROID\",\"osVersion\":\"10\"},\"extendData\":{\"agentId\":1000,\"riskInfo\":{},\"originRequest\":{\"applyId\":1016378980,\"agentId\":1000,\"supplementInfo\":{\"occupation\":\"20010\"},\"contactInfo\":[{\"phone\":\"13987776666\",\"name\":\"王有胜\",\"sort\":1,\"relation\":\"80001\"},{\"phone\":\"16666667777\",\"name\":\"李有才\",\"sort\":2,\"relation\":\"90002\"}],\"agentName\":\"钱小乐\",\"idInfo\":{\"address\":\"内蒙古\",\"gender\":1,\"nation\":\"汉\",\"issuedBy\":\"内蒙古包头市\",\"name\":\"王薪龙\",\"validStartDate\":\"2018.12.13\",\"validEndDate\":\"2027.12.23\",\"cid\":\"150202200008082415\"},\"extendInfo\":{},\"deviceInfo\":{\"usingNetMac\":\"3c:6a:48:3f:d8:e7\",\"mobileNetworkType\":\"\",\"wifi\":[],\"networkOperator\":\"\",\"ip\":\"210.22.160.170\",\"gps\":{\"x\":\"121.437970\",\"y\":\"31.134232\"},\"imsi\":\"\",\"totalStorage\":\"109\",\"totalMemory\":\"5.69\",\"osVersion\":\"10\",\"hasRoot\":\"0\",\"sim\":\"\",\"imei\":\"\",\"model\":\"NZA-AL00(NZA-AL00)\",\"networkType\":\"WIFI\",\"androidId\":\"8ccfff09c485df1b\",\"isIos\":false,\"isSimulator\":\"0\"},\"livingInfo\":{\"checkType\":0},\"basicInfo\":{\"companyCity\":\"北京市\",\"companyDistrict\":\"东城区\",\"houseProvinceId\":\"110000\",\"companyDistrictId\":\"110101\",\"companyName\":\"王德发科技有限股份\",\"companyProvinceId\":\"110000\",\"degree\":\"30002\",\"houseDistrictId\":\"110101\",\"companyCityId\":\"110100\",\"houseCityId\":\"110100\",\"houseProvince\":\"北京\",\"phone\":\"17816091245\",\"houseDistrict\":\"东城区\",\"marriage\":\"50001\",\"companyAddress\":\"东信大道8888号\",\"companyProvince\":\"北京\",\"houseAddress\":\"朝阳街道201号\",\"houseCity\":\"北京市\"}},\"diversionFlag\":false,\"agentName\":\"钱小乐\"},\"faceInfoBO\":{\"facePhoto\":{\"bucketName\":\"lattebank-applycenter-sit\",\"fileName\":\"f4398f7d-d9ac-4f60-8ff6-aa45093aa0a1\",\"filePath\":\"channelcore/DDJR/face/photo/\"},\"photo1\":{\"$ref\":\"$.faceInfoBO.facePhoto\"},\"photo2\":{\"$ref\":\"$.faceInfoBO.facePhoto\"},\"photo3\":{\"$ref\":\"$.faceInfoBO.facePhoto\"},\"photo4\":{\"$ref\":\"$.faceInfoBO.facePhoto\"},\"supplier\":\"TC\"},\"identificationInfoBO\":{\"idCardBack\":{\"bucketName\":\"lattebank-applycenter-sit\",\"fileName\":\"4bf483a1-d155-475e-9798-f48843bc0ccb\",\"filePath\":\"channelcore/DDJR/idCard/photo/\"},\"idCardFront\":{\"bucketName\":\"lattebank-applycenter-sit\",\"fileName\":\"1c1c32d7-d49a-402a-9cc7-b8ff06f0848b\",\"filePath\":\"channelcore/DDJR/idCard/photo/\"},\"identificationAddress\":\"内蒙古\",\"identificationNo\":\"150202200008082415\",\"issueGroup\":\"内蒙古包头市\",\"name\":\"王薪龙\",\"nation\":\"汉\",\"validDate\":\"2018.12.13-2027.12.23\"},\"lbsInfoBO\":{\"city\":\"北京市\",\"countryTown\":\"东城区\",\"detailAddress\":\"北京北京市东城区朝阳街道201号\",\"ip\":\"210.22.160.170\",\"meridian\":\"121.437970\",\"parallel\":\"31.134232\",\"province\":\"北京\"},\"uid\":\"4ed09721-67e5-4dbd-b288-3ad6500a1293\",\"userBaseInfoBO\":{\"auditMobile\":\"17816091245\",\"cityForCompany\":\"北京市\",\"companyAddress\":\"东信大道8888号\",\"companyName\":\"王德发科技有限股份\",\"countryTownForCompany\":\"东城区\",\"educationEnum\":\"POSTGRADUATE\",\"identificationNo\":\"150202200008082415\",\"marriageEnum\":\"MARRIAGED\",\"mobile\":\"17816091245\",\"name\":\"王薪龙\",\"provinceForCompany\":\"北京\",\"residenceAddress\":\"朝阳街道201号\",\"sex\":\"男\",\"workType\":\"制造业\"}}");
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(), any()).thenReturn(userApplyLog);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);
    }

    @Test
    public void test1() {
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(true);

        BairongLendSubmitRequest bairongLendSubmitRequest = JSONObject.parseObject("{\"loanReason\":\"70006\",\"successUrl\":\"https://h5.shurongdai.cn/scenesweb/src/p/index/index.html#/operateResult?type=loanSuccess&borrowId=2009251425&token=421205CF6AB69252E612095DE1A07E4B&uid=2456169&bucketNo=20&agentId=3055&timestamp=1652347817760\",\"loanAmount\":4000,\"applyId\":2009251425,\"captcha\":\"\",\"phone\":\"1528***26\",\"faceAuth\":0,\"bankCardNum\":\"6217***23\",\"name\":\"申正\",\"loanId\":2010969461,\"loanPeriod\":12,\"failedUrl\":\"https://h5.shurongdai.cn/scenesweb/src/p/index/index.html#/operateResult?type=loanFailure&borrowId=2009251425&token=421205CF6AB69252E612095DE1A07E4B&uid=2456169&bucketNo=20&agentId=3055&timestamp=1652347817760\",\"cid\":\"5116***72\"}", BairongLendSubmitRequest.class);
        BairongLendSubmitRequest.ExtendInfo extendInfo = new BairongLendSubmitRequest.ExtendInfo();
        extendInfo.setCompanyAddress("111111");
        extendInfo.setCompanyName("111111");
        extendInfo.setOccupation("111111");
        extendInfo.setMarriage("50001");
        extendInfo.setCompanyAddress("111111");
        extendInfo.setHouseAddress("11111");

        bairongLendSubmitRequest.setExtendInfo(extendInfo);

        bairongLendSubmitRequest.setBasicInfo(
                BairongLendSubmitRequest.BasicInfo.builder()
                        .houseProvince("北京")
                        .houseCity("北京")
                        .houseDistrict("北京")
                        .houseAddress("11111111")
                        .marriage("50001")
                        .degree("30001")
                        .companyName("12222")
                        .build());
        bairongLendSubmitRequest.setIdInfo(BairongLendSubmitRequest.IdInfo.builder().build());
        bairongLendSubmitRequest.setContactInfo(Lists.newArrayList(
                BairongLendSubmitRequest.ContactInfo.builder()
                        .sort(1)
                        .name("张三")
                        .relation("90001")
                        .phone("1111111111")
                        .build(),
                BairongLendSubmitRequest.ContactInfo.builder()
                        .sort(2)
                        .name("张三")
                        .relation("90001")
                        .phone("1111111111")
                        .build()));
        bairongLendSubmitRequest.setSupplementInfo(BairongLendSubmitRequest.SupplementInfo.builder()
                        .occupation("20001")
                .build());

        bairongLendSubmitConvert.convertorToRequest(JSON.toJSONString(bairongLendSubmitRequest));
        BairongLendSubmitResponse lendSubmitResponse = new BairongLendSubmitResponse();
        bairongLendSubmitConvert.convertToDto(lendSubmitResponse);

    }

    @Test
    public void test() throws Exception {

        BairongLendSubmitRequest bairongLendSubmitRequest = JSONObject.parseObject("{\"loanReason\":\"70006\",\"successUrl\":\"https://h5.shurongdai.cn/scenesweb/src/p/index/index.html#/operateResult?type=loanSuccess&borrowId=2009251425&token=421205CF6AB69252E612095DE1A07E4B&uid=2456169&bucketNo=20&agentId=3055&timestamp=1652347817760\",\"loanAmount\":4000,\"applyId\":2009251425,\"captcha\":\"\",\"phone\":\"1528***26\",\"faceAuth\":0,\"bankCardNum\":\"6217***23\",\"name\":\"申正\",\"loanId\":2010969461,\"loanPeriod\":12,\"failedUrl\":\"https://h5.shurongdai.cn/scenesweb/src/p/index/index.html#/operateResult?type=loanFailure&borrowId=2009251425&token=421205CF6AB69252E612095DE1A07E4B&uid=2456169&bucketNo=20&agentId=3055&timestamp=1652347817760\",\"cid\":\"5116***72\"}", BairongLendSubmitRequest.class);
        BairongLendSubmitRequest.ExtendInfo extendInfo = new BairongLendSubmitRequest.ExtendInfo();
        extendInfo.setCompanyAddress("111111");
        extendInfo.setCompanyName("111111");
        extendInfo.setOccupation("111111");
        extendInfo.setMarriage("111111");
        extendInfo.setCompanyAddress("111111");
        extendInfo.setHouseAddress("11111");

        bairongLendSubmitRequest.setExtendInfo(extendInfo);
        bairongLendSubmitConvert.convertorToRequest(JSON.toJSONString(bairongLendSubmitRequest));
        BairongLendSubmitResponse lendSubmitResponse = new BairongLendSubmitResponse();
        bairongLendSubmitConvert.convertToDto(lendSubmitResponse);

        //公共异常处理
        ServiceException serviceException = new ServiceException();
        serviceException.setErrorCode("aaa");
        bairongLendSubmitConvert.exceptionConvert(serviceException);
        bairongLendSubmitConvert.exceptionConvert(new BizException());
        bairongLendSubmitConvert.exceptionConvert(new TerminationException(BairongOutDTO.builder()
                .code(RespBairongSysCode.ERROR_API.getCode())
                .msg("error")
                .build()));

    }


}
