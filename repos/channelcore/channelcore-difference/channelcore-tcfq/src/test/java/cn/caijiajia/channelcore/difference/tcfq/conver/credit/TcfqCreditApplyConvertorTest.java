package cn.caijiajia.channelcore.difference.tcfq.conver.credit;

import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqCreditApplyConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqCreditApplyConvertor convertor;
    @Mock
    private ConfigsUtil configsUtil;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.TCFQ.getChannel());
        when(configsUtil,"fetchChannelConfig",any()).thenReturn(new ChannelConfig());
        convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "\"userId\": \"221132713426608128555511212\",\n" +
                "\"applyNo\": \"A44B9C3E-7fE8-fFcD-3FAD-88638E3d144E\",\n" +
                "\"userBaseInfo\": {\n" +
                "\"mobile\": \"1835***88\",\n" +
                "\"educationEnum\": \"PRIMARY_SCHOOL\",\n" +
                "\"marriageEnum\": \"MARRIAGED\",\n" +
                "\"occupationEnum\": \"02\",\n" +
                "\"companyName\": \"中国航天集团\"\n" +
                "},\n" +
                "\"identificationInfo\": {\n" +
                "\"identificationNo\": \"4201***53\",\n" +
                "\"name\": \"任建政\",\n" +
                "\"identificationAddress\": \"江苏省宿迁市宿豫区浦东国际花园南33\",\n" +
                "\"validDate\": \"20100405-20300405\",\n" +
                "\"nation\": \"汉\",\n" +
                "\"issueGroup\": \"南京市公安局江宁分局\",\n" +
                "\"idcardFront\": \"http://dummyimage.com/125x125\",\n" +
                "\"idcardBack\": \"http://dummyimage.com/120x240\"\n" +
                "},\n" +
                "\"faceInfo\": {\n" +
                "\"facePhoto\": \"http://dummyimage.com/88x31\"\n" +
                "},\n" +
                "\"contactInfo\": {\n" +
                "\"closeName\": \"张丹\",\n" +
                "\"closeMobile\": \"1815***57\",\n" +
                "\"closeRelationship\": \"05\",\n" +
                "\"commonName\": \"张亮\",\n" +
                "\"commonMobile\": \"1817***57\",\n" +
                "\"commonRelationship\": \"06\"\n" +
                "},\n" +
                "\"locationInfo\": {\n" +
                "\"liveAddressPro\": \"江苏省\",\n" +
                "\"liveAddressCity\": \"宿迁市\",\n" +
                "\"liveAddressArea\": \"宿豫区\",\n" +
                "\"liveDetailAddress\": \"江苏省宿迁市宿豫区浦东国际花园南33\",\n" +
                "\"ip\": \"254.64.98.95\"\n" +
                "},\n" +
                "\"deviceInfo\": {\n" +
                "\"brand\": \"huawei\",\n" +
                "\"osType\": \"andrid\",\n" +
                "\"model\": \"P60\",\n" +
                "\"deviceId\": \"dwadwadw-dwadaw-dwdw-dwa-dw\"\n" +
                "},\n" +
                "\"merchantInfo\": {\n" +
                "\"merchantId\": \"1111\",\n" +
                "\"merchantName\": \"中国电竞\",\n" +
                "\"merchantAddressPro\": \"福建省\",\n" +
                "\"merchantAddressCity\": \"抚顺市\",\n" +
                "\"merchantAddressArea\": \"秀屿区\",\n" +
                "\"merchantAddressDetail\": \"江苏省宿迁市宿豫区浦东国际花园南33\",\n" +
                "\"merchantSignDate\": \"1669709548\",\n" +
                "\"merchantLevel\": \"V1\",\n" +
                "\"merchantPunishNumber\": 0,\n" +
                "\"salesManId\": \"2222\",\n" +
                "\"salesManSignDate\": \"1669709548\",\n" +
                "\"salesManLevel\": \"V9\",\n" +
                "\"salesManPostName\": \"导购\"\n" +
                "},\n" +
                "\"trackingInfo\": {\n" +
                "\"registerDate\": \"1669709548\",\n" +
                "\"firstLoginDate\": \"1669709548\",\n" +
                "\"dayaMaxLoginNum\": 10,\n" +
                "\"loginMode\": 1,\n" +
                "\"modifyPhoneNoTime\": \"1669709548\"\n" +
                "},\n" +
                "\"extendInfo\": {\n" +
                "\"lbsIsAccord\": \"Y\",\n" +
                "\"isNegative\": \"N\",\n" +
                "\"relevanceMerIdNum\": 8\n" +
                "}\n" +
                "}"));

        DefaultResponseBody response = new DefaultResponseBody();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());

    }

}