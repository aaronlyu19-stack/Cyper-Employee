package cn.caijiajia.channelcore.test.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.difference.zhongan.conver.credit.ZhonganApplyConvert;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit.ZhonganApplyResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.validation.Validator;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganApplyConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganApplyConvert zhonganApplyConvert;

    @Mock
    private Validator validator;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Test
    public void convertorToRequest() throws Exception {
        HttpReqContextLocal.creation();
        JSONObject channelParam =new JSONObject();
        when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);

        zhonganApplyConvert.convertorToRequest("{\"creditApplyTime\":\"2022-05-26 17:30:47\",\"apiName\":\"creditApply\",\"otherCreditInfo\":{\"companyAddrArea\":\"昌吉市\",\"contactCity\":\"昌吉回族自治州\",\"device_model\":\"WLZ-AL10\",\"contact2Relation\":\"6\",\"mp_sys_type\":\"Android\",\"companyName\":\"私营业主\",\"gps_longitude\":\"87.32478394661338\",\"contact1Relation\":\"4\",\"industry\":\"6\",\"verifySimilarity\":\"86\",\"device_no\":\"b2e257415af3033d91249bcfa8a05cfb\",\"is_root\":\"0\",\"contact1Mobile\":\"1869***50\",\"contact2Mobile\":\"1768***91\",\"device_name\":\"HWWLZ\",\"sys_version\":\"10\",\"marriage\":2,\"sim\":\"[, +8618699558850]\",\"detailedAddress\":\"绿洲路街道\",\"external_network_ip\":\"223.116.117.50\",\"contactAddress\":\"新疆维吾尔自治区昌吉回族自治州昌吉市\",\"companyAddrProvince\":\"新疆维吾尔自治区\",\"mp_manufacturer\":\"HUAWEI\",\"contact2Name\":\"王伟\",\"simulator\":\"0\",\"companyAddrCity\":\"昌吉回族自治州\",\"loanPreference\":\"1\",\"contactArea\":\"昌吉市\",\"contact1Name\":\"王雪儿\",\"contactProvince\":\"新疆维吾尔自治区\",\"filledDegree\":3,\"companyAddress\":\"新疆维吾尔自治区昌吉回族自治州昌吉市绿洲路街道\",\"gps_latitude\":\"44.01194338497358\",\"companyCityCode\":\"652301\",\"imei\":\"eeafe26481fcd789\",\"monthlyPay\":2,\"liveState\":2},\"channelNo\":\"DL-ZAXD001\",\"mobile\":\"1509***50\",\"reqNo\":\"b76f3b42-c685-4c77-9991-839b1db8b2d4\",\"certiType\":\"I\",\"certFrontImageId\":\"DL-ZAXD001/HB/idimg/20220526/front_card_202205261726500460279644\",\"ocrInfoDto\":{\"address\":\"新疆昌吉市建国东路11号和谐佳苑13栋2单元0604室\",\"birthday\":\"1996-06-11\",\"certBackImgUrl\":\"JDZAD/202205/JDZAD21089205320220526172647863\",\"certFrontImgUrl\":\"JDZAD/202205/JDZAD21089205320220526172628851\",\"certiNo\":\"6523***27\",\"gender\":\"女\",\"issuedBy\":\"昌吉市公安局\",\"name\":\"王雪\",\"nation\":\"汉\",\"validPeriodBegin\":\"2013-02-07\",\"validPeriodEnd\":\"2023-02-07\",\"certiName\":\"王雪\"},\"reqDate\":\"2022-05-26 17:30:48\",\"certBackImageId\":\"DL-ZAXD001/HB/idimg/20220526/back_card_202205261726500460279644\",\"outerCreditApplyNo\":\"HB202205261726500460435126\",\"name\":\"王雪\",\"faceReconImageId\":\"DL-ZAXD001/HB/idimg/20220526/face_picture_202205261726500460279644\",\"certiNo\":\"6523***27\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_210892053\"}");
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        DefaultResponseBody responseBody =new DefaultResponseBody();
        Map<String, Object> facts =new HashMap<>();
        CreditApplyRequest creditApplyRequest = new CreditApplyRequest();
        facts.put("creditApplyRequest",creditApplyRequest);
        HttpReqContextLocal.getArgs().put("facts",facts);

        zhonganApplyConvert.convertToDto(responseBody);
    }


    @Test
    public void convertToDto01() {
        HttpReqContextLocal.creation();
        DefaultResponseBody responseBody =new DefaultResponseBody();
        Map<String, Object> facts =new HashMap<>();
        CreditApplyRequest creditApplyRequest = new CreditApplyRequest();
        facts.put("creditApplyRequest",creditApplyRequest);
        HttpReqContextLocal.getArgs().put("facts",facts);
        responseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());
        zhonganApplyConvert.convertToDto(responseBody);
    }

    @Test
    public void exceptionConvert() {
        zhonganApplyConvert.exceptionConvert(new Exception());
    }

    @Test
    public void exceptionConvert01() {
        ZhonganApplyResponse zhonganApplyResponse=new ZhonganApplyResponse();
        zhonganApplyConvert.exceptionConvert(new TerminationException(zhonganApplyResponse));
    }
}