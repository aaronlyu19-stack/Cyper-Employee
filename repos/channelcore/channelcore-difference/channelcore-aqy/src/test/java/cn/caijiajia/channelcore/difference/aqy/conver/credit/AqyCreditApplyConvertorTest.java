package cn.caijiajia.channelcore.difference.aqy.conver.credit;

import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.aqy.service.credit.AqyCreditSubmitServiceImpl;
import cn.caijiajia.channelcore.difference.aqy.service.credit.AqyUserImageService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

/**
 * <pre>
 * 授信请求参数转换
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class AqyCreditApplyConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private AqyCreditApplyConvertor convertor;
    @Mock
    private ConfigsUtil configsUtil;
    @InjectMocks
    private AqyCreditSubmitServiceImpl aqyCreditSubmitService;
    @Mock
    private AqyUserImageService userImageService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
        ChannelConfig channelConfig = new ChannelConfig();
        CreditConfig creditConfig = new CreditConfig();
        channelConfig.setCreditConfig(creditConfig);
        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString())).thenReturn(channelConfig);
        Mockito.when(configsUtil.fetchChannelConfig(Mockito.anyString(), Mockito.anyString(), Mockito.any())).thenReturn(channelConfig);

        Request request = convertor.convertorToRequest(JSONObject.parseObject("{\"userId\":\"440467858925817856\",\"applyNo\":\"CA2023021717531000908\",\"userBaseInfo\":{\"mobile\":\"1371***93\",\"educationEnum\":\"SECONDARY\",\"marriageEnum\":\"UN_MARRIAGED\",\"occupationEnum\":\"02\",\"companyName\":\"金融公司\"},\"identificationInfo\":{\"identificationNo\":\"3713***16\",\"name\":\"徐鹏\",\"identificationAddress\":\"浙江省永嘉县桥头镇四角石村54号\",\"validDate\":\"20120522-20520522\",\"nation\":\"汉\",\"issueGroup\":\"永嘉县公安局\",\"idcardFront\":\"http://10.63.9.21:8081/api/v1/core/file/test_oss_upload/13444_1537267876_1.jpg\",\"idcardBack\":\"http://10.63.9.21:8081/api/v1/core/file/test_oss_upload/13445_1537267876_2.jpg\"},\"faceInfo\":{\"facePhoto\":\"http://10.63.9.21:8081/api/v1/core/file/test_oss_upload/CASH440467858925817856_LV1660803956889.jpg\"},\"contactInfo\":{\"closeName\":\"张宗\",\"closeMobile\":\"1352***91\",\"closeRelationship\":\"05\",\"commonName\":\"工具\",\"commonMobile\":\"1326***65\",\"commonRelationship\":\"03\"},\"locationInfo\":{\"liveAddressPro\":\"北京市\",\"liveAddressCity\":\"北京市\",\"liveAddressArea\":\"东城区\",\"liveDetailAddress\":\"山东省沂水县黄山铺镇大松林村455号\",\"ip\":\"202.108.14.240\"},\"deviceInfo\":{\"brand\":\"HUAWEI\",\"osType\":\"Android\",\"model\":\"SEA-AL10\",\"imei\":\"860865043536239\",\"imsi\":\"460013261512306\",\"deviceId\":\"83b9e5a97c21460ec7945901647dddc71105\",\"androidId\":\"361c43ab743d57b6\",\"wifiName\":\"<unknown ssid>\",\"wifiMac\":\"02:00:00:00:00:00\",\"networkStatus\":\"wifi\",\"hasRoot\":\"F\",\"isEmulator\":\"F\",\"operater\":\"unknown\",\"clientOsVersion\":\"10\",\"clientOsVersionInt\":\"29\"}}"));
        String s = JSON.toJSONString(request);
        CreditApplyRequest creditApplyRequest = JSON.parseObject(s, CreditApplyRequest.class);
        aqyCreditSubmitService.beforeCreditSubmit(creditApplyRequest);

        DefaultResponseBody response = new DefaultResponseBody();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        Response response1 = convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());

    }

}