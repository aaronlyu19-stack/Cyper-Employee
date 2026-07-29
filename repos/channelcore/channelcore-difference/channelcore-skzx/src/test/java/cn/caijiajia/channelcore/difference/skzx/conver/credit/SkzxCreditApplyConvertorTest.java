package cn.caijiajia.channelcore.difference.skzx.conver.credit;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.config.SkzxAreaConfig;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxCreditImageSaveService;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxQficoService;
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
import org.mockito.Mockito;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxCreditApplyConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxCreditApplyConvertor convertor;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private SkzxAreaConfig skzxAreaConfig;
    @Mock
    private SkzxCreditImageSaveService creditImageSaveService;
    @Mock
    private SkzxQficoService qficoService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.SKZX.getChannel());
        Mockito.when(configsUtil.fetchChannelConfig(Mockito.anyString(),Mockito.anyString(),Mockito.any())).thenReturn(new ChannelConfig());
        Mockito.when(qficoService.qficoCreditApply(Mockito.anyString(), Mockito.anyString(), Mockito.any())).thenReturn(null);
        convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "\t\"userId\": \"12cdw1xsds1111\",\n" +
                "\t\"creditApplyNo\": \"C280E9F3-D1B7-7A81-c4b3-c8A85114C8ED5\",\n" +
                "\t\"applyTime\": \"20221223155101\",\n" +
                "\t\"agreementTime\": \"20221223155101\",\n" +
                "\t\"productCode\": \"huanbei\",\n" +
                "\t\"userInfo\": {\n" +
                "\t\t\"mobile\": \"18266768899\",\n" +
                "\t\t\"name\": \"孔晨涛\",\n" +
                "\t\t\"idCardNo\": \"420101198202124623\",\n" +
                "\t\t\"marriage\": \"10\",\n" +
                "\t\t\"monthlyIncome\": \"2\",\n" +
                "\t\t\"education\": \"60\",\n" +
                "\t\t\"province\": \"650000\",\n" +
                "\t\t\"city\": \"659000\",\n" +
                "\t\t\"district\": \"659010\",\n" +
                "\t\t\"addrDetail\": \"新疆维吾尔自治区阿勒泰地区胡杨河市\",\n" +
                "\t\t\"workAddr\": \"新疆维吾尔自治区阿勒泰地区胡杨河市1111\"\n" +
                "\t},\n" +
                "\t\"idCardOcrInfo\": {\n" +
                "\t\t\"positive\": \"j/8b//G5IIVkUEcRbTAAAAAElFTkSuQmCC\",\n" +
                "\t\t\"negative\": \"UVORK5CYII=\"\n" +
                "\t},\n" +
                "\t\"faceInfo\": {\n" +
                "\t\t\"assayTime\": \"20221223155101\",\n" +
                "\t\t\"assayType\": \"FACEAA\",\n" +
                "\t\t\"best\": \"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\"\n" +
                "\t},\n" +
                "\t\"linkmanInfo\": {\n" +
                "\t\t\"relationshipA\": \"20\",\n" +
                "\t\t\"nameA\": \"孔晨\",\n" +
                "\t\t\"phoneA\": \"18266768891\",\n" +
                "\t\t\"relationshipB\": \"70\",\n" +
                "\t\t\"nameB\": \"孔涛\",\n" +
                "\t\t\"phoneB\": \"18266768892\"\n" +
                "\t},\n" +
                "\t\"bankCardInfo\": {\n" +
                "\t\t\"bankCode\": \"0005\",\n" +
                "\t\t\"idCardNo\": \"420101198202124623\",\n" +
                "\t\t\"userMobile\": \"18266768899\",\n" +
                "\t\t\"userName\": \"孔晨涛\",\n" +
                "\t\t\"bankCardNo\": \"327838290392033232323\"\n" +
                "\t},\n" +
                "\t\"geoInfo\": {\n" +
                "\t\t\"latitude\": \"17.0914633\",\n" +
                "\t\t\"longitude\": \"21.150069\"\n" +
                "\t},\n" +
                "\t\"method\": \"applyCredit\"\n" +
                "}"));

        DefaultResponseBody response = new DefaultResponseBody();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());

    }
}