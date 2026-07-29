package cn.caijiajia.hbloandeal.service.lendv2.prelend;

import cn.caijiajia.bankgateway.common.constant.fengjr.OpenAcctStatus;
import cn.caijiajia.bankgateway.common.resp.OpenAcctResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BusinessSupplementRecord;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.service.BusinessSupplementRecordService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.user.UserService;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

/**
 * 借款提交-开户
 *
 * @author 郭永康
 * @date 2022/01/06 2:52 下午
 */
public class OpenAccountResolverTest extends BaseMockTest {
    @InjectMocks
    private OpenAccountResolver openAccountResolver;

    @Mock
    private BusinessSupplementRecordService recordService;

    @Mock
    private Configs configs;

    @Mock
    private LendV2CacheService lendV2CacheService;

    @Mock
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @Mock
    private AppletSupportService appletSupportService;

    @Mock
    private UserService userService;

    private PreLendV2Req buildMockRequest() {
        return toObject("mockData/PreLendReq.json", PreLendV2Req.class);
    }


    @Test
    public void test() {

        String assetBank = "XIANBANK";
        when(lendV2CacheService.getAssetBank(Mockito.any())).thenReturn(assetBank);

        String bizType = "CASH";
        when(lendV2CacheService.getBizType(Mockito.any())).thenReturn(bizType);

        BusinessSupplementRecord record = BusinessSupplementRecord.builder().accountType("accountType").build();
        when(recordService.queryRecord()).thenReturn(record);

        List<String> needOpenAccountBanks = Lists.newArrayList("XIANBANK");
        when(configs.getNeedOpenAccountBanks()).thenReturn(needOpenAccountBanks);

        String mobile = "mobile";
        when(userService.getMobileByUid(Mockito.any())).thenReturn(mobile);

        String assetProductId = "XIANBANK";
        when(lendV2CacheService.getAssetProductId(Mockito.any())).thenReturn(assetProductId);

        List<String> specialBanksForLandInsure = Lists.newArrayList("XIANBANK");
        when(configs.getSpecialBanksForLandInsure()).thenReturn(specialBanksForLandInsure);

        Map<String, BigDecimal> landBankCacheRate = Maps.newHashMap();
        when(lendV2CacheService.queryLandBankCacheRate(Mockito.any())).thenReturn(landBankCacheRate);

        Map<String, String> openAccountToastInfo = Maps.newHashMap();
        when(configs.getOpenAccountToastInfo()).thenReturn(openAccountToastInfo);

        OpenAcctResp openAcctResp = OpenAcctResp.builder().openAcctStatus(OpenAcctStatus.SUCCESS).redirectUrl("fffff").build();
        when(bankGatewayProxyService.openAcct(Mockito.any())).thenReturn(openAcctResp);

        ParameterThreadLocal.setRequestChannel("hb");

        PreLendV2Resp resp = openAccountResolver.resolveLendProcess(buildMockRequest());

        Assert.assertEquals(resp.getLendSubmitNextStep(), LendSubmitNextStep.OPEN_ACCOUNT_V2);

    }

}