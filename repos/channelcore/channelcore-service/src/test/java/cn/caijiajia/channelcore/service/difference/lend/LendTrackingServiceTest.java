package cn.caijiajia.channelcore.service.difference.lend;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.constants.enums.TrackingStatus;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LoanLifeToken;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.TrackingBo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * @author wuxiaoxing
 * @date 2024/12/23 20:29
 */
public class LendTrackingServiceTest {

    @InjectMocks
    private LendTrackingService lendTrackingService;

    @Mock
    private TrackingProducer trackingProducer;

    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Mock
    private ConfigsUtil configsUtil;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(loanLifeTokenWrapMapper.queryLastByUidChannelBizCode(Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    LoanLifeToken loanLifeToken = new LoanLifeToken();
                    loanLifeToken.setStartTime(new Date());
                    return loanLifeToken;
                });

        Mockito.when(configsUtil.getStartNode(Mockito.any(),Mockito.any()))
                .thenReturn(LendBizActionCode.TRADE_APILEND_FRONT_CHECK.getBizActionCode());

        Mockito.when(loanLifeTokenWrapMapper.queryLastByUidChannelBizCode(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    LoanLifeToken loanLifeToken = new LoanLifeToken();
                    loanLifeToken.setLoanLifeToken("1111");
                    return loanLifeToken;
                });
    }

    @Test
    public void trackingInit() {
        lendTrackingService.trackingInit("","", LendBizActionCode.TRADE_APILEND_FRONT_CHECK);
        lendTrackingService.trackingInit("","", LendBizActionCode.TRADE_APILEND_LEND_SUBMIT);
    }

    @Test
    public void tracking() {
        lendTrackingService.tracking(1,(t)->t*0,LendBizActionCode.TRADE_APILEND_FRONT_CHECK,"111","2222","333");
        Assertions.assertThrows(ArithmeticException.class, () -> lendTrackingService.tracking(1,(t)->t/0,LendBizActionCode.TRADE_APILEND_FRONT_CHECK,"111","2222","333"));
    }

    @Test
    public void trackingFunctionWithJudge() {
        Function<Integer, Integer> function = t -> t * 2;
        Function<Integer, TrackingBo> judgeFunction = result -> new TrackingBo().setStatus(TrackingStatus.SUCCESS);
        lendTrackingService.tracking(1,function,LendBizActionCode.TRADE_APILEND_FRONT_CHECK,"111","2222",judgeFunction,"3333");

        Function<Integer, TrackingBo> judgeFunctionFail = result -> new TrackingBo().setStatus(TrackingStatus.FAIL);
        lendTrackingService.tracking(1,function,LendBizActionCode.TRADE_APILEND_FRONT_CHECK,"111","2222",judgeFunctionFail,"3333");

        Assertions.assertThrows(ArithmeticException.class, () -> lendTrackingService.tracking(1,(t)->t/0,LendBizActionCode.TRADE_APILEND_FRONT_CHECK,"111","2222",judgeFunction,"3333"));

    }

    @Test
    public void trackingConsumer() {
        Consumer<Integer> consumer = t -> Integer.valueOf(t * 0); // 成功执行的操作
        lendTrackingService.tracking(1, consumer, LendBizActionCode.TRADE_APILEND_FRONT_CHECK, "111", "2222", "333");

        Consumer<Integer> consumer1 = t -> Integer.valueOf(t / 0); // 会抛出异常的操作
        Assertions.assertThrows(ArithmeticException.class, () -> {
            lendTrackingService.tracking(1, consumer1, LendBizActionCode.TRADE_APILEND_FRONT_CHECK, "111", "2222", "333");
        });
    }

    @Test
    public void trackingWithFailMsg() {
    }

}