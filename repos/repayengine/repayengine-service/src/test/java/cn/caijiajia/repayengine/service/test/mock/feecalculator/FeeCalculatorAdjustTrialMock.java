package cn.caijiajia.repayengine.service.test.mock.feecalculator;

import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustTrialReq;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustTrialResp;
import cn.caijiajia.feecalculator.rpc.feign.AdjustOrderFeignClient;
import org.mockito.Mockito;

/**
 * @author liMingLiang
 * @date 2020/9/2
 */
public class FeeCalculatorAdjustTrialMock {

    public static void stab(AdjustOrderFeignClient adjustOrderFeignClient) {
        // 该接口暂时无需mock
        Mockito.when(adjustOrderFeignClient.adjustTrial(Mockito.any())).thenAnswer(mock -> {
            AdjustTrialReq req = mock.getArgument(0);
            return new AdjustTrialResp();
        });
    }
}
