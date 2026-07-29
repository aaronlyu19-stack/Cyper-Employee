package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.resp.JointRepayIncomeLoanDetail;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanDO;
import cn.caijiajia.loancore.dal.dao.domain.SubTermLogDO;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * desc: RepayMapperProxy.convertSubIncomeLoanMap 单元测试
 * @author 1+7
 * @date 2025/6/4 4:26 PM
 */
public class RepayMapperProxyTest {

    private RepayMapperProxy repayMapperProxy;

    @Before
    public void setUp() {
        repayMapperProxy = new RepayMapperProxy();
    }

    /**
     * TC01: 正常流程测试
     */
    @Test
    public void testConvertSubIncomeLoanMap_NormalCase() {

        SubLoanDO subLoanDO = new SubLoanDO();
        subLoanDO.setSubBillNo("SB1");
        subLoanDO.setAssetId("ASSET1");
        subLoanDO.setMainBillNo("MB1");

        SubLoanDO subLoanDO1 = new SubLoanDO();
        subLoanDO1.setSubBillNo("SB2");
        subLoanDO1.setAssetId("ASSET1");
        subLoanDO1.setMainBillNo("MB1");

        List<SubLoanDO> subLoanDOs = Lists.newArrayList(subLoanDO, subLoanDO1);

        SubTermLogDO termLog = mock(SubTermLogDO.class);
        when(termLog.getAdjustId()).thenReturn("ADJ1");
        when(termLog.getSubBillNo()).thenReturn("SB1");
        when(termLog.getTermId()).thenReturn("T1");
        when(termLog.getTermNo()).thenReturn(1);
        when(termLog.getPaidPrinAdjust()).thenReturn(199);

        SubTermLogDO termLog2 = mock(SubTermLogDO.class);
        when(termLog2.getAdjustId()).thenReturn("ADJ1");
        when(termLog2.getSubBillNo()).thenReturn("SB1");
        when(termLog2.getTermId()).thenReturn("T2");
        when(termLog2.getTermNo()).thenReturn(2);
        when(termLog2.getPaidPrinAdjust()).thenReturn(1);

        SubTermLogDO termLog3 = mock(SubTermLogDO.class);
        when(termLog3.getAdjustId()).thenReturn("ADJ2");
        when(termLog3.getSubBillNo()).thenReturn("SB2");
        when(termLog3.getTermId()).thenReturn("T21");
        when(termLog3.getTermNo()).thenReturn(1);
        when(termLog3.getPaidIntAdjust()).thenReturn(22);
        when(termLog3.getPaidPenAdjust()).thenReturn(1);

        List<SubTermLogDO> subTermLogs = Lists.newArrayList(termLog, termLog2, termLog3);

        // Act
        Map<String, Map<String, List<JointRepayIncomeLoanDetail>>> result = repayMapperProxy.convertSubIncomeLoanMap(subLoanDOs, subTermLogs);
        System.out.println(JSONObject.toJSONString(result));

        // Assert
        assertNotNull(result);
        assertTrue(result.containsKey("ADJ1"));
        Map<String, List<JointRepayIncomeLoanDetail>> innerMap = result.get("ADJ1");
        assertTrue(innerMap.containsKey("MB1"));
        List<JointRepayIncomeLoanDetail> loanDetails = innerMap.get("MB1");
        assertEquals(1, loanDetails.size());
        JointRepayIncomeLoanDetail detail = loanDetails.get(0);
        assertEquals("SB1", detail.getSubBillNo());
        assertEquals("ASSET1", detail.getSubAssetId());
        assertNotNull(detail.getRepayIncomeTermList());
        assertEquals(2, detail.getRepayIncomeTermList().size());
        assertEquals(199, (int) detail.getRepayIncomeTermList().get(0).getRepayPrincipal());
        assertEquals(199, (int) detail.getRepayIncomeTermList().get(0).getRepayAmount());
        assertEquals(200, (int) detail.getRepayPrincipal());
        assertEquals(200, (int) detail.getRepayAmount());



        assertTrue(result.containsKey("ADJ2"));
        innerMap = result.get("ADJ2");
        assertTrue(innerMap.containsKey("MB1"));
        loanDetails = innerMap.get("MB1");
        assertEquals(1, loanDetails.size());
        detail = loanDetails.get(0);
        assertEquals("SB2", detail.getSubBillNo());
        assertEquals("ASSET1", detail.getSubAssetId());
        assertNotNull(detail.getRepayIncomeTermList());
        assertEquals(1, detail.getRepayIncomeTermList().size());
        assertEquals(22, (int) detail.getRepayIncomeTermList().get(0).getRepayInterest());
        assertEquals(1, (int) detail.getRepayIncomeTermList().get(0).getRepayPen());
        assertEquals(23, (int) detail.getRepayIncomeTermList().get(0).getRepayAmount());
        assertEquals(23, (int) detail.getRepayAmount());
    }

    /**
     * TC02: extBizOrderIdList 为 null
     */
    @Test
    public void testConvertSubIncomeLoanMap_ExtBizOrderIdListNull() {
        Map<String, Map<String, List<JointRepayIncomeLoanDetail>>> result = repayMapperProxy.convertSubIncomeLoanMap(new ArrayList<>(), new ArrayList<>());
        assertTrue(result.isEmpty());
    }

    /**
     * TC03: subLoanDOs 为 null
     */
    @Test
    public void testConvertSubIncomeLoanMap_SubLoanDOsNull() {
        List<String> extBizOrderIdList = Collections.singletonList("ADJ1");
        Map<String, Map<String, List<JointRepayIncomeLoanDetail>>> result = repayMapperProxy.convertSubIncomeLoanMap(null, new ArrayList<>());
        assertTrue(result.isEmpty());
    }

