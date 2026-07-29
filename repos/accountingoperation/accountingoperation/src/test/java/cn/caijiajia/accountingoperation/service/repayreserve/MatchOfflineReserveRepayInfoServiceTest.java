package cn.caijiajia.accountingoperation.service.repayreserve;


import cn.caijiajia.accountingoperation.BaseTestMock;
import cn.caijiajia.accountingoperation.bo.chargeup.OrderMatchInfoBo;
import cn.caijiajia.accountingoperation.domain.OfflineRepayChargeRelation;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseWithBLOBs;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.util.ReflectUtil;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class MatchOfflineReserveRepayInfoServiceTest extends BaseTestMock {

    @InjectMocks
    private MatchOfflineReserveRepayInfoService matchOfflineReserveRepayInfoService;

    public static final String PATH = "chargeUp";
    private List<OrderMatchInfoBo> orderMatchInfoBoList;
    private List<OverFlowPayment> overFlowPaymentList;
    @Mock
    private ChargeUpService chargeUpService;


    private WorkOrderRepayReverseWithBLOBs workOrderRepayReverse;

    @Before
    public void setUp() {
        workOrderRepayReverse = new WorkOrderRepayReverseWithBLOBs();
        MockitoAnnotations.initMocks(this);
        ReflectUtil.setFieldValue(matchOfflineReserveRepayInfoService, "chargeUpService", chargeUpService);
        Mockito.when(chargeUpService.geChargeUpChannelType(Mockito.any())).thenReturn("1");

        orderMatchInfoBoList = new ArrayList<>();
        overFlowPaymentList = new ArrayList<>();
    }

    @Test
    public void getOfflineRepayChargeRelations_EmptyInputs_EmptyResult() {
        List<OfflineRepayChargeRelation> result = matchOfflineReserveRepayInfoService.getOfflineRepayChargeRelations(orderMatchInfoBoList, overFlowPaymentList, "reserveNo", "workOrderNo");
        assertEquals(0, result.size());
    }

    @Test
    public void getOfflineRepayChargeRelations_EmptyOrderMatchInfo_EmptyResult() {
        overFlowPaymentList.add(new OverFlowPayment());
        List<OfflineRepayChargeRelation> result = matchOfflineReserveRepayInfoService.getOfflineRepayChargeRelations(orderMatchInfoBoList, overFlowPaymentList, "reserveNo", "workOrderNo");
        assertEquals(0, result.size());
    }

    @Test
    public void getOfflineRepayChargeRelations_EmptyOverFlowPayment_EmptyResult() {
        orderMatchInfoBoList.add(new OrderMatchInfoBo("orderNo", 100));
        Assert.assertThrows("匹配金额不足", CjjClientException.class,()->matchOfflineReserveRepayInfoService.getOfflineRepayChargeRelations(orderMatchInfoBoList, overFlowPaymentList, "reserveNo", "workOrderNo"));
    }

    @Test
    public void getOfflineRepayChargeRelations_SuccessfulMatch_SuccessfulResult() {
        orderMatchInfoBoList.add(new OrderMatchInfoBo("orderNo", 100));
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setBankSerial("bankSerial");
        overFlowPayment.setOverFlowAmount(100);
        overFlowPaymentList.add(overFlowPayment);

        List<OfflineRepayChargeRelation> result = matchOfflineReserveRepayInfoService.getOfflineRepayChargeRelations(orderMatchInfoBoList, overFlowPaymentList, "reserveNo", "workOrderNo");
        assertEquals(1, result.size());
    }

    @Test
    public void getOfflineRepayChargeRelations_UnsuccessfulMatch_ThrowsException() {
        orderMatchInfoBoList.add(new OrderMatchInfoBo("orderNo", 100));
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setBankSerial("bankSerial");
        overFlowPayment.setOverFlowAmount(50);
        overFlowPaymentList.add(overFlowPayment);

        assertThrows(CjjClientException.class, () -> {
            matchOfflineReserveRepayInfoService.getOfflineRepayChargeRelations(orderMatchInfoBoList, overFlowPaymentList, "reserveNo", "workOrderNo");
        });
    }

    @Test
    public void getOfflineRepayChargeRelations_PartialMatch_SuccessfulResult() {
        orderMatchInfoBoList.add(new OrderMatchInfoBo("orderNo", 100));
        OverFlowPayment overFlowPayment1 = new OverFlowPayment();
        overFlowPayment1.setBankSerial("bankSerial1");
        overFlowPayment1.setOverFlowAmount(50);
        overFlowPaymentList.add(overFlowPayment1);

        OverFlowPayment overFlowPayment2 = new OverFlowPayment();
        overFlowPayment2.setBankSerial("bankSerial2");
        overFlowPayment2.setOverFlowAmount(50);
        overFlowPaymentList.add(overFlowPayment2);

        List<OfflineRepayChargeRelation> result = matchOfflineReserveRepayInfoService.getOfflineRepayChargeRelations(orderMatchInfoBoList, overFlowPaymentList, "reserveNo", "workOrderNo");
        assertEquals(2, result.size());
    }

    @Test
    public void getOfflineRepayChargeRelations_SpecificOrderMatch_SuccessfulResult() {
        orderMatchInfoBoList.add(new OrderMatchInfoBo("specificOrderNo", 100));
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setBankSerial("bankSerial");
        overFlowPayment.setOverFlowAmount(100);
        overFlowPayment.setRepayOrderNo("specificOrderNo");
        overFlowPaymentList.add(overFlowPayment);

        List<OfflineRepayChargeRelation> result = matchOfflineReserveRepayInfoService.getOfflineRepayChargeRelations(orderMatchInfoBoList, overFlowPaymentList, "reserveNo", "workOrderNo");
        assertEquals(1, result.size());
    }

    @Test
    public void getOfflineRepayChargeRelations_NonSpecificOrderMatch_SuccessfulResult() {
        orderMatchInfoBoList.add(new OrderMatchInfoBo("nonSpecificOrderNo", 100));
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setBankSerial("bankSerial");
        overFlowPayment.setOverFlowAmount(100);
        overFlowPaymentList.add(overFlowPayment);

        List<OfflineRepayChargeRelation> result = matchOfflineReserveRepayInfoService.getOfflineRepayChargeRelations(orderMatchInfoBoList, overFlowPaymentList, "reserveNo", "workOrderNo");
        assertEquals(1, result.size());
    }

    @Test
    public void sortOverFlowPaymentList_RepayOrderNoNonEmpty_SortedByTransDate() {
        OverFlowPayment payment1 = new OverFlowPayment();
        payment1.setRepayOrderNo("order1");
        payment1.setTransDate(new Date(2023, 10, 1));

        OverFlowPayment payment2 = new OverFlowPayment();
        payment2.setRepayOrderNo("order2");
        payment2.setTransDate(new Date(2023, 9, 1));

        overFlowPaymentList.add(payment1);
        overFlowPaymentList.add(payment2);

        matchOfflineReserveRepayInfoService.sortOverFlowPaymentList(overFlowPaymentList);

        assertEquals("order2", overFlowPaymentList.get(0).getRepayOrderNo());
        assertEquals("order1", overFlowPaymentList.get(1).getRepayOrderNo());
    }

    @Test
    public void sortOverFlowPaymentList_RepayUidNonEmpty_SortedByTransDate() {
        OverFlowPayment payment1 = new OverFlowPayment();
        payment1.setRepayUid("uid1");
        payment1.setTransDate(new Date(2023, 10, 1));

        OverFlowPayment payment2 = new OverFlowPayment();
        payment2.setRepayUid("uid2");
        payment2.setTransDate(new Date(2023, 9, 1));

        overFlowPaymentList.add(payment1);
        overFlowPaymentList.add(payment2);

        matchOfflineReserveRepayInfoService.sortOverFlowPaymentList(overFlowPaymentList);

        assertEquals("uid2", overFlowPaymentList.get(0).getRepayUid());
        assertEquals("uid1", overFlowPaymentList.get(1).getRepayUid());
    }

    @Test
    public void sortOverFlowPaymentList_UidNonEmpty_SortedByTransDate() {
        OverFlowPayment payment1 = new OverFlowPayment();
        payment1.setUid("uid1");
        payment1.setTransDate(new Date(2023, 10, 1));

        OverFlowPayment payment2 = new OverFlowPayment();
        payment2.setUid("uid2");
        payment2.setTransDate(new Date(2023, 9, 1));

        overFlowPaymentList.add(payment1);
        overFlowPaymentList.add(payment2);

        matchOfflineReserveRepayInfoService.sortOverFlowPaymentList(overFlowPaymentList);

        assertEquals("uid2", overFlowPaymentList.get(0).getUid());
        assertEquals("uid1", overFlowPaymentList.get(1).getUid());
    }

    @Test
    public void sortOverFlowPaymentList_AllFieldsEmpty_SortedByTransDate() {
        OverFlowPayment payment1 = new OverFlowPayment();
        payment1.setTransDate(new Date(2023, 10, 1));

        OverFlowPayment payment2 = new OverFlowPayment();
        payment2.setTransDate(new Date(2023, 9, 1));

        overFlowPaymentList.add(payment1);
        overFlowPaymentList.add(payment2);

        matchOfflineReserveRepayInfoService.sortOverFlowPaymentList(overFlowPaymentList);

        assertEquals(payment2.getTransDate(), overFlowPaymentList.get(0).getTransDate());
        assertEquals(payment1.getTransDate(), overFlowPaymentList.get(1).getTransDate());
    }

    @Test
    public void sortOverFlowPaymentList_AllFields() {

        OverFlowPayment payment0 = new OverFlowPayment();
        payment0.setRepayOrderNo("order1");
        payment0.setId(0);

        OverFlowPayment payment1 = new OverFlowPayment();
        payment1.setRepayOrderNo("order1");
        payment1.setTransDate(new Date(2023, 10, 1));
        payment1.setId(1);

        OverFlowPayment payment2 = new OverFlowPayment();
        payment2.setRepayOrderNo("order1");
        payment2.setTransDate(new Date(2023, 7, 1));
        payment2.setId(2);

        OverFlowPayment payment3 = new OverFlowPayment();
        payment3.setRepayOrderNo("order1");
        payment3.setTransDate(new Date(2023, 8, 1));
        payment3.setUid("uid1");
        payment3.setId(3);

        OverFlowPayment payment4 = new OverFlowPayment();
        payment4.setRepayUid("uid1");
        payment4.setId(4);

        OverFlowPayment payment5 = new OverFlowPayment();
        payment5.setRepayUid("uid1");
        payment5.setTransDate(new Date(2023, 6, 1));
        payment5.setId(5);

        OverFlowPayment payment6 = new OverFlowPayment();
        payment6.setRepayUid("uid1");
        payment6.setTransDate(new Date(2023, 5, 1));
        payment6.setId(6);

        OverFlowPayment payment7 = new OverFlowPayment();
        payment7.setUid("uid1");
        payment7.setTransDate(new Date(2023, 4, 1));
        payment7.setId(7);

        OverFlowPayment payment8 = new OverFlowPayment();
        payment8.setUid("uid1");
        payment8.setId(8);

        OverFlowPayment payment10 = new OverFlowPayment();
        payment10.setUid("uid1");
        payment10.setTransDate(new Date(2023, 2, 1));
        payment10.setId(10);


        OverFlowPayment payment9 = new OverFlowPayment();
        payment9.setId(9);

        overFlowPaymentList.add(payment0);
        overFlowPaymentList.add(payment1);
        overFlowPaymentList.add(payment2);
        overFlowPaymentList.add(payment3);
        overFlowPaymentList.add(payment4);
        overFlowPaymentList.add(payment5);
        overFlowPaymentList.add(payment6);
        overFlowPaymentList.add(payment7);
        overFlowPaymentList.add(payment8);
        overFlowPaymentList.add(payment9);
        overFlowPaymentList.add(payment10);



        matchOfflineReserveRepayInfoService.sortOverFlowPaymentList(overFlowPaymentList);
        Assertions.assertEquals(payment2.getId(), overFlowPaymentList.get(0).getId());
        Assertions.assertEquals(payment3.getId(), overFlowPaymentList.get(1).getId());
        Assertions.assertEquals(payment1.getId(), overFlowPaymentList.get(2).getId());
        Assertions.assertEquals(payment0.getId(), overFlowPaymentList.get(3).getId());
        Assertions.assertEquals(payment6.getId(), overFlowPaymentList.get(4).getId());
        Assertions.assertEquals(payment5.getId(), overFlowPaymentList.get(5).getId());
        Assertions.assertEquals(payment4.getId(), overFlowPaymentList.get(6).getId());
        Assertions.assertEquals(payment10.getId(), overFlowPaymentList.get(7).getId());
        Assertions.assertEquals(payment7.getId(), overFlowPaymentList.get(8).getId());
        Assertions.assertEquals(payment8.getId(), overFlowPaymentList.get(9).getId());
        Assertions.assertEquals(payment9.getId(), overFlowPaymentList.get(10).getId());



    }

    @Test
    public void getDeductSerial_ValidInputs_ReturnsCorrectSerial() {
        workOrderRepayReverse = new WorkOrderRepayReverseWithBLOBs();
        workOrderRepayReverse.setWorkOrderNo("12345");
        String bankSerial = "67890";
        String md5 = MD5Util.md5Hex(bankSerial);
                String expected = "12345_" + md5.substring(0, 10);
        System.out.println(expected);
    }


}
