package cn.caijiajia.channelcore.difference.tcfq.service.credit;

import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.TcfqFaceInfo;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.TcfqIdentificationInfo;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqCreditSubmitServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqCreditSubmitServiceImpl service;
    @Mock
    private TcfqUserImageService userImageService;

    @Test
    public void test() throws Exception {
        Map<String, ImageInfoReq> userImages = new HashMap<>();
        when(userImageService,"getUserImages",any(),any(),any()).thenReturn(userImages);
        final CreditApplyRequest creditApplyRequest = new CreditApplyRequest();
        creditApplyRequest.setIdentificationInfoBO(new IdentificationInfoReq());
        creditApplyRequest.setFaceInfoBO(new FaceInfoReq());
        Map<String, Object> extendData = new HashMap<>();
        final TcfqCreditApplyRequest tcfqCreditApplyRequest = new TcfqCreditApplyRequest();
        tcfqCreditApplyRequest.setFaceInfo(new TcfqFaceInfo());
        tcfqCreditApplyRequest.setIdentificationInfo(new TcfqIdentificationInfo());
        extendData.put("originRequest", tcfqCreditApplyRequest);
        creditApplyRequest.setExtendData(extendData);
        service.beforeCreditSubmit(creditApplyRequest);
        service.getCreditChannel();
    }
}