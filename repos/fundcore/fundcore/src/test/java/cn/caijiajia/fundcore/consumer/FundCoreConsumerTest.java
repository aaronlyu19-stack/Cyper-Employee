package cn.caijiajia.fundcore.consumer;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.msg.DefaultCardUpdatedMsg;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.TradeMsgDto;
import cn.caijiajia.fundcore.infrustracture.mq.consumer.FundCoreConsumer;
import cn.caijiajia.fundcore.service.AibankRepayCardService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.TradeMsgHandlerService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.RepaySuccessService;
import cn.caijiajia.fundcore.support.BankSupportCheckService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.annotation.Rollback;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

/**
 * @Author wangjingyuan
 * @Date 2020-01-10 11:41
 * @Version 1.0
 **/

public class FundCoreConsumerTest extends BaseMockTest {

    @InjectMocks
    private FundCoreConsumer fundCoreConsumer;
    @Mock
    private BankSupportCheckService bankSupportCheckService;
    @Mock
    private DistributedLock lock;
    @Mock
    private AibankRepayCardService aibankRepayCardService;
    @Mock
    private TradeMsgHandlerService tradeMsgHandlerService;
    @Mock
    private RepaySuccessService repaySuccessService;

    @Before
    public void init() {
        Map<String, Map<String, String>> map = new HashMap<>();
        Mockito.when(configs.getMqNoPerform()).thenReturn(map);
    }
    @Test
    public void test() {
        fundCoreConsumer.receiveTradeMsgInfo("{\"bank\":\"FUQICEBC\",\"deductType\":\"MANUAL_REPAY\",\"exceedDay\":219,\"incomeSerial\":\"fbf237e9-5d5c-4131-bb08-618ad097f440\",\"realTotalRepayAmount\":100099,\"repayDetailList\":[{\"accountNo\":\"01298798402401\",\"amount\":32720,\"bank\":\"FUQICEB\",\"fee\":71,\"incomeSerial\":\"fbf237e9-5d5c-4131-bb08-618ad097f440\",\"interest\":0,\"lateFee\":0,\"leftAmount\":34788,\"orderBusinessType\":\"BALANCE_TRANSFER\",\"prepaymentFee\":28,\"principle\":32621,\"realRepayAmount\":32720,\"repayAmount\":32720,\"repayStatus\":\"SUCCESS\",\"repaymentDate\":1581004800000,\"stage\":1,\"stageOrderNo\":\"BT20200107000048\",\"stagePlanNo\":\"BT202001070000480300\",\"totalStage\":3,\"uid\":\"9b78e16f-4571-49c4-8884-edd97de8ce12\"},{\"accountNo\":\"01298798402401\",\"amount\":33328,\"bank\":\"FUQICEB\",\"fee\":0,\"incomeSerial\":\"fbf237e9-5d5c-4131-bb08-618ad097f440\",\"interest\":0,\"lateFee\":0,\"leftAmount\":34788,\"orderBusinessType\":\"BALANCE_TRANSFER\",\"principle\":33328,\"realRepayAmount\":33328,\"repayAmount\":33328,\"repayStatus\":\"SUCCESS\",\"repaymentDate\":1583510400000,\"stage\":2,\"stageOrderNo\":\"BT20200107000048\",\"stagePlanNo\":\"BT202001070000480301\",\"totalStage\":3,\"uid\":\"9b78e16f-4571-49c4-8884-edd97de8ce12\"},{\"accountNo\":\"01298798402401\",\"amount\":34051,\"bank\":\"FUQICEB\",\"fee\":0,\"incomeSerial\":\"fbf237e9-5d5c-4131-bb08-618ad097f440\",\"interest\":0,\"lateFee\":0,\"leftAmount\":34789,\"orderBusinessType\":\"BALANCE_TRANSFER\",\"principle\":34051,\"realRepayAmount\":34051,\"repayAmount\":34051,\"repayStatus\":\"SUCCESS\",\"repaymentDate\":1586188800000,\"stage\":3,\"stageOrderNo\":\"BT20200107000048\",\"stagePlanNo\":\"BT202001070000480302\",\"totalStage\":3,\"uid\":\"9b78e16f-4571-49c4-8884-edd97de8ce12\"}],\"successAmount\":100099,\"totalAmount\":100099,\"transLogId\":\"b365fadb-be1d-4ca1-81bd-62d6455e5b0a\",\"transType\":\"USER_PAY\",\"uid\":\"9b78e16f-4571-49c4-8884-edd97de8ce12\"}");
    }

    @Test
    public void testReceiveRepaySuccessInfo(){
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setBank(BankEnum.XISHBANK);
        repaySuccessInfo.setOrderNo("111111");
        repaySuccessInfo.setStageList(new ArrayList<>());

        Mockito.when(bankSupportCheckService.isAppSupportBank(anyString())).thenReturn(true);

        fundCoreConsumer.receiveRepaySuccessInfo(repaySuccessInfo);
        Mockito.verify(bankSupportCheckService,times(1)).isAppSupportBank(anyString());
        Assert.assertEquals(true,bankSupportCheckService.isAppSupportBank(anyString()));

    }

    @Test
    public void testHandleRepaySuccessInfo(){
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo("222223");
        repaySuccessInfo.setStageList(new ArrayList<>());
        Mockito.when(stagePlanService.listByCondition(any())).thenReturn(new ArrayList<>());
        fundCoreConsumer.handleRepaySuccessInfo(repaySuccessInfo);
        Mockito.verify(repaySuccessService,times(1)).handleRepaySuccessInfo(repaySuccessInfo);
    }

    @Test
    @Rollback
    public void testCheckInfoFinished(){
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo("111111");
        repaySuccessInfo.setStageList(new ArrayList<>());

        boolean result = fundCoreConsumer.checkInfoFinished(repaySuccessInfo);
        Assert.assertFalse(result);
    }

    @Test
    public void testReceiveTradeMsgInfoString(){
        TradeMsgDto tradeMsgDto = new TradeMsgDto();
        tradeMsgDto.setBank("XISHBANK");

        fundCoreConsumer.receiveTradeMsgInfo(tradeMsgDto);
        Mockito.verify(tradeMsgHandlerService,times(0)).handlerTrademsg(tradeMsgDto);
    }

    @Test
    public void testReceiveCardEngineRepayCardInfo(){
        DefaultCardUpdatedMsg msg = new DefaultCardUpdatedMsg();
        msg.setAssetBank(BankEnum.XISHBANK);
        msg.setUid("uid");
        msg.setBizType(BizTypeCode.CASH);
        msg.setCardId("cardId");
        msg.setSystemNo(SystemNoCode.HB);

        fundCoreConsumer.receiveCardEngineRepayCardInfo(msg);
        Mockito.verify(aibankRepayCardService,times(1)).pushRepayCardUpdInfoToAibank(msg);
    }
}
