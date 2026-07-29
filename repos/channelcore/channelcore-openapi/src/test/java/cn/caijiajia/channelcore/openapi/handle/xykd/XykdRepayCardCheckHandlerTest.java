package cn.caijiajia.channelcore.openapi.handle.xykd;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdRepayCardCheckRequest;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/9/6 17:01
 */
public class XykdRepayCardCheckHandlerTest {

    @InjectMocks
    private XykdRepayCardCheckHandler handler;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void handle() {

        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardIdAndAsseBankAndSignStatus(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    BindCard bindCard = new BindCard();
                    return bindCard;
                });

        Mockito.when(lendOrderExtWrapMapper.queryExtBySerialAndChannel(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    LendOrderExt lendOrderExt = new LendOrderExt();
                    return lendOrderExt;
                });

        XykdRepayCardCheckRequest xykdRepayCardCheckRequest = XykdRepayCardCheckRequest.builder()
                .bankCardId("111")
                .loanOrderId("111")
                .scene("repayChange")
                .xyUserId("1111")
                .build();
        handler.handle(xykdRepayCardCheckRequest);


        xykdRepayCardCheckRequest.setScene("repayConfirm");
        handler.handle(xykdRepayCardCheckRequest);
    }
}