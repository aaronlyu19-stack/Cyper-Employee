package cn.caijiajia.repayengine.service.test.mock.standingbook;

import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.standingbook.common.req.DeductEventReq;
import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
import org.mockito.Mockito;

/**
 * @author liMingLiang
 * @date 2020/7/16
 */
public class StandingBookMock {
    static void defaultStab(StandingBookFeignClient standingBookFeignClient, RepayPropertyValidator validator) {
    }

    public static void stab(StandingBookFeignClient standingBookFeignClient, RepayPropertyValidator validator) {
        defaultStab(standingBookFeignClient, validator);
        Mockito.when(standingBookFeignClient.receiveDeductionRecord(Mockito.any())).thenAnswer(mock -> {
            DeductEventReq req = mock.getArgument(0);
            validator.validate(req);
//            req.validateOrderNo();
            return null;
        });
    }

    public static void stab4ThrowException(StandingBookFeignClient standingBookFeignClient, RepayPropertyValidator validator) {
        Mockito.reset(standingBookFeignClient);
        defaultStab(standingBookFeignClient, validator);
        Mockito.when(standingBookFeignClient.receiveDeductionRecord(Mockito.any()))
                .thenThrow(new RuntimeException("mock测试用，无异常"));
    }
}
