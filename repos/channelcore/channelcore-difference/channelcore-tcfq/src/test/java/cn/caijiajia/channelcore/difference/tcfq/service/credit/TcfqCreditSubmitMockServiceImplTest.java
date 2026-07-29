package cn.caijiajia.channelcore.difference.tcfq.service.credit;

import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import org.junit.Test;
import org.mockito.InjectMocks;


/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqCreditSubmitMockServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqCreditSubmitMockServiceImpl service;

    @Test
    public void test() throws Exception {
        service.afterPropertiesSet();
        final CreditApplyRequest creditApplyRequest = new CreditApplyRequest();
        creditApplyRequest.setIdentificationInfoBO(new IdentificationInfoReq());
        creditApplyRequest.setFaceInfoBO(new FaceInfoReq());
        service.beforeCreditSubmit(creditApplyRequest);
        service.getCreditChannel();
    }
}