package cn.caijiajia.channelcore.openapi.filedhandle.htjr;

import cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.contract.SceneAgreeHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/8/7 13:42
 */
public class HtjrLendFieldHandleServiceImplTest {

    @InjectMocks
    private HtjrLendFieldHandleServiceImpl htjrLendFieldHandleService;

    @Mock
    private IUserService userService;

    @Mock
    private SceneAgreeHandlerService sceneAgreeHandlerService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);

        Mockito.when(userService.queryByCuidAndChannel(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserInfo userInfo = new UserInfo();
                    return userInfo;
                });

        Mockito.when(sceneAgreeHandlerService.handle(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String str = "{\"sceneAgreementDtos\":[{\"sceneAgreement\":{\"agreementList\":[{\"code\":\"HGCJ_TEST0703\",\"forcePopup\":0,\"title\":\"回灌场景是失败需回灌\",\"url\":\"https://c.sit.lattebank.com/channelcore/sign/HTJR/content?bucketName=lattebank-contract-sit&filePath=esign/HGCJ_TEST0703/AS202408071000006_1723004102364.pdf\"},{\"code\":\"htyh_cns\",\"forcePopup\":0,\"title\":\"华通银行承诺书\",\"url\":\"https://c.sit.lattebank.com/channelcore/sign/HTJR/content?bucketName=lattebank-contract-sit&filePath=esign/htyh_cns/AS202408071000006_1723010162312.pdf\"},{\"code\":\"htyh_gezxsqs\",\"forcePopup\":0,\"title\":\"华通银行个人征信授权书\",\"url\":\"https://c.sit.lattebank.com/channelcore/sign/HTJR/content?bucketName=lattebank-contract-sit&filePath=esign/htyh_gezxsqs/AS202408071000006_1723010161316.pdf\"},{\"code\":\"htyh_grwtdbht\",\"forcePopup\":0,\"title\":\"华通银行个人委托担保合同\",\"url\":\"https://c.sit.lattebank.com/channelcore/sign/HTJR/content?bucketName=lattebank-contract-sit&filePath=esign/htyh_grwtdbht/AS202408071000006_1723010163166.pdf\"},{\"code\":\"htyh_grxfdkht\",\"forcePopup\":0,\"title\":\"华通银行个人消费贷款合同\",\"url\":\"https://c.sit.lattebank.com/channelcore/sign/HTJR/content?bucketName=lattebank-contract-sit&filePath=esign/htyh_grxfdkht/AS202408071000006_1723010161852.pdf\"},{\"code\":\"htyh_grxxcxsysqs\",\"forcePopup\":0,\"title\":\"华通银行个人信息查询使用授权书\",\"url\":\"https://c.sit.lattebank.com/channelcore/sign/HTJR/content?bucketName=lattebank-contract-sit&filePath=esign/htyh_grxxcxsysqs/AS202408071000006_1723010161464.pdf\"},{\"code\":\"htyh_shfwxy\",\"forcePopup\":0,\"title\":\"华通银行数禾服务协议\",\"url\":\"https://c.sit.lattebank.com/channelcore/sign/HTJR/content?bucketName=lattebank-contract-sit&filePath=esign/htyh_shfwxy/AS202408071000006_1723010163669.pdf\"}],\"isDefaultSelect\":0,\"isShowSelect\":0,\"scene\":\"LOAN_STEP\"}}]}";
                    return JSON.parseObject(str,SceneAgreeResponse.class);
                });
    }

    @Test
    public void getContractInfo() {

        LendFieldHandleVo lendFieldHandleVo = new LendFieldHandleVo();
        lendFieldHandleVo.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendFieldHandleVo.setOutOrderNo("1111");
        lendFieldHandleVo.setUserId("1111");
        htjrLendFieldHandleService.getContractInfo(lendFieldHandleVo);

        lendFieldHandleVo.setLoanStatus(null);
        htjrLendFieldHandleService.getContractInfo(lendFieldHandleVo);

    }
}