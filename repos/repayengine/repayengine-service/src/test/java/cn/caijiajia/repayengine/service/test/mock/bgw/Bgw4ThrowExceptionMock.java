package cn.caijiajia.repayengine.service.test.mock.bgw;

import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import org.mockito.Mockito;

import static cn.caijiajia.repayengine.service.test.mock.bgw.Bgw4HeavyAssetBankMock.defaultStab;

/**
 * @author liMingLiang
 * @date 2020/7/6
 */
public class Bgw4ThrowExceptionMock {

    public static void stab(BankGatewayProxyService bankGatewayProxyService) {
        Mockito.reset(bankGatewayProxyService);
        defaultStab(bankGatewayProxyService);

        Mockito.doThrow(new RuntimeException("mock测试用，无异常")).when(bankGatewayProxyService).incomeNotify(Mockito.any());
    }
}
