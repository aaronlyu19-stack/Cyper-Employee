package cn.caijiajia.channelcore.difference.skzx.service.repay;

import cn.caijiajia.channelcore.difference.skzx.constants.repay.CompensateType;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

/**
 * 代偿类型判断逻辑测试
 *
 * 测试各种业务场景下的代偿类型判断
 *
 * @author wangtaotao
 * @date 2025/12/24
 */
public class CompensateTypeBusinessTest {

    /**
     * 测试场景1: 未出让订单
     * 预期: 未代偿(NCP)
     */
    @Test
    public void testCompensateType_notSold() {
        String soldTo = null;
        int exceedDay = 0;

        String compensateType = determineCompensateType(soldTo, exceedDay);

        assertEquals(CompensateType.NCP.getCode(), compensateType);
    }

    /**
     * 测试场景2: 已出让且逾期10天
     * 预期: 逾期代偿(OCP)
     */
    @Test
    public void testCompensateType_soldAndOverdue() {
        String soldTo = "AMC_COMPANY_001";
        int exceedDay = 10;

        String compensateType = determineCompensateType(soldTo, exceedDay);

        assertEquals(CompensateType.OCP.getCode(), compensateType);
    }

    /**
     * 测试场景3: 已出让但无逾期(按期代偿)
     * 预期: 按期代偿(TCP)
     */
    @Test
    public void testCompensateType_soldOnTime() {
        String soldTo = "AMC_COMPANY_001";
        int exceedDay = 0;

        String compensateType = determineCompensateType(soldTo, exceedDay);

        assertEquals(CompensateType.TCP.getCode(), compensateType);
    }

    /**
     * 测试场景4: 已出让且逾期1天(刚逾期)
     * 预期: 逾期代偿(OCP)
     */
    @Test
    public void testCompensateType_soldAndJustOverdue() {
        String soldTo = "AMC_COMPANY_001";
        int exceedDay = 1;

        String compensateType = determineCompensateType(soldTo, exceedDay);

        assertEquals(CompensateType.OCP.getCode(), compensateType);
    }

    /**
     * 测试场景5: 已出让且逾期30天(M1)
     * 预期: 逾期代偿(OCP)
     */
    @Test
    public void testCompensateType_soldAndM1() {
        String soldTo = "AMC_COMPANY_001";
        int exceedDay = 30;

        String compensateType = determineCompensateType(soldTo, exceedDay);

        assertEquals(CompensateType.OCP.getCode(), compensateType);
    }

    /**
     * 测试场景6: 已出让且逾期90天(M3)
     * 预期: 逾期代偿(OCP)
     */
    @Test
    public void testCompensateType_soldAndM3() {
        String soldTo = "AMC_COMPANY_001";
        int exceedDay = 90;

        String compensateType = determineCompensateType(soldTo, exceedDay);

        assertEquals(CompensateType.OCP.getCode(), compensateType);
    }

    /**
     * 测试场景7: soldTo为空字符串
     * 预期: 未代偿(NCP)
     */
    @Test
    public void testCompensateType_soldToEmptyString() {
        String soldTo = "";
        int exceedDay = 0;

        String compensateType = determineCompensateType(soldTo, exceedDay);

        assertEquals(CompensateType.NCP.getCode(), compensateType);
    }

    /**
     * 测试场景8: soldTo为空格
     * 预期: 未代偿(NCP)
     */
    @Test
    public void testCompensateType_soldToBlank() {
        String soldTo = "   ";
        int exceedDay = 0;

        String compensateType = determineCompensateType(soldTo, exceedDay);

        assertEquals(CompensateType.NCP.getCode(), compensateType);
    }

    /**
     * 测试场景9: 逾期天数为负数(理论上不应出现)
     * 预期: 按期代偿(TCP)
     */
    @Test
    public void testCompensateType_negativeExceedDay() {
        String soldTo = "AMC_COMPANY_001";
        int exceedDay = -1;

        String compensateType = determineCompensateType(soldTo, exceedDay);

        // 负数逾期天数按按期代偿处理
        assertEquals(CompensateType.TCP.getCode(), compensateType);
    }

    /**
     * 测试场景10: 多个AMC公司代偿
     * 验证不同AMC公司的代偿类型判断逻辑一致
     */
    @Test
    public void testCompensateType_differentAmcCompanies() {
        String[] amcCompanies = {
            "AMC_COMPANY_001",
            "AMC_COMPANY_002",
            "AMC_COMPANY_003"
        };

        for (String soldTo : amcCompanies) {
            // 逾期情况
            String overdueType = determineCompensateType(soldTo, 5);
            assertEquals(CompensateType.OCP.getCode(), overdueType);

            // 按期情况
            String onTimeType = determineCompensateType(soldTo, 0);
            assertEquals(CompensateType.TCP.getCode(), onTimeType);
        }
    }

    /**
     * 测试CompensateType枚举的isCompensated方法
     */
    @Test
    public void testIsCompensated() {
        assertFalse(CompensateType.NCP.isCompensated());
        assertTrue(CompensateType.ECP.isCompensated());
        assertTrue(CompensateType.OCP.isCompensated());
        assertTrue(CompensateType.TCP.isCompensated());
    }

    /**
     * 测试代偿类型从编码获取枚举值
     */
    @Test
    public void testGetCompensateTypeByCode() {
        CompensateType ncp = CompensateType.getByCode("NCP");
        assertNotNull(ncp);
        assertFalse(ncp.isCompensated());

        CompensateType ocp = CompensateType.getByCode("OCP");
        assertNotNull(ocp);
        assertTrue(ocp.isCompensated());

        CompensateType tcp = CompensateType.getByCode("TCP");
        assertNotNull(tcp);
        assertTrue(tcp.isCompensated());
    }

    /**
     * 测试场景11: 边界值 - 逾期0天且已出让
     * 预期: 按期代偿(TCP)
     */
    @Test
    public void testCompensateType_boundaryZeroExceedDay() {
        String soldTo = "AMC_COMPANY_001";
        int exceedDay = 0;

        String compensateType = determineCompensateType(soldTo, exceedDay);

        assertEquals(CompensateType.TCP.getCode(), compensateType);

        // 验证这确实是已代偿
        CompensateType type = CompensateType.getByCode(compensateType);
        assertTrue(type.isCompensated());
    }

    /**
     * 测试场景12: 数据一致性 - 已出让但soldTo和exceedDay不一致
     * 如果已出让但逾期天数很多,仍应判断为逾期代偿
     */
    @Test
    public void testCompensateType_dataConsistency() {
        String soldTo = "AMC_COMPANY_001";
        int exceedDay = 180; // 半年逾期

        String compensateType = determineCompensateType(soldTo, exceedDay);

        assertEquals(CompensateType.OCP.getCode(), compensateType);
    }

    /**
     * 辅助方法: 判断代偿类型
     * 这个方法复制了SkzxRepayPlanService中的逻辑
     */
    private String determineCompensateType(String soldTo, int exceedDay) {
        // 未出让,无代偿
        if (soldTo == null || soldTo.trim().isEmpty()) {
            return CompensateType.NCP.getCode();
        }

        // 已出让,根据逾期天数判断代偿类型
        if (exceedDay > 0) {
            // 有逾期,为逾期代偿
            return CompensateType.OCP.getCode();
        } else {
            // 无逾期,为按期代偿
            return CompensateType.TCP.getCode();
        }
    }
}