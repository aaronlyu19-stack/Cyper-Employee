package cn.caijiajia.channelcore.difference.aqy.service.credit;

import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyFaceInfo;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyIdentificationInfo;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.credit.AqyCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 11:30
 */
public class AqyCreditSubmitServiceImplTest {

    @InjectMocks
    private AqyCreditSubmitServiceImpl service;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private AqyUserImageService userImageService;
    @Mock
    private AqyUserImageNewService aqyUserImageNewService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void beforeCreditSubmit() {
        // Prepare test data
        CreditApplyRequest applyRequest = new CreditApplyRequest();
        applyRequest.setChannel("channel");
        applyRequest.setUid("uid");
        applyRequest.setExtendData(new HashMap<>());
        IdentificationInfoReq identificationInfoBO = new IdentificationInfoReq();
        applyRequest.setIdentificationInfoBO(identificationInfoBO);

        Map<String, Object> extendData = Maps.newHashMap();
        AqyCreditApplyRequest aqyCreditApplyRequest = new AqyCreditApplyRequest();
        AqyIdentificationInfo aqyIdentificationInfo = new AqyIdentificationInfo();
        aqyCreditApplyRequest.setIdentificationInfo(aqyIdentificationInfo);
        AqyFaceInfo faceInfo = new AqyFaceInfo();
        aqyCreditApplyRequest.setFaceInfo(faceInfo);

        extendData.put("originRequest",aqyCreditApplyRequest);
        applyRequest.setExtendData(extendData);

        // Mock dependencies
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(true);
        // Call the method under test
        Boolean result = service.beforeCreditSubmit(applyRequest);


        // Mock dependencies
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(false);
        result = service.beforeCreditSubmit(applyRequest);


    }
}