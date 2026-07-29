package cn.caijiajia.channelcore.difference.yzf.service;

import cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit.YzfCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2025/2/27 17:13
 */
public class YzfCreditSubmitServiceImplTest {

    @InjectMocks
    private YzfCreditSubmitServiceImpl submitService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private YzfUserImageNewService yzfUserImageNewService;

    @Mock
    private YzfUserImageService yzfUserImageService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> true)
                .thenAnswer(invocationOnMock -> false);
    }

    @Test
    public void beforeCreditSubmit() {

        Map<String, Object> extendData = Maps.newHashMap();
        YzfCreditApplyRequest request = new YzfCreditApplyRequest();
        request.setFaceInfo(new YzfCreditApplyRequest.FaceInfo());
        request.setIdentificationInfo(new YzfCreditApplyRequest.IdentificationInfo());
        extendData.put("originRequest",request);

        CreditApplyRequest creditApplyRequest = new CreditApplyRequest();
        creditApplyRequest.setExtendData(extendData);
        creditApplyRequest.setFaceInfoBO(new FaceInfoReq());
        creditApplyRequest.setIdentificationInfoBO(new IdentificationInfoReq());

        submitService.beforeCreditSubmit(creditApplyRequest);

        creditApplyRequest.setFaceInfoBO(new FaceInfoReq());
        creditApplyRequest.setIdentificationInfoBO(new IdentificationInfoReq());
        submitService.beforeCreditSubmit(creditApplyRequest);
    }
}