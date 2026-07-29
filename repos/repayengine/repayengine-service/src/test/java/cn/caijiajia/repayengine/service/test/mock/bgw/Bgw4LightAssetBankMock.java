package cn.caijiajia.repayengine.service.test.mock.bgw;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import org.mockito.Mockito;

/**
 * @author liMingLiang
 * @date 2020/7/6
 */
public class Bgw4LightAssetBankMock {

    public static void stab(BankGatewayProxyService bankGatewayProxyService) {
        Mockito.when(bankGatewayProxyService.preRepay(Mockito.any())).thenAnswer(mock -> PreRepayResp.builder()
                .channel(RepayChannelEnum.TCQZC)
                .canSplit(false)
                .build());
    }
}
