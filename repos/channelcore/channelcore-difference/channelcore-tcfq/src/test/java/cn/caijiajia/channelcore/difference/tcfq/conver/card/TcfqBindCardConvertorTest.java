package cn.caijiajia.channelcore.difference.tcfq.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.utils.DateUtil;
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
public class TcfqBindCardConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqBindCardConvertor tcfqBindCardConvertor;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IVcodeService vcodeService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.TCFQ.getChannel());
        when(userApplyWrapMapper,"queryByCuidAndChannel",any(),any()).thenReturn(null);
        final Vcode vcode = new Vcode();
        vcode.setCreatedAt(DateUtil.getStartOfToday());
        when(vcodeService,"getLastSeqNo",any(),any()).thenReturn(vcode);
        tcfqBindCardConvertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "   \"userId\": \"221132713426608128555511212\",\n" +
                "   \"bindNo\": \"{% mock 'guid' %}\",\n" +
                "   \"cardNo\": \"6222022005001212737\",\n" +
                "   \"bankNo\": \"ICBC\",\n" +
                "   \"userName\": \"任建政\",\n" +
                "   \"idNo\": \"420101198803182853\",\n" +
                "   \"mobile\": \"17723120027\"\n" +
                "}"));

        BindCardResponse response = new BindCardResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        tcfqBindCardConvertor.convertToDto(response);

        //公共异常处理
        tcfqBindCardConvertor.exceptionConvert(new ServiceException());
        tcfqBindCardConvertor.exceptionConvert(new BizException());

    }

}