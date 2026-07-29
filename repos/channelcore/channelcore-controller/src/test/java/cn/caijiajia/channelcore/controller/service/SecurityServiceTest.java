package cn.caijiajia.channelcore.controller.service;

import cn.caijiajia.channelcore.components.common.EncryptDecryptService;
import cn.caijiajia.channelcore.components.common.SecurityService;
import cn.caijiajia.channelcore.components.common.ServiceFetchCommon;
import cn.caijiajia.channelcore.components.common.encrypt.AesEncryptService;
import cn.caijiajia.channelcore.components.common.encrypt.IEncryptService;
import cn.caijiajia.channelcore.components.common.sign.ISignService;
import cn.caijiajia.channelcore.components.common.sign.Md5SignService;
import cn.caijiajia.channelcore.controller.BaseTestMock;
import cn.caijiajia.channelcore.repository.entity.EncryptDecryptConfig;
import cn.caijiajia.channelcore.repository.settlerule.EncryptDecryptConfigRepo;
import cn.caijiajia.channelcore.req.ChannelRequest;
import cn.caijiajia.channelcore.req.QueryCreditResultReq;
import cn.caijiajia.channelcore.resp.ChannelResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/10/18 15:26
 */
public class SecurityServiceTest extends BaseTestMock {
    @InjectMocks
    private SecurityService securityService;

    @Spy
    private EncryptDecryptService encryptDecryptService;

    @Spy
    private ServiceFetchCommon serviceFetchCommon;

    @Spy
    private Md5SignService md5SignService;
    @Spy
    private AesEncryptService aesEncryptService;
    @Mock
    private EncryptDecryptConfigRepo encryptDecryptConfigRepo;


    public static final String PATH = "encrypt";

    @Before
    public void setUp() {
        EncryptDecryptConfig encryptDecryptConfigRequest = loadTestObj(PATH, "encripty.json", EncryptDecryptConfig.class);
        EncryptDecryptConfig encryptDecryptConfigResponse = loadTestObj(PATH, "encripty_res.json", EncryptDecryptConfig.class);

        MockitoAnnotations.initMocks(this);
        List<ISignService> signServiceList = Lists.newArrayList();
        signServiceList.add(md5SignService);

        List<IEncryptService> encryptServiceList = Lists.newArrayList();
        encryptServiceList.add(aesEncryptService);
        ReflectionTestUtils.setField(serviceFetchCommon, "signServiceList", signServiceList);
        ReflectionTestUtils.setField(serviceFetchCommon, "encryptServiceList", encryptServiceList);
        ReflectionTestUtils.setField(securityService, "encryptDecryptService", encryptDecryptService);
        ReflectionTestUtils.setField(encryptDecryptService, "serviceFetchCommon", serviceFetchCommon);
        ReflectionTestUtils.setField(encryptDecryptService, "encryptDecryptConfigRepo", encryptDecryptConfigRepo);
        when(encryptDecryptConfigRepo.queryByChannelAndType(Mockito.anyString(), Mockito.anyString())).thenReturn(encryptDecryptConfigRequest);
        when(encryptDecryptConfigRepo.queryByChannelAndType(Mockito.anyString(), Mockito.anyString())).thenReturn(encryptDecryptConfigResponse);

    }

    @Test
    public void standardErrorMsgTest() {
        ChannelResp channelResp = loadTestObj(PATH, "apply_result.json", ChannelResp.class);
        ChannelRequest channelRequest = loadTestObj(PATH, "apply.json", ChannelRequest.class);
        ChannelResp encrypt = securityService.encrypt(channelResp, channelRequest.getChannel(), ChannelResp.class);
        String decrypt = securityService.decrypt(JSON.parseObject(JSON.toJSONString(encrypt), ChannelRequest.class), channelRequest.getChannel());
        QueryCreditResultReq queryCreditResultReq = JSON.parseObject(channelResp.getData(), QueryCreditResultReq.class);
        Assert.assertEquals(decrypt, JSON.toJSONString(queryCreditResultReq));
    }

}
