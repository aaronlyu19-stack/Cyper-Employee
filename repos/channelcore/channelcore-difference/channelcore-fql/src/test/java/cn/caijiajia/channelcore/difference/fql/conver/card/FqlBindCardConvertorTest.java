package cn.caijiajia.channelcore.difference.fql.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlBindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.impl.VcodeServiceImpl;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 18:42
 */
public class FqlBindCardConvertorTest {

    @InjectMocks
    private FqlBindCardConvertor fqlBindCardConvertor;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private VcodeServiceImpl vcodeService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    UserApply userApply = new UserApply();
                    return userApply;
                });

        Mockito.when(vcodeService.getLastSeqNo(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> null);

    }

    @Test
    public void convertorToRequest() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");

        // 构造测试数据
        FqlBindCardRequest fqlBindCardRequest = FqlBindCardRequest.builder().build();
        fqlBindCardRequest.setOpenId("11111");
        fqlBindCardRequest.setCreditId("11111");
        fqlBindCardRequest.setName("张三");
        fqlBindCardRequest.setMobile("1311111111111");
        fqlBindCardRequest.setCardNo("16666666666");
        fqlBindCardRequest.setBankCode("icbc");

        // 调用被测试方法
        BindCardRequest request = (BindCardRequest) fqlBindCardConvertor.convertorToRequest(JSON.toJSONString(fqlBindCardRequest));

        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
    }
}