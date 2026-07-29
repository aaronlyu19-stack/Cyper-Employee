package cn.caijiajia.channelcore.difference.defaults.handle.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2025/1/15 11:41
 */
public class CreditApplyHandlerServiceTest {

    @InjectMocks
    private CreditApplyHandlerService handlerService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private FlowNodeUtils flowNodeUtils;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(true);
    }

    @Test
    public void verifyParameter() {
        UserBaseInfoReq userBaseInfoBO = UserBaseInfoReq.builder()
                .mobile("13811112222")
                .auditMobile("13811112222")
                .build();

        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .nation("汉")
                .identificationNo("420101199705229413")
                .name("水运昊")
                .issueGroup("南京市公安局江宁分局南京市公安局江宁分局南京市公安局江宁分局南京市公安局江宁分局南京市公安局江宁分局")
                .build();

        CreditApplyRequest request = CreditApplyRequest.builder()
                .userBaseInfoBO(userBaseInfoBO)
                .identificationInfoBO(identificationInfoReq)
                .build();
        //签发机关超长
        handlerService.verifyParameter(request);

        identificationInfoReq.setIssueGroup("南京市公安局江宁分局");
        identificationInfoReq.setValidDate("2199.01.01-2025.12.12");
        Assertions.assertThrows(BizException.class, () -> handlerService.verifyParameter(request));


        identificationInfoReq.setIssueGroup("南京市公安局江宁分局");
        identificationInfoReq.setValidDate("2010.01.01-2030.12.12");
        handlerService.verifyParameter(request);

        identificationInfoReq.setIssueGroup("南京市公安局江宁分局");
        identificationInfoReq.setValidDate("20010101-20301212");
        handlerService.verifyParameter(request);

        identificationInfoReq.setIssueGroup("南京市公安局江宁分局");
        identificationInfoReq.setValidDate("2010.01.01 - 2030.12.12");
        handlerService.verifyParameter(request);


        identificationInfoReq.setIssueGroup("南京市公安局江宁分局");
        identificationInfoReq.setValidDate("2199.01.01 - 2024.12.12");
        Assertions.assertThrows(BizException.class, () -> handlerService.verifyParameter(request));

        identificationInfoReq.setIssueGroup("南京市公安局江宁分局");
        identificationInfoReq.setValidDate("长期 - 2024.12.12");
        Assertions.assertThrows(BizException.class, () -> handlerService.verifyParameter(request));
    }
}