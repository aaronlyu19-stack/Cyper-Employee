package cn.caijiajia.channelcore.difference.skzx.conver.credit;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditLinkResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

import static org.junit.Assert.*;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxQueryCreditLinkConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxQueryCreditLinkConvertor convertor;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.SKZX.getChannel());
        convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "\t\"userId\":\"dwjkkkdwoakodwakoow1\",\n" +
                "\t\"productCode\":\"nnnn\",\n" +
                "\t\"creditApplyNo\":\"{% mock 'guid' %}\",\n" +
                "\t\"mobileMask\":\"{% mock 'phone' %}\",\n" +
                "\t\"nameMask\":\"{% mock 'cname' %}\",\n" +
                "\t\"idCardNoMask\":\"{% mock 'id' %}\",\n" +
                "\t\"method\":\"queryCreditLink\"\n" +
                "}"));

        SkzxQueryCreditLinkResponse response = new SkzxQueryCreditLinkResponse();
        response.setStatus(RespChannelCoreCode.STATUS_S.getCode());
        convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());

    }
}