package cn.caijiajia.channelcore.difference.tckj.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.contract.TckjSceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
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
public class TckjSceneAgreeConvertorTest {

    @Mock
    private UserServiceImpl userService;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @InjectMocks
    private TckjSceneAgreeConvertor tckjSceneAgreeConvertor;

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
        TckjSceneAgreeRequest tckjSceneAgreeRequest = new TckjSceneAgreeRequest();
        tckjSceneAgreeRequest.setContractType(1);
        tckjSceneAgreeRequest.setOpenId("OPEN_ID");
        tckjSceneAgreeRequest.setOrderId(123L);
        tckjSceneAgreeRequest.setRealName("11111");
        tckjSceneAgreeRequest.setIdCard("12333333");

        String userId = "USER_ID";
        UserInfo userInfo = new UserInfo();
        userInfo.setCuid(userId);
        Mockito.when(userService.queryByCuidAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(userInfo);
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("ORDER_NO");
        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(lendOrder);

        // Act
        Request result = tckjSceneAgreeConvertor.convertorToRequest(JSON.toJSONString(tckjSceneAgreeRequest));

    }

    @Test
    public void convertToDto() {

        // Create a mock SceneAgreeResponse object
        SceneAgreeResponse sceneAgreeResponse = new SceneAgreeResponse();

        sceneAgreeResponse.setSceneAgreementDtos(Lists.newArrayList());

        // Add some SceneAgreementDto objects to the sceneAgreementDtos list
        SceneAgreeResponse.SceneAgreementDto sceneAgreementDto1 = new SceneAgreeResponse.SceneAgreementDto();
        SceneAgreeResponse.SceneAgreementDto sceneAgreementDto2 = new SceneAgreeResponse.SceneAgreementDto();
        sceneAgreeResponse.getSceneAgreementDtos().add(sceneAgreementDto1);
        sceneAgreeResponse.getSceneAgreementDtos().add(sceneAgreementDto2);

        // Set some properties for the sceneAgreementDto1 object
        SceneAgreeResponse.SceneAgreement sceneAgreement1 = new SceneAgreeResponse.SceneAgreement();
        sceneAgreement1.setAgreementList(Lists.newArrayList());
        sceneAgreement1.setIsDefaultSelect(1);
        SceneAgreeResponse.ContractDto contractDto1 = new SceneAgreeResponse.ContractDto();
        contractDto1.setTitle("Contract 1");
        contractDto1.setUrl("http://example.com/contract1");
        contractDto1.setForcePopup(1);
        sceneAgreement1.getAgreementList().add(contractDto1);

        // Set some properties for the sceneAgreementDto2 object
        SceneAgreeResponse.SceneAgreement sceneAgreement2 = new SceneAgreeResponse.SceneAgreement();
        sceneAgreement2.setAgreementList(Lists.newArrayList());
        sceneAgreement2.setIsDefaultSelect(0);
        SceneAgreeResponse.ContractDto contractDto2 = new SceneAgreeResponse.ContractDto();
        contractDto2.setTitle("Contract 2");
        contractDto2.setUrl("http://example.com/contract2");
        contractDto2.setForcePopup(0);
        sceneAgreement2.getAgreementList().add(contractDto2);

        sceneAgreementDto2.setSceneAgreement(new SceneAgreeResponse.SceneAgreement());
        sceneAgreementDto2.getSceneAgreement().setIsDefaultSelect(0);
        sceneAgreementDto2.getSceneAgreement().setAgreementList(Lists.newArrayList());
        sceneAgreementDto2.getSceneAgreement().getAgreementList().add(contractDto2);

        // Set the sceneAgreementDto objects in the sceneAgreeResponse object
        sceneAgreeResponse.setSceneAgreementDtos(Lists.newArrayList(sceneAgreementDto1, sceneAgreementDto2));

        // Call the convertToDto method with the mock objects
        Response response = tckjSceneAgreeConvertor.convertToDto(sceneAgreeResponse);

    }
}