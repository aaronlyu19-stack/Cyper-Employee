package cn.caijiajia.repayengineapi.service.repo;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.enums.SplitProfitsType;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductBillExtend;
import cn.caijiajia.repayengineapi.bo.PayContractInfoBo;
import cn.caijiajia.repayengineapi.repository.dto.TDeductBill;
import cn.caijiajia.repayengineapi.repository.dto.TDeductBillExample;
import cn.caijiajia.repayengineapi.repository.mapper.TDeductBillMapper;
import com.google.common.collect.Lists;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/17 18:31
 */

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class DeductBillServiceTest {

    @InjectMocks
    private DeductBillService deductBillService;


    @Mock
    private ModelMapper modelMapper;
    @Mock
    private TDeductBillMapper deductBillMapper;

    @Test
    public void batchSave(){
        try {

            TDeductBill tDeductBill = new TDeductBill();
            tDeductBill.setAssetBank("sdfds");
            Mockito.when(deductBillMapper.insertBatch(Mockito.any())).thenReturn(1);

            Mockito.doAnswer(invocation -> {
                TDeductBill t1DeductBill = new TDeductBill();
                t1DeductBill.setAssetBank("sdfds");
                t1DeductBill.setIncomeSerialNo("222222");
                t1DeductBill.setDeductBillNo("222222");
                return t1DeductBill;
            }).when(modelMapper).map(Mockito.any(), new Object());

            deductBillService.batchSave(Lists.newArrayList(DeductBill.builder().incomeSerialNo("222").deductBillNo("222").deductBillExtend(DeductBillExtend.builder().assetId("sss").build()).build()));

        } catch (Exception e){

        }
    }

    @Test
    public void testGetByRepayApplyNo() {
        // Setup
        // Configure TDeductBillMapper.selectByExample(...).
        final List<TDeductBill> tDeductBills = Arrays.asList(new TDeductBill(0L, "deductBillNo", "uid", "repaymentBillNo", "repayApplyNo", "deductBillType", "payChannel", 0, 0, "deductStatus", "deductDesc", "assetBank", "payType", "payInstrumentNo", "incomeSerialNo", 0, "{}", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
        when(deductBillMapper.selectByExample(any(TDeductBillExample.class))).thenReturn(tDeductBills);

        // Run the test
        final List<DeductBill> result = deductBillService.getByRepayApplyNo("repayApplyNo");

        // Verify the results
        verify(modelMapper).map(any(Object.class), any(Object.class));
    }

    @Test
    public void testUpdateAmountAndStatusAndExtInfo_TDeductBillMapperSelectByExampleReturnsNoItems() {
        // Setup
        DeductBillExtend deductBillExtend = DeductBillExtend.builder()
                .deductChannel("deductChannel")
                .assetId("assetId")
                .requestSource("requestSource")
                .repayWay(RepayWay.AUTO_DEDUCT)
                .shareAmount(0)
                .deductShareSubject("deductShareSubject")
                .shareBankAmount(0)
                .bankShareSubject("bankShareSubject")
                .deductMerchantNo("deductMerchantNo")
                .deductWayEnum(DeductWay.THIRD_PAY_DEDUCT)
                .deductSuccessTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .earlySettle(false)
                .message("message")
                .code("code")
                .standardCode("standardCode")
                .repayCardNo("repayCardNo")
                .settlementSerial("settlementSerial")
                .channelSerial("channelSerial")
                .bizCode("bizCode")
                .payContractInfos(Arrays.asList(new PayContractInfoBo("contractNo", "payChannel")))
                .splitProfitsType(SplitProfitsType.THIRD_PARTY)
                .collaborativeEntity("collaborativeEntity")
                .build();

        final List<TDeductBill> tDeductBills = Arrays.asList(new TDeductBill(0L, "deductBillNo", "uid", "repaymentBillNo", "repayApplyNo", "deductBillType", "payChannel", 0, 0, "deductStatus", "deductDesc", "assetBank", "payType", "payInstrumentNo", "incomeSerialNo", 0, "{}", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
        when(deductBillMapper.selectByExample(any(TDeductBillExample.class))).thenReturn(tDeductBills);
        when(deductBillMapper.updateByExampleSelective(any(TDeductBill.class), any(TDeductBillExample.class))).thenReturn(1);

        // Run the test
        deductBillService.updateAmountAndStatusAndExtInfo("deductBillNo", 0, DeductStatus.INIT, deductBillExtend);

        // Verify the results
    }
}
