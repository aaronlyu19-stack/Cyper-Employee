package cn.caijiajia.channelcore.test.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.difference.liantong.conver.credit.LiantongCreditApplyConvert;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongInDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class LiantongCreditApplyConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private LiantongCreditApplyConvert liantongCreditApplyConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(LiantongInDTO.builder().build());
        HttpReqContextLocal.getArgs().put("facts",new JSONObject());
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject());
        liantongCreditApplyConvert.convertorToRequest(JSONObject.parseObject("{\"otherCreditInfo\":{\"userInfo\":{\"custAddress\":\"440000-441300-441303\",\"custAddressCN\":\"广东省-佛山市-惠阳区\",\"custAddressDetails\":\"永湖镇老围下村和兴美家具\",\"custAge\":\"41\",\"custCertNo\":\"4228***52\",\"custEducation\":\"04\",\"custGender\":\"M\",\"custMarital\":\"20\",\"custMobile\":\"1869***61\",\"custName\":\"李发斌\"},\"person\":[{\"person_mobile\":\"1887***89\",\"person_name\":\"熊丰菊\",\"person_relation\":\"00\"},{\"person_mobile\":\"1371***17\",\"person_name\":\"毛逊东\",\"person_relation\":\"05\"}],\"company\":{\"companyAddress\":\"良教村第一工业区021号\",\"companyArea\":\"440000-440600-440606\",\"companyAreaCN\":\"广东省-佛山市-顺德区\",\"companyName\":\"摩代家具有限公司\",\"companyTel\":\"075781658018\",\"custProfession\":\"Y\",\"department\":\"生产部\",\"job\":\"总监\",\"jobAge\":\"2\"},\"deviceInfo\":{\"androidId\":\"\",\"appChannel\":\"2\",\"deviceversion\":\"10\",\"idfa\":\"\",\"idfv\":\"\",\"imei\":\"51b4b92a71c847818daad20953587505\",\"ip\":\"2408:8456:9420:6a10:1:1:efa6:2a96\",\"latitude\":\"\",\"locationSytesmType\":\"gcj02\",\"longitude\":\"\",\"mac\":\"\",\"manufacturers\":\"vivo\",\"meid\":\"\",\"mobileType\":\"V2031A\",\"networkType\":\"\",\"systemType\":\"android\",\"uuid\":\"\"},\"ocr\":{\"certBackImage\":\"08f99b33-c155-431d-84a8-c1174bfc9803\",\"certFrontImage\":\"4a7dfccb-1233-4968-877b-81c7b44584a9\",\"ocrAddress\":\"湖北省宣恩县珠山镇民族路64号一栋一单元302室\",\"ocrCertNo\":\"4228***52\",\"ocrGender\":\"M\",\"ocrIssuedBy\":\"宣恩县公安局\",\"ocrName\":\"李发斌\",\"ocrNation\":\"土家\",\"ocrValidDate\":\"20170615-20370615\"}},\"faceReconImage\":\"dfb1a819-9ca5-4bd1-af73-e760288da713\",\"channel\":\"SSYPBQ019505\",\"hzfUserNo\":\"\",\"type\":\"0\",\"certNo\":\"4228***52\",\"faceReconNo\":\"101\",\"creditNo\":\"2022051075071213\"}"));

        liantongCreditApplyConvert.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        liantongCreditApplyConvert.exceptionConvert(new ServiceException());
        liantongCreditApplyConvert.exceptionConvert(new BizException());
        liantongCreditApplyConvert.exceptionConvert(new TerminationException(LiantongOutDTO.builder()
                .code(RespLiantongSysCode.FAIL.getCode())
                .msg("error")
                .build()));

    }


}
