package cn.caijiajia.channelcore.difference.skzx.conver.access;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;


/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxAccessConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxAccessConvertor skzxAccessConvertor;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.SKZX.getChannel());
        skzxAccessConvertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "    \"mode\": \"I_M\",\n" +
                "    \"md5\": \"2d7e068940388ea4fe008bd576070d9a_3cd9a889e729a769538f9983c22f6148\"\n" +
                "}"));

        skzxAccessConvertor.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        skzxAccessConvertor.exceptionConvert(new ServiceException());
        skzxAccessConvertor.exceptionConvert(new BizException());

    }
}