package cn.caijiajia.customercenter.customer.util;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * CustomerConvertUtil 单元测试
 * 测试覆盖的方法列表（共1个public方法 + 2个private方法通过public方法间接测试）：
 *
 * ✅ 客户信息转换（1个方法，10个测试）：
 * - convertToApplyInfoResp - 客户信息转换为申请信息 (10 tests)
 *   - 测试正常转换
 *   - 测试 null 输入
 *   - 测试部分字段为空
 *   - 测试身份证号推导性别
 *   - 测试收入计算逻辑（上下限都有、只有下限、只有上限、都没有）
 *   - 测试日期格式转换（正常格式、yyyyMMdd 格式、长期）
 *   - 测试联系人处理
 *   - 测试审核手机号处理
 *
 * ✅ 私有方法间接测试（2个private方法，通过public方法覆盖）：
 * - parseCardValidDate - 通过 convertToApplyInfoResp 测试覆盖
 * - parseDate - 通过 convertToApplyInfoResp 测试覆盖
 *
 * 总计测试数量：10个测试用例
 *
 * @author Claude Code
 * @date 2025/10/24
 */
public class CustomerConvertUtilTest extends BaseMockTest {

    // ============================== convertToApplyInfoResp 测试 ==============================

    @Test
    public void testConvertToApplyInfoResp_NullInput_ReturnNull() {
        UserApplyInfoResp result = CustomerConvertUtil.convertToApplyInfoResp(null);
        assertNull(result);
    }

    @Test
    public void testConvertToApplyInfoResp_Success() {
        CustomerInfoDto customer = toObject("mockData/customer/CustomerInfoDto.json", CustomerInfoDto.class);

        UserApplyInfoResp result = CustomerConvertUtil.convertToApplyInfoResp(customer);

        assertNotNull(result);
        assertEquals("test-uid-001", result.getUid());
        assertEquals("张三", result.getName());
        assertEquals("张三", result.getNameFiltered());
        assertEquals("440101199001011234", result.getIdentificationNo());
        assertEquals("13800138000", result.getMobile());
        assertEquals("本科", result.getAcademic());
        assertEquals("front-image-id", result.getIdCardFront());
        assertEquals("back-image-id", result.getIdCardBack());
        assertEquals("汉族", result.getNation());
        assertEquals("男", result.getSex());
        assertEquals("深圳市公安局", result.getIssueGroup());
        assertEquals("测试公司", result.getCompanyName());
        assertEquals("测试公司", result.getCompanyNameFiltered());
        assertEquals("已婚", result.getMarriage());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("HB", result.getChannel());

        // 验证收入计算：(5000 + 10000) / 2 = 7500
        assertEquals(Long.valueOf(7500), result.getIncome());
        assertEquals(Integer.valueOf(5000), result.getIncomeLowerLimit());
        assertEquals(Integer.valueOf(10000), result.getIncomeUpperLimit());

        // 验证地址信息
        assertEquals("科技园路1号", result.getAddress());
        assertEquals("广东省", result.getProvince());
        assertEquals("深圳市", result.getCity());
        assertEquals("南山区", result.getCountryTown());
        assertEquals("113.941234", result.getMeridian());
        assertEquals("22.543456", result.getParallel());
        assertEquals("广东省深圳市福田区", result.getResidentialAddress());
        assertEquals("福华路88号", result.getResidentialDetailAddress());
        assertEquals("宝安大道99号", result.getResidence());

        // 验证联系人信息
        assertEquals("李四", result.getCloseName());
        assertEquals("李四", result.getCloseNameFiltered());
        assertEquals("13900139000", result.getCloseMobile());
        assertEquals("父母", result.getCloseRelation());
        assertEquals("王五", result.getCommonName());
        assertEquals("王五", result.getCommonNameFiltered());
        assertEquals("13900139001", result.getCommonMobile());
        assertEquals("朋友", result.getCommonRelation());

        // 验证审核手机号
        assertEquals("13800138888", result.getAuditMobile());

        // 验证日期格式转换
        assertEquals("2020.01.01", result.getCardValidDateBegin());
        assertEquals("2030.12.31", result.getCardValidDateEnd());
        assertEquals("2020.01.01-2030.12.31", result.getCardValidDate());
        assertNotNull(result.getBirthday());
    }

    @Test
    public void testConvertToApplyInfoResp_InferGenderFromIdCard() {
        CustomerInfoDto customer = toObject("mockData/customer/CustomerInfoDto.json", CustomerInfoDto.class);
        // 身份证号倒数第二位为奇数，推导出性别为男
        customer.getCustomerMainDto().setCertificateNo("440101199001011237");
        customer.getCustomerMainDto().setCertificateType("身份证");

        UserApplyInfoResp result = CustomerConvertUtil.convertToApplyInfoResp(customer);

        assertEquals("男", result.getSex());
    }

