package cn.caijiajia.channelcore.difference.bairong.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongInDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongCreditApplyRequest;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongCreditApplyConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private BairongCreditApplyConvert bairongCreditApplyConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(BairongInDTO.builder().build());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("bryc_hello_id","30481");
        jsonObject.put("bryc_zhuanzhuan_id", Lists.newArrayList(3));

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(false);


        when(configsUtil, "getChannelParam", any()).thenReturn(jsonObject);

        String request = "{\"applyId\":2011666618,\"agentId\":3048,\"supplementInfo\":{\"income\":\"40003\",\"occupation\":\"20016\",\"loanReason\":\"70006\",\"industry\":\"10007\",\"desc\":\"70006\"},\"contactInfo\":[{\"phone\":\"1572123485\",\"name\":\"徐伟\",\"sort\":1,\"relation\":\"80002\"},{\"phone\":\"1516123446\",\"name\":\"张强\",\"sort\":2,\"relation\":\"90001\"}],\"agentName\":\"众安小贷\",\"idInfo\":{\"address\":\"山东省烟台市牟平区水道镇太格庄村93号\",\"gender\":1,\"nation\":\"汉\",\"issuedBy\":\"烟台市公安局牟平分局\",\"name\":\"王明\",\"validStartDate\":\"2018.03.30\",\"validEndDate\":\"2028.03.30\",\"cid\":\"3706123412\"},\"extendInfo\":{\"riskInfo\":{\"pass\":\"1\",\"Class_C_quality_customers\":\"1\",\"rs_bid_loan_org\":\"-999\",\"rs_bid_clear_org_v1\":\"-999\",\"high_quality_user_v2\":\"0\",\"sid\":\"1a160f59-e1a3-4c3f-9508-7b751dd2ead3\"}},\"deviceInfo\":{\"ip\":\"112.238.89.226\",\"gps\":{\"x\":\"121.586045\",\"y\":\"37.388681\"},\"totalMemory\":\"8\",\"osVersion\":\"10\",\"hasRoot\":0,\"imei\":\"8da012fd9f093818\",\"model\":\"V2031A\",\"location\":{\"districtCode\":\"370612\",\"province\":\"山东省\",\"city\":\"烟台市\",\"provinceCode\":\"370000\",\"cityCode\":\"370600\",\"district\":\"牟平区\"},\"androidId\":\"778444bff67dc91a493336f48b7d8aa3\",\"isIos\":false,\"isSimulator\":0},\"livingInfo\":{\"checkScore\":\"85\",\"checkType\":1},\"basicInfo\":{\"companyCity\":\"烟台市\",\"companyDistrict\":\"牟平区\",\"houseProvinceId\":370000,\"companyDistrictId\":370612,\"companyName\":\"山东烟台【途翼】\",\"companyProvinceId\":370000,\"degree\":\"30005\",\"houseDistrictId\":370612,\"companyCityId\":370600,\"houseCityId\":370600,\"houseProvince\":\"山东省\",\"phone\":\"1866123476\",\"houseDistrict\":\"牟平区\",\"marriage\":\"50002\",\"companyAddress\":\"山东省烟台市牟平区牟平区通海路\",\"houseCity\":\"烟台市\",\"houseAddress\":\"山东省烟台市牟平区\",\"companyProvince\":\"山东省\"}}";
        BairongCreditApplyRequest creditApplyRequest = JSON.parseObject(request, BairongCreditApplyRequest.class);
        JSONObject riskInfo = (JSONObject)creditApplyRequest.getExtendInfo().get("riskInfo");
        riskInfo.put("sh_sub_score_bin",1);
        riskInfo.put("sh_control_group",0);
        creditApplyRequest.getExtendInfo().put("riskInfo",riskInfo);
        bairongCreditApplyConvert.convertorToRequest(JSON.toJSONString(creditApplyRequest));

        bairongCreditApplyConvert.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        bairongCreditApplyConvert.exceptionConvert(new ServiceException());
        bairongCreditApplyConvert.exceptionConvert(new BizException());
        bairongCreditApplyConvert.exceptionConvert(new TerminationException(BairongOutDTO.builder()
                .code(RespBairongSysCode.ERROR_API.getCode())
                .msg("error")
                .build()));

    }

    @Test
    public void test2() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(BairongInDTO.builder().build());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("bryc_hello_id","30481");
        jsonObject.put("bryc_zhuanzhuan_id", Lists.newArrayList(3));

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(true);


        when(configsUtil, "getChannelParam", any()).thenReturn(jsonObject);
        BairongCreditApplyRequest bairongCreditApplyRequest = JSONObject.parseObject("{\"applyId\":2100018987,\"agentId\":1000,\"supplementInfo\":{\"income\":\"40004\",\"occupation\":\"20007\",\"companyType\":\"130001\",\"loanReason\":\"70001\",\"houseState\":\"60001\",\"industry\":\"10003\",\"email\":\"12172838@qq.com\",\"householdType\":\"200001\",\"desc\":\"70001\"},\"contactInfo\":[{\"phone\":\"158***62\",\"name\":\"年轻\",\"sort\":1,\"relation\":\"80001\"},{\"phone\":\"158***33\",\"name\":\"定西\",\"sort\":2,\"relation\":\"90001\"}],\"agentName\":\"钱小乐\",\"idInfo\":{\"address\":\"河南省尉氏县***一组\",\"gender\":0,\"nation\":\"汉\",\"issuedBy\":\"大连市公安局甘井子分局\",\"name\":\"邢志芳\",\"validStartDate\":\"2019.03.16\",\"validEndDate\":\"2029.03.16\",\"cid\":\"411***43\"},\"extendInfo\":{\"riskInfo\":{}},\"deviceInfo\":{\"ip\":\"124.64.72.219\",\"OAID\":\"b1bd809162e3ea2b\",\"gps\":{\"x\":\"116.661378\",\"y\":\"40.141160\"},\"totalMemory\":\"7.43\",\"model\":\"Xiaomi Mi 10\",\"location\":{\"districtCode\":\"110113\",\"province\":\"北京市\",\"city\":\"北京市\",\"provinceCode\":\"110000\",\"cityCode\":\"110100\",\"district\":\"顺义区\"},\"androidId\":\"550887b3e17e092e\",\"isIos\":false},\"livingInfo\":{\"checkScore\":\"97\",\"checkType\":1},\"basicInfo\":{\"companyCity\":\"\",\"companyDistrict\":\"\",\"companyName\":\"\",\"degree\":\"\",\"houseProvince\":\"\",\"phone\":\"163***25\",\"houseDistrict\":\"\",\"marriage\":\"\",\"companyAddress\":\"\",\"houseCity\":\"\",\"houseAddress\":\"\",\"companyProvince\":\"\"}}",BairongCreditApplyRequest.class);
        bairongCreditApplyRequest.getDeviceInfo().setGps(null);
        bairongCreditApplyRequest.setDeviceInfo(null);
        bairongCreditApplyConvert.convertorToRequest(JSONObject.toJSONString(bairongCreditApplyRequest));

        bairongCreditApplyConvert.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        bairongCreditApplyConvert.exceptionConvert(new ServiceException());
        bairongCreditApplyConvert.exceptionConvert(new BizException());
        bairongCreditApplyConvert.exceptionConvert(new TerminationException(BairongOutDTO.builder()
                .code(RespBairongSysCode.ERROR_API.getCode())
                .msg("error")
                .build()));
    }

    @Test
    public void testConvertCreditApplyRequest_success() {
        // Arrange
        when(configsUtil.commonInGray(Mockito.any(), Mockito.anyString(), Mockito.any())).thenReturn(false);
        JSONObject channelParam = new JSONObject();
        channelParam.put("bryc_hello_id", 1001);
        channelParam.put("bryc_zhuanzhuan_id", Arrays.asList(2001, 2002));
        channelParam.put("supplier", "test_supplier");
        when(configsUtil.getChannelParam(Mockito.any())).thenReturn(channelParam);

        BairongCreditApplyRequest request = buildValidRequest();
        HttpReqContextLocal.creation();
        BairongInDTO inDto = new BairongInDTO();
        HttpReqContextLocal.get().refreshRequest(inDto);

        // Act
        CreditApplyRequest result = (CreditApplyRequest) bairongCreditApplyConvert.convertorToRequest(JSON.toJSONString(request));

        // Assert
        assertNotNull(result);
        assertEquals(MD5Util.md5Hex("110101199003072316"), result.getCuid());
        assertNotNull(result.getUserBaseInfoBO());
        assertNotNull(result.getIdentificationInfoBO());
        assertNotNull(result.getFaceInfoBO());
        assertNotNull(result.getDeviceInfoBO());
        assertNotNull(result.getLbsInfoBO());
    }


    private BairongCreditApplyRequest buildValidRequest() {
        LBSInfoReq lbsInfoReq = new LBSInfoReq();
        lbsInfoReq.setDetailAddress("中山路123号");

        BairongCreditApplyRequest.BasicInfo basicInfo = BairongCreditApplyRequest.BasicInfo.builder()
                .phone("13800001111")
                .houseProvince("北京市")
                .houseCity("朝阳区")
                .houseDistrict("建国门外街道")
                .houseAddress("中山路123号")
                .degree("本科")
                .marriage("已婚")
                .companyName("测试公司")
                .companyProvince("北京市")
                .companyCity("海淀区")
                .companyDistrict("中关村")
                .companyAddress("科技大厦")
                .build();

        BairongCreditApplyRequest.IdInfo idInfo = BairongCreditApplyRequest.IdInfo.builder()
                .name("张三")
                .cid("110101199003072316")
                .gender(1)
                .address("北京市朝阳区")
                .validStartDate("2020-01-01")
                .validEndDate("2030-01-01")
                .nation("汉")
                .issuedBy("北京市公安局")
                .build();

        BairongCreditApplyRequest.LivingInfo livingInfo = new BairongCreditApplyRequest.LivingInfo(1);

        BairongCreditApplyRequest.ContactInfo contactInfo1 = BairongCreditApplyRequest.ContactInfo.builder()
                .name("李四")
                .phone("13800002222")
                .relation("80001")
                .sort(1)
                .build();

        BairongCreditApplyRequest.ContactInfo contactInfo2 = BairongCreditApplyRequest.ContactInfo.builder()
                .name("王五")
                .phone("13800003333")
                .relation("90001")
                .sort(2)
                .build();

        BairongCreditApplyRequest.SupplementInfo supplementInfo = new BairongCreditApplyRequest.SupplementInfo("工程师");

        BairongCreditApplyRequest.DeviceInfo deviceInfo = new BairongCreditApplyRequest.DeviceInfo();
        deviceInfo.setIsIos(false);
        deviceInfo.setOsVersion("10");
        deviceInfo.setModel("HUAWEI P30");
        deviceInfo.setNetworkType("WIFI");
        deviceInfo.setImei("IMEI1234567890");
        deviceInfo.setImsi("IMSI1234567890");
        deviceInfo.setIdfa("IDFA1234567890");
        deviceInfo.setIdfv("IDFV1234567890");
        deviceInfo.setIp("192.168.1.1");
        deviceInfo.setUsingNetMac("00:1A:2B:3C:4D:5E");
        deviceInfo.setWifi(Arrays.asList("WiFi1", "WiFi2"));
        deviceInfo.setAndroidId("ANDROID_ID_123");
        Map<String, String> gps = new HashMap<>();
        gps.put("x", "116.4074");
        gps.put("y", "39.9042");
        deviceInfo.setGps(gps);

        Map<String, Object> extendInfo = new HashMap<>();
        extendInfo.put("credit_level_v3","L1");

        return BairongCreditApplyRequest.builder()
                .agentId(1001)
                .agentName("测试渠道")
                .applyId(10001)
                .basicInfo(basicInfo)
                .idInfo(idInfo)
                .livingInfo(livingInfo)
                .contactInfo(Arrays.asList(contactInfo1, contactInfo2))
                .supplementInfo(supplementInfo)
                .deviceInfo(deviceInfo)
                .extendInfo(extendInfo)
                .build();
    }

}
