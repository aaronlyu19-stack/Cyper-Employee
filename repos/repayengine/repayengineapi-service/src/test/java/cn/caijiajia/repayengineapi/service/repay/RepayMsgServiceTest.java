package cn.caijiajia.repayengineapi.service.repay;

import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepayApplyPayItem;
import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.integration.bo.*;
import cn.caijiajia.repayengineapi.producer.RabbitTemplate;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.test.context.ActiveProfiles;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayMsgServiceTest {
    @InjectMocks
    private RepayMsgService repayMsgService;
    @Mock
    private RepayApplyService repayApplyService;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private RabbitTemplate repayengineApiRabbitTemplate;

    @Test
    public void testSendRepayResultMsg() {
        // Setup
        final List<RepayIncomeDetail> repayIncomeDetailList = Arrays.asList(new RepayIncomeDetail("stageOrderNo", "stagePlanNo", 0, Arrays.asList(new PlanComponentInfo(TermComponentType.PRINCIPAL, 0, 0)), "deductBillNo", "productCd"));

        // Configure RepayApplyService.getByBizSerial(...).
        final RepayApply repayApply = new RepayApply(Arrays.asList(new RepayApplyStagePlanItem("stagePlanNo", 0, "stageOrderNo", 0)), Arrays.asList(new RepayApplyPayItem(PayType.TOUTIAO_PAY, "payInstrumentNo", 0, "extInfo")), "bizSerial", "repayApplyNo", "uid", 0, RepayCategory.STAGE, RepayStatus.INIT, "statusDesc", "requestSource", RepayWay.AUTO_DEDUCT, "repayLockSerial", new HashMap<>(), 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(repayApplyService.getByBizSerial(Mockito.anyString(), Mockito.any())).thenReturn(repayApply);

        // Run the test
        repayMsgService.sendRepayResultMsg("repayApplyNo", repayIncomeDetailList);
    }

    @Test
    public void testSendResultMsg() {
        // Setup
        final List<IncomeOrderDetail> incomeDetailList = Arrays.asList(new IncomeOrderDetail("stageOrderNo", "jointLoan", Arrays.asList(new IncomePlanDetail("stagePlanNo", 0, Arrays.asList(new PlanComponentInfo(TermComponentType.PRINCIPAL, 0, 0)))), "deductBillNo", "productCd", Arrays.asList(new IncomeSubOrderDetail("subOrderNo", "subAssetId", 0, 0, 0, 0, 0, 0))));

        // Configure RepayApplyService.getByBizSerial(...).
        final RepayApply repayApply = new RepayApply(Arrays.asList(new RepayApplyStagePlanItem("stagePlanNo", 0, "stageOrderNo", 0)), Arrays.asList(new RepayApplyPayItem(PayType.TOUTIAO_PAY, "payInstrumentNo", 0, "extInfo")), "bizSerial", "repayApplyNo", "uid", 0, RepayCategory.STAGE, RepayStatus.INIT, "statusDesc", "requestSource", RepayWay.AUTO_DEDUCT, "repayLockSerial", new HashMap<>(), 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(repayApplyService.getByBizSerial(Mockito.anyString(), Mockito.any())).thenReturn(repayApply);

        // Run the test
        repayMsgService.sendResultMsg("repayApplyNo", incomeDetailList);

        // Verify the results
    }
}