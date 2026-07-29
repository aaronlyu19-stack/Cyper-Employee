package cn.caijiajia.fundcore;

import cn.caijiajia.fundcore.bo.common.TryBindCardResult;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.AssetInfoThreadLocal;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.fundgw.config.GwConfig;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.bo.MessageResponseHead;
import cn.caijiajia.fundgwfeign.send.service.TransmissionSendService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * @Author wangjingyuan
 * @Date 2020/12/3 2:36 下午
 * @Version 1.0
 **/
@Slf4j
public class FundGwAdapterTest extends BaseMockTest {

    @InjectMocks
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private TransmissionSendService transmissionSendService;
    @Mock
    private GwConfig gwConfig;

    @Before
    public void init() {
        when(configs.getFundGwMapping()).thenReturn(Maps.newHashMap(
                "CITICCFC_REPAY_APPLY",
                "{\"appId\":\"FUNDCORE_CITICCFC\",\"interfaceId\":\"citiccfc.repay.apply\",\"CITICCFC_ZSPH\":{\"appId\":\"FUNDCORE_CITICCFC\",\"interfaceId\":\"citiccfc.v2.repay.apply\"}}"));

        when(gwConfig.getMsgDirect()).thenReturn(1);
        when(gwConfig.getVersion()).thenReturn("1.0.0");
        when(gwConfig.getReceiveSystem()).thenReturn("system");
        when(gwConfig.getSendSystem()).thenReturn("system");
    }


    @Test
    public void testSendMsg() {
        TryBindCardResult tryBindCardResult = new TryBindCardResult();
        GateWayMessageResponse gwResp = new GateWayMessageResponse();
        gwResp.setHead(MessageResponseHead.builder().success(true).build());
        gwResp.setMessageBody("{}");
        when(transmissionSendService.send(any())).thenReturn(gwResp);
        fundGatewayAdaptor.sendMsg(BankEnum.CITICCFC.name(), TransCodeEnum.REPAY_APPLY, JSON.toJSONString(tryBindCardResult), TryBindCardResult.class);

    }

    @Test
    public void testGetFundGwConfig() {

        fundGatewayAdaptor.getFundGwConfig(BankEnum.CITICCFC.name(), TransCodeEnum.REPAY_APPLY);

        AssetInfoThreadLocal.setAssetIdThreadLocal("CITICCFC_ZSPH");
        fundGatewayAdaptor.getFundGwConfig(BankEnum.CITICCFC.name(), TransCodeEnum.REPAY_APPLY);
    }
}
