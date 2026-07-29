package cn.caijiajia.channelcore.difference.bairong.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.contract.BaiRongSignRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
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
 * @date 2023/12/13 11:40
 */
public class BairongSceneAgreeConvertTest {

    @InjectMocks
    private BairongSceneAgreeConvert bairongSceneAgreeConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {

        // Mock user apply
        UserApply userApply = new UserApply();
        userApply.setCuid("user_cuid");
        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApply);

        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                   return new LendOrder();
                });

        BaiRongSignRequest baiRongSignRequest = new BaiRongSignRequest();
        baiRongSignRequest.setOptType("4");

        // Execute the function to be tested
        Request result = bairongSceneAgreeConvert.convertorToRequest(JSON.toJSONString(baiRongSignRequest));

    }

    @Test
    public void convertToDto() {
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

        // Execute the function to be tested
        Response response = bairongSceneAgreeConvert.convertToDto(sceneAgreeResponse);


    }

    @Test
    public void exceptionConvert() {
    }
}