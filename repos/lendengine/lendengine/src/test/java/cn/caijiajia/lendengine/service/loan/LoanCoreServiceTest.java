package cn.caijiajia.lendengine.service.loan;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.sunline.feignclient.WithdrawClient;
import cn.sunline.feignclient.model.tfd.TFDWithdrawRespFeign;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;

public class LoanCoreServiceTest {


    @InjectMocks
    private LoanCoreService loanCoreService;

    @Mock
    private WithdrawClient withdrawClient;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);

    }

    @Test
    public void testWithdrawForBillWithContract() {
        TFDWithdrawRespFeign resp = new TFDWithdrawRespFeign();
        resp.setRespCode("WDCS_001");
        resp.setRespDesc("{\"withdrawAmtLimit\":10000}");
        when(withdrawClient.tfdWithdraw(any())).thenReturn(resp);
        TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo = new TFDSetupWithdrawReqBo();
        try {
            loanCoreService.withdrawForBillWithContract(tfdSetupWithdrawReqBo);
            assert (false);
        } catch (Exception e) {
            assert (e instanceof CjjClientException &&
                    ((CjjClientException) e).getCode() == ErrorRspCode.LEND_LIMIT_TRANSFINITE.getCode()
                    && e.getMessage().equals(resp.getRespDesc()));
        }
    }
}