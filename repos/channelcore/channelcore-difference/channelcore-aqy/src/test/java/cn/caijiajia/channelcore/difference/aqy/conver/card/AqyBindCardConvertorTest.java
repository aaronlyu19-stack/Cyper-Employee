package cn.caijiajia.channelcore.difference.aqy.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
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
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 * 绑卡请求参数转换
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
@Ignore
public class AqyBindCardConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private AqyBindCardConvertor aqyBindCardConvertor;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IVcodeService vcodeService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.AQY.getChannel());
        when(userApplyWrapMapper,"getUserApplyPassByCuid",any(),any()).thenReturn(new UserApply());
        final Vcode vcode = new Vcode();
        vcode.setCreatedAt(DateUtil.getStartOfToday());
        when(vcodeService,"getLastSeqNo",any(),any()).thenReturn(vcode);
        aqyBindCardConvertor.convertorToRequest(JSONObject.parseObject("{\n" +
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
        aqyBindCardConvertor.convertToDto(response);

        //公共异常处理
        aqyBindCardConvertor.exceptionConvert(new ServiceException());
        aqyBindCardConvertor.exceptionConvert(new BizException());

    }

}