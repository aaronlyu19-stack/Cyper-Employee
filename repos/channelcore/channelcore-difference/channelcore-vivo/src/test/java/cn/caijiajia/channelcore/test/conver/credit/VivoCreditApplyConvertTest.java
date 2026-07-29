package cn.caijiajia.channelcore.test.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.difference.vivo.conver.credit.VivoCreditApplyConvert;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoOutDTO;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class VivoCreditApplyConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private VivoCreditApplyConvert vivoCreditApplyConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject());
        vivoCreditApplyConvert.convertorToRequest(JSONObject.parseObject("{\"userInfo\":{\"authority\":\"衡东县公安局\",\"bankMobile\":\"15822325633\",\"certType\":\"I\",\"companyAddress\":{},\"contactMobile\":\"15822325633\",\"contactName\":\"谭玉娥\",\"contactRelationship\":\"01\",\"dateOfBirth\":\"19810923\",\"degree\":\"05\",\"dwellingPlace\":{\"city\":\"未知市\",\"detailedAddress\":\"城关镇丽都东路71号15栋1单元702室\",\"district\":\"衡东县\",\"province\":\"湖南省\"},\"idNo\":\"2355665255552366\",\"industryType\":\"15\",\"nation\":\"汉\",\"nationality\":\"15601\",\"nativePlace\":{\"city\":\"衡东县\",\"district\":\"衡阳市\",\"province\":\"湖南省\"},\"openId\":\"1001003238152165955338248\",\"taxInfo\":\"01\",\"userName\":\"曾逾辉\",\"userSex\":\"F\",\"validThrough\":\"20360722\",\"validThroughStart\":\"20160722\"},\"creditRefNo\":\"5965031706124288\",\"openId\":\"1001003238152165955338248\",\"businessTime\":\"20220322 173840\",\"extendInfo\":{\"contactMobile\":\"15822325633\",\"emergencyContactName\":\"曾逾华\",\"contactName\":\"谭玉娥\",\"hive_imei_abnormal_score\":2,\"degree\":\"05\",\"contactRelationship\":\"01\",\"hive_imei_stability_score\":2,\"deviceId\":\"52b74cecc8da4d1af2315ec81c8595a7\",\"marryStatus\":\"03\",\"emergencyContactPhone\":\"13356256586\",\"industryType\":\"15\",\"phone\":\"VIVO\",\"emergencyRelationship\":\"1\",\"faceConfidence\":95.4305,\"hive_openid_abnormal_score\":2,\"homeAddress\":{\"city\":\"衡阳市\",\"detailedAddress\":\"城关镇丽都东路71号15栋1单元702室\",\"district\":\"衡东县\",\"province\":\"湖南省\"},\"hive_openid_stability_score\":2,\"flowType\":\"2\",\"hive_imei_vblue_score_map\":{\"V1\":\"A\",\"V4\":\"B\"}}}"));

        vivoCreditApplyConvert.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        vivoCreditApplyConvert.exceptionConvert(new ServiceException());
        vivoCreditApplyConvert.exceptionConvert(new BizException());
        vivoCreditApplyConvert.exceptionConvert(new TerminationException(VivoOutDTO.builder()
                .respCode(RespVivoSysCode.ERROR_400.getCode())
                .errorMsg("error").respDateTime(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .encryptType("AES")
                .build()));

    }


}
