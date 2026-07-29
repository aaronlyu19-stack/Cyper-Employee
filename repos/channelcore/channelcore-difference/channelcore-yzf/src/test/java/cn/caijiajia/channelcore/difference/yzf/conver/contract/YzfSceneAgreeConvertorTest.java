package cn.caijiajia.channelcore.difference.yzf.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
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
 * @date 2024/9/26 11:08
 */
public class YzfSceneAgreeConvertorTest {

    @InjectMocks
    private YzfSceneAgreeConvertor yzfSceneAgreeConvertor;

    @Mock
    private IUserService userService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
        Mockito.when(userService.queryByCuidAndChannel(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"channel\":\"DXM\",\"createdAt\":1691147315000,\"cuid\":\"123456654214\",\"defaultLendCard\":\"6222023605477761762\",\"defaultRepayCard\":\"6222023605477761762\",\"id\":6174,\"md5\":\"37fee7c2aed561f22b659a82f47504a6\",\"mobile\":\"13004711513\",\"name\":\"萧翔\",\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\",\"updatedAt\":1701756666000}";
                    return JSON.parseObject(result, UserInfo.class);
                });

        yzfSceneAgreeConvertor.convertorToRequest("{\"amount\":300000,\"requestNo\":\"172725053659431847134\",\"stage\":12,\"userId\":\"tcjr202307181538\",\"applyNo\":\"TC0000202307181605001\",\"scenes\":[\"CREDIT_APPLY\"]}");
    }

    @Test
    public void convertToDto() {
        String resp = "{\"sceneAgreementDtos\":[{\"sceneAgreement\":{\"agreementList\":[{\"code\":\"API-HBDZQMSQWTS\",\"contractId\":\"v2_4164\",\"forcePopup\":0,\"ids\":\"v2_4164-CREDIT_APPLY\",\"title\":\"API-还呗电子签名授权委托书\",\"url\":\"null/channelcore/contract/TCJR/v2/content?uid=c054f7e4-0be3-401c-9d68-2b87f31a00af&contractType=CREDIT_APPLY&r_c=api&id=4164&userId=tcjr202307181538\"},{\"code\":\"API-HBYHGRXXBHZC\",\"contractId\":\"v2_3791\",\"forcePopup\":0,\"ids\":\"v2_3791-CREDIT_APPLY\",\"title\":\"API-还呗用户个人信息保护政策\",\"url\":\"null/channelcore/contract/TCJR/v2/content?uid=c054f7e4-0be3-401c-9d68-2b87f31a00af&contractType=CREDIT_APPLY&r_c=api&id=3791&userId=tcjr202307181538\"},{\"code\":\"API-HBYHZCFWXY\",\"contractId\":\"v2_3790\",\"forcePopup\":0,\"ids\":\"v2_3790-CREDIT_APPLY\",\"title\":\"API-还呗用户注册服务协议\",\"url\":\"null/channelcore/contract/TCJR/v2/content?uid=c054f7e4-0be3-401c-9d68-2b87f31a00af&contractType=CREDIT_APPLY&r_c=api&id=3790&userId=tcjr202307181538\"},{\"code\":\"API-HBZXJGRXXSYSQS\",\"contractId\":\"v2_4165\",\"forcePopup\":0,\"ids\":\"v2_4165-CREDIT_APPLY\",\"title\":\"数禾科技-征信及个人信息使用授权书\",\"url\":\"null/channelcore/contract/TCJR/v2/content?uid=c054f7e4-0be3-401c-9d68-2b87f31a00af&contractType=CREDIT_APPLY&r_c=api&id=4165&userId=tcjr202307181538\"},{\"code\":\"API_FZXD_GRZX\",\"contractId\":\"v2_6179\",\"forcePopup\":0,\"ids\":\"v2_6179-CREDIT_APPLY\",\"title\":\"分众小贷-个人征信业务授权书\",\"url\":\"null/channelcore/contract/TCJR/v2/content?uid=c054f7e4-0be3-401c-9d68-2b87f31a00af&contractType=CREDIT_APPLY&r_c=api&id=6179&userId=tcjr202307181538\"},{\"code\":\"shuhe_cnh\",\"contractId\":\"v2_3832\",\"forcePopup\":0,\"ids\":\"v2_3832-CREDIT_APPLY\",\"title\":\"数禾科技-承诺函\",\"url\":\"null/channelcore/contract/TCJR/v2/content?uid=c054f7e4-0be3-401c-9d68-2b87f31a00af&contractType=CREDIT_APPLY&r_c=api&id=3832&userId=tcjr202307181538\"}],\"isDefaultSelect\":0,\"isShowSelect\":0,\"scene\":\"CREDIT_APPLY\"}}]}";
        yzfSceneAgreeConvertor.convertToDto(JSON.parseObject(resp, SceneAgreeResponse.class));
    }
}