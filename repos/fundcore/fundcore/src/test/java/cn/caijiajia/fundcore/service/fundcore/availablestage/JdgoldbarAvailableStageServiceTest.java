package cn.caijiajia.fundcore.service.fundcore.availablestage;

import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.CreditRealAccountResult;
import cn.caijiajia.fundcore.bo.common.ProductRatesInfo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class JdgoldbarAvailableStageServiceTest extends BaseMockTest {

    @InjectMocks
    JdgoldbarAvailableStageService jdgoldbarAvailableStageService;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private CreditAccessService creditAccessService;
    @Mock
    private ConfigurationService configurationService;
    @Test
    public void getAvailableStages() {
        PeriodAmountMapping periodAmountMapping = new PeriodAmountMapping();
        periodAmountMapping.setPeriod(1);
        periodAmountMapping.setMaxAmt(new BigDecimal("100"));
        periodAmountMapping.setMinAmt(new BigDecimal("100"));
        when(configurationService.getPeriodAmount(anyString(), anyString())).thenReturn(Arrays.asList(periodAmountMapping));

        CreditInfoWithBLOBs creditInfo = new CreditInfoWithBLOBs();
        creditInfo.setCreditStatus(CreditStatusEnum.SUCCESS.name());
        creditInfo.setChannel("SRCBNKA");
        creditInfo.setUid("11111");
        when(creditInfoService.queryCreditInfo(anyString(), anyString(), anyString(), anyString())).thenReturn(creditInfo);

        CreditPreInfo creditPreInfo = new CreditPreInfo();
        creditPreInfo.setApplyNo("CH11111");
        when(creditAccessService.selectLatestRecord(anyString(), anyString())).thenReturn(creditPreInfo);

        CreditRealAccountResult result = new CreditRealAccountResult();
        result.setStatus(StatusEnum.SUCCESS);
        ProductRatesInfo productRatesInfo = new ProductRatesInfo();
        productRatesInfo.setRepayMethod("等额本金");
        productRatesInfo.setTermNum("1");
        result.setProductInfo(Arrays.asList(productRatesInfo));
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);

        GetAvailableStagesReq getAvailableStagesReq = new GetAvailableStagesReq();
        getAvailableStagesReq.setAssetId("SRCBNAK");
        getAvailableStagesReq.setBank("SRCBANK");
        getAvailableStagesReq.setUid("CH11111111");
        jdgoldbarAvailableStageService.getAvailableStages(getAvailableStagesReq);
    }
}