    @Test
    public void testConvertToApplyInfoResp_InferGenderFemaleFromIdCard() {
        CustomerInfoDto customer = toObject("mockData/customer/CustomerInfoDto.json", CustomerInfoDto.class);
        // 身份证号倒数第二位为偶数，推导出性别为女
        customer.getCustomerMainDto().setCertificateNo("440101199001011228");
        customer.getCustomerMainDto().setCertificateType("身份证");

        UserApplyInfoResp result = CustomerConvertUtil.convertToApplyInfoResp(customer);

        assertEquals("女", result.getSex());
    }

    @Test
    public void testConvertToApplyInfoResp_IncomeLowerLimitOnly() {
        CustomerInfoDto customer = toObject("mockData/customer/CustomerInfoDto.json", CustomerInfoDto.class);
        customer.getCustomerMainDto().setIncomeLowerLimit(8000);
        customer.getCustomerMainDto().setIncomeUpperLimit(null);

        UserApplyInfoResp result = CustomerConvertUtil.convertToApplyInfoResp(customer);

        assertEquals(Long.valueOf(8000), result.getIncome());
        assertEquals(Integer.valueOf(8000), result.getIncomeLowerLimit());
        assertNull(result.getIncomeUpperLimit());
    }

    @Test
    public void testConvertToApplyInfoResp_IncomeUpperLimitOnly() {
        CustomerInfoDto customer = toObject("mockData/customer/CustomerInfoDto.json", CustomerInfoDto.class);
        customer.getCustomerMainDto().setIncomeLowerLimit(null);
        customer.getCustomerMainDto().setIncomeUpperLimit(12000);

        UserApplyInfoResp result = CustomerConvertUtil.convertToApplyInfoResp(customer);

        assertEquals(Long.valueOf(12000), result.getIncome());
        assertNull(result.getIncomeLowerLimit());
        assertEquals(Integer.valueOf(12000), result.getIncomeUpperLimit());
    }

    @Test
    public void testConvertToApplyInfoResp_NoIncome() {
        CustomerInfoDto customer = toObject("mockData/customer/CustomerInfoDto.json", CustomerInfoDto.class);
        customer.getCustomerMainDto().setIncomeLowerLimit(null);
        customer.getCustomerMainDto().setIncomeUpperLimit(null);

        UserApplyInfoResp result = CustomerConvertUtil.convertToApplyInfoResp(customer);

        assertNull(result.getIncome());
        assertNull(result.getIncomeLowerLimit());
        assertNull(result.getIncomeUpperLimit());
    }

    @Test
    public void testConvertToApplyInfoResp_DateFormatyyyyMMdd() {
        CustomerInfoDto customer = toObject("mockData/customer/CustomerInfoDto.json", CustomerInfoDto.class);
        // 使用 yyyyMMdd 格式
        customer.getCustomerMainDto().setCertificateValidFrom("20200101");
        customer.getCustomerMainDto().setCertificateValidTo("20301231");

        UserApplyInfoResp result = CustomerConvertUtil.convertToApplyInfoResp(customer);

        // 应该被转换为 yyyy.MM.dd 格式
        assertEquals("2020.01.01", result.getCardValidDateBegin());
        assertEquals("2030.12.31", result.getCardValidDateEnd());
        assertEquals("2020.01.01-2030.12.31", result.getCardValidDate());
    }

    @Test
    public void testConvertToApplyInfoResp_LongTermCertificate() {
        CustomerInfoDto customer = toObject("mockData/customer/CustomerInfoDto.json", CustomerInfoDto.class);
        // 长期有效证件
        customer.getCustomerMainDto().setCertificateValidFrom("2020.01.01");
        customer.getCustomerMainDto().setCertificateValidTo("长期");

        UserApplyInfoResp result = CustomerConvertUtil.convertToApplyInfoResp(customer);

        assertEquals("2020.01.01", result.getCardValidDateBegin());
        assertEquals("长期", result.getCardValidDateEnd());
        assertEquals("2020.01.01-长期", result.getCardValidDate());
    }

    @Test
    public void testConvertToApplyInfoResp_EmptyLists() {
        CustomerInfoDto customer = toObject("mockData/customer/CustomerInfoDto.json", CustomerInfoDto.class);
        customer.setCustomerChannelDtoList(null);
        customer.setCustomerAddressDtoList(null);
        customer.setCustomerContactDtoList(null);
        customer.setCustomerMobileDtoList(null);
        customer.getCustomerMainDto().setApplyAddress(null);
        customer.getCustomerMainDto().setResidenceAddress(null);

        UserApplyInfoResp result = CustomerConvertUtil.convertToApplyInfoResp(customer);

        assertNotNull(result);
        assertEquals("test-uid-001", result.getUid());
        assertNull(result.getChannel());
        assertNull(result.getCloseName());
        assertNull(result.getCommonName());
        assertNull(result.getAuditMobile());
        assertNull(result.getAddress());
        assertNull(result.getResidentialAddress());
        assertNull(result.getResidence());
    }
}
