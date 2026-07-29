package cn.caijiajia.channelcore.difference.skzx.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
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

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxSignCardConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxSignCardConvertor convertor;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IVcodeService vcodeService;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.SKZX.getChannel());
        when(userApplyWrapMapper, "getUserApplyPassByCuid", any(), any()).thenReturn(new UserApply());
        when(bindCardWrapMapper, "getCardBySerial", any(), any(), any()).thenReturn(new BindCard());
        final Vcode vcode = new Vcode();
        vcode.setCreatedAt(DateUtil.getStartOfToday());
        vcode.setSeqNo("PAYMENT_9fa2474b-ded3-41a7-9300-85151c6fb0aa");
        when(vcodeService, "getLastSeqNo", any(), any()).thenReturn(vcode);
        convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "    \"userId\": \"12cdw1xsds1111\",\n" +
                "    \"certificationApplyNo\": \"71EBC89D-48f1-ba1F-d5E2-F8D7e2bb4cac\",\n" +
                "    \"cdKey\": \"PAYMENT_9fa2474b-ded3-41a7-9300-85151c6fb0aa\",\n" +
                "    \"verificationCode\": \"123456\",\n" +
                "    \"method\":\"verifyCode\"\n" +
                "}"));

        DefaultResponseBody response = new DefaultResponseBody();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());

    }
}