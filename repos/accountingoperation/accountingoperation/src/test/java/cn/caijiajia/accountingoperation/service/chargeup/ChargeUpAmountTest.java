package cn.caijiajia.accountingoperation.service.chargeup;


import cn.caijiajia.accountingoperation.BaseTestMock;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.hutool.core.util.ReflectUtil;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import jodd.util.StringUtil;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;

public class ChargeUpAmountTest extends BaseTestMock {

    @InjectMocks
    private ExcelUtil excelUtil;

    @Spy
    private OverFlowPaymentService overFlowPaymentService;

    @Spy
    private TnqBillClientProxy tnqBillClientProxy;

    @Mock
    private TnqBillClientV2 billClientV2;

    public static final String PATH = "chargeUp";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        ReflectUtil.setFieldValue(excelUtil, "tnqBillClientProxy", tnqBillClientProxy);
        ReflectUtil.setFieldValue(excelUtil, "overFlowPaymentService", overFlowPaymentService);
        ReflectUtil.setFieldValue(tnqBillClientProxy, "billClientV2", billClientV2);
    }

    /**
     * 摘要过长
     */
    @Test
    public void getAbstr_SummaryTooLong_ReturnsEmptyString() {
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loadTestObj(PATH, "tnq_order.json", TnqBillRespFeignV2.class);
        Mockito.when(billClientV2.tnqBillV2(any())).thenReturn(tnqBillRespFeignV2);

        StringBuilder errorMsg = new StringBuilder();
        String abstrObj = StringUtil.repeat("a", 201); // 201个字符的字符串
        String result = excelUtil.getAbstr(abstrObj, errorMsg, 100);
        assertEquals("", result);
        assertEquals(" 摘要太长", errorMsg.toString());
    }

    /**
     * 摘要正常
     */
    @Test
    public void getAbstr_not_SummaryTooLong_ReturnsEmptyString() {
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loadTestObj(PATH, "tnq_order.json", TnqBillRespFeignV2.class);
        Mockito.when(billClientV2.tnqBillV2(any())).thenReturn(null);

        StringBuilder errorMsg = new StringBuilder();
        String abstrObj = StringUtil.repeat("a", 200); // 200个字符的字符串
        String result = excelUtil.getAbstr(abstrObj, errorMsg, 100);
        assertEquals(abstrObj, result);
        assertEquals("", errorMsg.toString());
    }

    /**
     * 订单不存在
     */
    @Test
    public void getAbstr_RepayOrderNoNotFound_ReturnsAbstrObj() {
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loadTestObj(PATH, "tnq_order.json", TnqBillRespFeignV2.class);
        Mockito.when(billClientV2.tnqBillV2(any())).thenReturn(null);

        StringBuilder errorMsg = new StringBuilder();
        String abstrObj = "123_a"; // 200个字符的字符串
        String result = excelUtil.getAbstr(abstrObj, errorMsg, 100);
        assertEquals(abstrObj, result);
        assertEquals(" 订单不存在", errorMsg.toString());
    }

    /**
     * 挂账金额大于指定订单总待还
     */
    @Test
    public void getAbstr_TransAmountGreaterUnpaidAmt_ReturnsAbstrObj() {
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loadTestObj(PATH, "tnq_order.json", TnqBillRespFeignV2.class);
        Mockito.when(billClientV2.tnqBillV2(any())).thenReturn(tnqBillRespFeignV2);

        StringBuilder errorMsg = new StringBuilder();
        String abstrObj = "123_a";

        String result = excelUtil.getAbstr(abstrObj, errorMsg, 101);
        assertEquals(abstrObj, result);
        assertEquals(" 该笔流水挂账金额大于指定订单总待还", errorMsg.toString());
    }

    /**
     * 挂账金额小于等于指定订单总待还
     */
    @Test
    public void getAbstr_TransAmountLessOrEqualUnpaidAmt_ReturnsAbstrObj() {
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loadTestObj(PATH, "tnq_order.json", TnqBillRespFeignV2.class);
        Mockito.when(billClientV2.tnqBillV2(any())).thenReturn(tnqBillRespFeignV2);

        StringBuilder errorMsg = new StringBuilder();
        String abstrObj = "123_1";

        String result = excelUtil.getAbstr(abstrObj, errorMsg, 100);
        assertEquals(abstrObj, result);
        assertEquals("", errorMsg.toString());
    }
}
