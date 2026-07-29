package cn.caijiajia.channelcore.difference.fql.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlSignCardRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.impl.VcodeServiceImpl;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 18:56
 */
public class FqlSignCardConvertorTest {
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Mock
    private VcodeServiceImpl vcodeService;

    @InjectMocks
    private FqlSignCardConvertor fqlSignCardConvertor;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.FQL.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.FQL.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.FQL.getChannel());
    }

    @Test
    public void convertorToRequest() {

        // 模拟getUserApplyPassByCuid方法
        UserApply userApply = new UserApply();
        userApply.setCuid("openId");
        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString())).thenReturn(userApply);

        // 模拟getCardBySerial方法
        BindCard bindCard = new BindCard();
        bindCard.setSerial("serial");
        bindCard.setBankCardNo("cardNo");
        Mockito.when(bindCardWrapMapper.getCardBySerial(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(bindCard);

        // 模拟getLastSeqNo方法
        Vcode vcode = new Vcode();
        vcode.setSeqNo("seqNo");
        Mockito.when(vcodeService.getLastSeqNo(Mockito.anyString(), Mockito.anyString())).thenReturn(vcode);

        FqlSignCardRequest fqlSignCardRequest = new FqlSignCardRequest();
        fqlSignCardRequest.setOpenId(String.valueOf(1111));
        fqlSignCardRequest.setCreditId("11111");
        fqlSignCardRequest.setName("哈哈哈哈");
        fqlSignCardRequest.setCardNo("32222222");
        fqlSignCardRequest.setValidCode("123456");
        fqlSignCardRequest.setToken("111111111111");

        // 调用被测试方法
        Request result = fqlSignCardConvertor.convertorToRequest(JSON.toJSONString(fqlSignCardRequest));

    }

    @Test
    public void convertToDto() {
    }
}