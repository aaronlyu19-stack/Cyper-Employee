package cn.caijiajia.channelcore.test.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.difference.yzf.conver.credit.YzfCreditApplyConvert;
import cn.caijiajia.channelcore.difference.yzf.service.YzfUserImageService;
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
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class YzfCreditApplyConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private YzfCreditApplyConvert yzfCreditApplyConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private YzfUserImageService yzfUserImageService;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject());
        yzfCreditApplyConvert.convertorToRequest(JSONObject.parseObject("{\"applyNo\":\"22051116302234888779\",\"contactInfo\":{\"closeMobile\":\"18800212145\",\"closeName\":\"周强权\",\"closeRelationship\":\"02\",\"commonMobile\":\"18253245537\",\"commonName\":\"嵇陪\",\"commonRelationship\":\"01\"},\"deviceInfo\":{\"androidId\":\"\",\"brand\":\"HUAWEI\",\"deviceId\":\"8ef5b423b94d0271\",\"idfaUuid\":\"\",\"imei\":\"\",\"model\":\"PEHM00\",\"networkStatus\":\"4g\",\"osType\":\"Android\"},\"faceInfo\":{\"facePhoto\":\"group11/M00/BB/9B/rBww6mJ7dBqAQDnNAAAprQAmvrY8840043\",\"identifyScore\":73},\"identificationInfo\":{\"idcardBack\":\"group11/M00/BB/9B/rBww6mJ7dBqACMCGAALF_XTIiGk6490619\",\"idcardFront\":\"group11/M00/BB/9A/rBww6mJ7dBmAH7yqAALYwl5oi6M9975482\",\"identificationAddress\":\"江苏省涟水县涟城镇涟洲路新涟中花园小区5幢一单元102室\",\"identificationNo\":\"342901199209092133\",\"issueGroup\":\"涟水县公安局\",\"name\":\"周强权\",\"nation\":\"汉\",\"validDate\":\"2014.07.07-2034.07.07\"},\"locationInfo\":{\"ip\":\"101.82.145.168\",\"liveArea\":\"涟水县\",\"liveCity\":\"淮安市\",\"liveDetailAddress\":\"江苏省淮安市涟水县江苏省涟水县涟城镇新涟中花园\",\"liveProvince\":\"江苏省\"},\"userBaseInfo\":{\"companyName\":\"涟水县高沟镇陈超建筑材料经营部\",\"educationEnum\":\"SENIOR_SCHOOL\",\"marriageEnum\":\"MARRIAGED\",\"mobile\":\"18000122116\",\"occupation\":\"03\"},\"userId\":\"7d7a26b781678ad78ca3e5d0ac071f6a\"}"));

        yzfCreditApplyConvert.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        yzfCreditApplyConvert.exceptionConvert(new ServiceException());
        yzfCreditApplyConvert.exceptionConvert(new BizException());

    }


}