    /**
     * TC04: subTermLogs 为 null
     */
    @Test
    public void testConvertSubIncomeLoanMap_SubTermLogsNull() {
        List<String> extBizOrderIdList = Collections.singletonList("ADJ1");

        SubLoanDO subLoanDO = new SubLoanDO();
        subLoanDO.setSubBillNo("SB1");
        subLoanDO.setAssetId("ASSET1");
        subLoanDO.setMainBillNo("MB1");

        List<SubLoanDO> subLoanDOs = Collections.singletonList(subLoanDO);

        Map<String, Map<String, List<JointRepayIncomeLoanDetail>>> result = repayMapperProxy.convertSubIncomeLoanMap(subLoanDOs, null);

        assertTrue(result.isEmpty());
    }

    /**
     * TC05: subTermLogs 中无匹配 adjustId
     */
    @Test
    public void testConvertSubIncomeLoanMap_NoMatchingAdjustId() {
        List<String> extBizOrderIdList = Collections.singletonList("ADJ1");

        SubLoanDO subLoanDO = new SubLoanDO();
        subLoanDO.setSubBillNo("SB1");
        subLoanDO.setAssetId("ASSET1");
        subLoanDO.setMainBillNo("MB1");

        List<SubLoanDO> subLoanDOs = Collections.singletonList(subLoanDO);

        SubTermLogDO termLog = mock(SubTermLogDO.class);
        when(termLog.getAdjustId()).thenReturn("ADJ2"); // 不匹配
        when(termLog.getSubBillNo()).thenReturn("SB1");

        List<SubTermLogDO> subTermLogs = Collections.singletonList(termLog);

        Map<String, Map<String, List<JointRepayIncomeLoanDetail>>> result = repayMapperProxy.convertSubIncomeLoanMap(subLoanDOs, subTermLogs);

        assertNotNull(result);
        assertFalse(result.containsKey("ADJ1"));
    }

    /**
     * TC06: subTermLogs 中有多个相同 adjustId 和 subBillNo 的记录
     */
    @Test
    public void testConvertSubIncomeLoanMap_MultipleTermLogs() {
        List<String> extBizOrderIdList = Collections.singletonList("ADJ1");

        SubLoanDO subLoanDO = new SubLoanDO();
        subLoanDO.setSubBillNo("SB1");
        subLoanDO.setAssetId("ASSET1");
        subLoanDO.setMainBillNo("MB1");

        List<SubLoanDO> subLoanDOs = Collections.singletonList(subLoanDO);

        SubTermLogDO termLog1 = mock(SubTermLogDO.class);
        when(termLog1.getAdjustId()).thenReturn("ADJ1");
        when(termLog1.getSubBillNo()).thenReturn("SB1");
        when(termLog1.getTermId()).thenReturn("T1");
        when(termLog1.getTermNo()).thenReturn(1);

        SubTermLogDO termLog2 = mock(SubTermLogDO.class);
        when(termLog2.getAdjustId()).thenReturn("ADJ1");
        when(termLog2.getSubBillNo()).thenReturn("SB1");
        when(termLog2.getTermId()).thenReturn("T2");
        when(termLog2.getTermNo()).thenReturn(2);

        List<SubTermLogDO> subTermLogs = Arrays.asList(termLog1, termLog2);

        Map<String, Map<String, List<JointRepayIncomeLoanDetail>>> result = repayMapperProxy.convertSubIncomeLoanMap(subLoanDOs, subTermLogs);

        assertNotNull(result);
        List<JointRepayIncomeLoanDetail> innerMap = result.get("ADJ1").get("MB1");
        JointRepayIncomeLoanDetail detail = innerMap.get(0);
        assertNotNull(detail.getRepayIncomeTermList());
        assertEquals(2, detail.getRepayIncomeTermList().size());
    }

    /**
     * TC07: subLoanDOs 中包含多个相同 mainBillNo 的借据
     */
    @Test
    public void testConvertSubIncomeLoanMap_MultipleSubLoansWithSameMainBillNo() {
        List<String> extBizOrderIdList = Collections.singletonList("ADJ1");

        SubLoanDO subLoanDO1 = new SubLoanDO();
        subLoanDO1.setSubBillNo("SB1");
        subLoanDO1.setAssetId("ASSET1");
        subLoanDO1.setMainBillNo("MB1");

        SubLoanDO subLoanDO2 = new SubLoanDO();
        subLoanDO2.setSubBillNo("SB2");
        subLoanDO2.setAssetId("ASSET2");
        subLoanDO2.setMainBillNo("MB1");

        List<SubLoanDO> subLoanDOs = Arrays.asList(subLoanDO1, subLoanDO2);

        SubTermLogDO termLog1 = mock(SubTermLogDO.class);
        when(termLog1.getAdjustId()).thenReturn("ADJ1");
        when(termLog1.getSubBillNo()).thenReturn("SB1");
        when(termLog1.getTermId()).thenReturn("T1");
        when(termLog1.getTermNo()).thenReturn(1);

        SubTermLogDO termLog2 = mock(SubTermLogDO.class);
        when(termLog2.getAdjustId()).thenReturn("ADJ1");
        when(termLog2.getSubBillNo()).thenReturn("SB2");
        when(termLog2.getTermId()).thenReturn("T2");
        when(termLog2.getTermNo()).thenReturn(2);

        List<SubTermLogDO> subTermLogs = Arrays.asList(termLog1, termLog2);

        Map<String, Map<String, List<JointRepayIncomeLoanDetail>>> result = repayMapperProxy.convertSubIncomeLoanMap(subLoanDOs, subTermLogs);

        assertNotNull(result);
        List<JointRepayIncomeLoanDetail> innerMap = result.get("ADJ1").get("MB1");
        assertEquals(2, innerMap.size());
    }
}
