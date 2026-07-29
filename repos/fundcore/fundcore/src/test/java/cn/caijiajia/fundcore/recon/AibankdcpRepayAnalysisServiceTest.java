package cn.caijiajia.fundcore.recon;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.AibankdcpRepayAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.repair.RepairOrderService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class AibankdcpRepayAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private AibankdcpRepayAnalysisService aibankdcpRepayAnalysisService;
    @Mock
    private RepairOrderService repairOrderService;

    @Test
    public void test() {

        when(repairOrderService.getLoanOrderNo(any())).thenReturn("CH111111");
        String file = "AIBANKDCPRE2021020100000015571|EP202101261000065|20210201025101951724977717791|1|167.64|0.58|0|0|168.22|1|0|20210201|20210201|1\n" +
                "AIBANKDCPRE2021020100000015571|EP202101261000065|20210201025101951724977717791|2|332.36|0|0|0|332.36|1|0|20210201|20210201|1\n" +
                "AIBANKDCPRE2021020100000011223|EP202101261000062|20210201025090486464399859407|1|335.29|1.17|0|0|336.46|1|0|20210201|20210201|1\n" +
                "AIBANKDCPRE2021020100000011223|EP202101261000062|20210201025090486464399859407|2|664.71|0|0|0|664.71|1|0|20210201|20210201|1";


        List<JSONObject> repay = this.aibankdcpRepayAnalysisService.parseFile(file, "repay");

        System.out.println(repay);
    }


}
