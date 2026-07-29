package cn.caijiajia.channelcore.difference.tckj.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.contract.TckjContractUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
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
 * @date 2023/12/7 15:35
 */
public class TckjContractUrlConvertorTest {

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @InjectMocks
    private TckjContractUrlConvertor tckjContractUrlConvertor;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.TCKJ.getChannel());

    }

    @Test
    public void convertorToRequest() {
        // Arrange

        TckjContractUrlRequest contractUrlRequest = new TckjContractUrlRequest();
        contractUrlRequest.setOpenId("testOpenId");
        contractUrlRequest.setContractType(1);
        contractUrlRequest.setRealName("1111");
        contractUrlRequest.setIdCard("1111");
        contractUrlRequest.setOpenId("1111");

        UserApply ua = new UserApply();
        ua.setCuid("testCuid");
        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuidNoStatus(Mockito.anyString(), Mockito.anyString())).thenReturn(ua);

        // Act
        Request result = tckjContractUrlConvertor.convertorToRequest(JSON.toJSONString(contractUrlRequest));


    }

    @Test
    public void convertToDto() {
        TckjContractUrlConvertor convertor = new TckjContractUrlConvertor();

        ContractUrlResponse contractUrlResponse = new ContractUrlResponse();
        contractUrlResponse.setTitle("Test Contract");
        contractUrlResponse.setContractUrl("https://example.com");

        Response response = convertor.convertToDto(contractUrlResponse);

    }
}