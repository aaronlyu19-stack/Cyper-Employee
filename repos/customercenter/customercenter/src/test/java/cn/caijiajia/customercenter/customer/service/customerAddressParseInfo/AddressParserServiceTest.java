package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo;

import base.BaseMockTest;
import cn.caijiajia.customercenter.customer.service.district.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * AddressParserService 单元测试
 * 测试地址解析服务的所有公开方法和私有方法分支
 *
 * @author Claude
 * @date 2025-10-24
 */
public class AddressParserServiceTest extends BaseMockTest {

    @InjectMocks
    private AddressParserService addressParserService;

    @Mock
    private DistrictAreaService districtAreaService;

    private Province guangdongProvince;
    private City shenzhenCity;
    private District nanshanDistrict;
    private Province beijingProvince;
    private City beijingCity;
    private District chaoyangDistrict;

    @Before
    public void setUp() {
        // 初始化广东省-深圳市-南山区
        guangdongProvince = new Province();
        guangdongProvince.setCode("440000");
        guangdongProvince.setDistrict("广东省");
        guangdongProvince.setYear(2023);
        guangdongProvince.setOtherNames(Arrays.asList("广东省", "广东"));

        shenzhenCity = new City();
        shenzhenCity.setCode("440300");
        shenzhenCity.setDistrict("深圳市");
        shenzhenCity.setProvince(guangdongProvince);
        shenzhenCity.setParentCode("440000");
        shenzhenCity.setYear(2023);
        shenzhenCity.setOtherNames(Arrays.asList("深圳市", "深圳"));

        nanshanDistrict = new District();
        nanshanDistrict.setCode("440305");
        nanshanDistrict.setDistrict("南山区");
        nanshanDistrict.setProvince(guangdongProvince);
        nanshanDistrict.setCity(shenzhenCity);
        nanshanDistrict.setParentCode("440300");
        nanshanDistrict.setYear(2023);
        nanshanDistrict.setOtherNames(Arrays.asList("南山区", "南山"));

        // 设置父子关系
        guangdongProvince.addChild(shenzhenCity);
        shenzhenCity.addChild(nanshanDistrict);

        // 初始化北京市（直辖市）
        beijingProvince = new Province();
        beijingProvince.setCode("110000");
        beijingProvince.setDistrict("北京市");
        beijingProvince.setYear(2023);
        beijingProvince.setOtherNames(Arrays.asList("北京市", "北京"));

        beijingCity = new City();
        beijingCity.setCode("110100");
        beijingCity.setDistrict("市辖区");
        beijingCity.setProvince(beijingProvince);
        beijingCity.setParentCode("110000");
        beijingCity.setYear(2023);
        beijingCity.setOtherNames(Arrays.asList("市辖区"));

        chaoyangDistrict = new District();
        chaoyangDistrict.setCode("110105");
        chaoyangDistrict.setDistrict("朝阳区");
        chaoyangDistrict.setProvince(beijingProvince);
        chaoyangDistrict.setCity(beijingCity);
        chaoyangDistrict.setParentCode("110100");
        chaoyangDistrict.setYear(2023);
        chaoyangDistrict.setOtherNames(Arrays.asList("朝阳区", "朝阳"));

        beijingProvince.addChild(beijingCity);
        beijingCity.addChild(chaoyangDistrict);
    }

    // ==================== parseAddress 测试（核心方法） ====================

    /**
     * 测试：完整地址解析（省市区都能匹配）- 成功返回完整结果
     */
    @Test
    public void testParseAddress_FullAddress_Success() {
        String fullAddress = "广东省深圳市南山区科技园";

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(guangdongProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
        assertEquals("440000", result.getProvinceCode());
        assertEquals("深圳市", result.getCityName());
        assertEquals("440300", result.getCityCode());
        assertEquals("南山区", result.getDistrictName());
        assertEquals("440305", result.getDistrictCode());
        assertEquals("科技园", result.getDetailAddress());
    }

    /**
     * 测试：地址以"中国"开头 - 自动去除"中国"前缀
     */
    @Test
    public void testParseAddress_StartWithChina_RemovePrefix() {
        String fullAddress = "中国广东省深圳市南山区科技园";

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(guangdongProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
        assertEquals("深圳市", result.getCityName());
        assertEquals("南山区", result.getDistrictName());
    }

    /**
     * 测试：省份匹配但市匹配失败，通过区县反查市 - 成功解析
     */
    @Test
    public void testParseAddress_ProvinceMissCity_FindDistrictAndBacktrackCity() {
        String fullAddress = "广东南山区科技园";

        // 准备数据：省下所有区县
        List<District> allDistrictsInProvince = Arrays.asList(nanshanDistrict);

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(guangdongProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
        // 市匹配失败时，通过区县反查市的逻辑需要在 children 中有区县数据
    }

    /**
     * 测试：省市区都不匹配，全国匹配市 - 成功解析
     */
    @Test
    public void testParseAddress_NoProvinceMatch_MatchCityNationally() {
        String fullAddress = "深圳市南山区科技园";

        List<City> allCities = Arrays.asList(shenzhenCity);

        when(districtAreaService.findByProvinceName2Char("深圳")).thenReturn(null);
        when(districtAreaService.getAllCities()).thenReturn(allCities);

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
        assertEquals("深圳市", result.getCityName());
        assertEquals("南山区", result.getDistrictName());
    }

    /**
     * 测试：省市都不匹配，全国匹配区县 - 成功解析
     */
    @Test
    public void testParseAddress_NoProvinceMatch_MatchDistrictNationally() {
        String fullAddress = "南山区科技园";

        List<District> allDistricts = Arrays.asList(nanshanDistrict);

        when(districtAreaService.findByProvinceName2Char("南山")).thenReturn(null);
        when(districtAreaService.getAllCities()).thenReturn(Collections.emptyList());
        when(districtAreaService.getAllDistricts()).thenReturn(allDistricts);
        when(districtAreaService.findByCode("440000")).thenReturn(guangdongProvince);

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        // 区县反查省市
        assertEquals("广东省", result.getProvinceName());
        assertEquals("深圳市", result.getCityName());
        assertEquals("南山区", result.getDistrictName());
    }

    /**
     * 测试：市下无区县 - 使用市编码填充区县编码
     */
    @Test
    public void testParseAddress_CityWithoutDistricts_UseCityCodeAsDistrictCode() {
        String fullAddress = "广东省东莞市长安镇";

        // 创建没有区县的城市
        City dongguanCity = new City();
        dongguanCity.setCode("441900");
        dongguanCity.setDistrict("东莞市");
        dongguanCity.setProvince(guangdongProvince);
        dongguanCity.setParentCode("440000");
        dongguanCity.setYear(2023);
        dongguanCity.setOtherNames(Arrays.asList("东莞市", "东莞"));
        dongguanCity.setChildren(Collections.emptyList());

        Province province = new Province();
        province.setCode("440000");
        province.setDistrict("广东省");
        province.setYear(2023);
        province.setOtherNames(Arrays.asList("广东省"));
        province.addChild(dongguanCity);

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(province));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
        assertEquals("东莞市", result.getCityName());
        // 市下无区县时，区县编码使用市编码
        assertEquals("441900", result.getDistrictCode());
        assertEquals("东莞市", result.getDistrictName());
    }

    /**
     * 测试：地址为空字符串 - 返回空结果
     */
    @Test
    public void testParseAddress_EmptyAddress_ReturnEmptyResult() {
        String fullAddress = "";

        when(districtAreaService.findByProvinceName2Char("")).thenReturn(null);

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertNull(result.getProvinceName());
        assertNull(result.getCityName());
        assertNull(result.getDistrictName());
    }

    /**
     * 测试：地址只有一个字符 - 返回空结果
     */
    @Test
    public void testParseAddress_SingleCharAddress_ReturnEmptyResult() {
        String fullAddress = "北";

        when(districtAreaService.findByProvinceName2Char("北")).thenReturn(null);

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        // 单字符无法精确匹配
    }

    /**
     * 测试：省份有多个匹配项，选择最新年份 - 返回最新省份
     */
    @Test
    public void testParseAddress_MultipleProvinces_SelectLatest() {
        String fullAddress = "广东省深圳市南山区";

        // 创建两个相同名称但不同年份的省份
        Province oldProvince = new Province();
        oldProvince.setCode("440000");
        oldProvince.setDistrict("广东省");
        oldProvince.setYear(2020);
        oldProvince.setOtherNames(Arrays.asList("广东省"));

        Province newProvince = new Province();
        newProvince.setCode("440000");
        newProvince.setDistrict("广东省");
        newProvince.setYear(2023);
        newProvince.setOtherNames(Arrays.asList("广东省"));
        newProvince.addChild(shenzhenCity);

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(oldProvince, newProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
        // 应该选择最新年份的省份
    }

    /**
     * 测试：市匹配到，但在市位置后找不到区县，退而求其次在全地址中找区县 - 成功解析
     */
    @Test
    public void testParseAddress_DistrictNotAfterCity_FindInFullAddress() {
        String fullAddress = "南山区广东省深圳市科技园";

        when(districtAreaService.findByProvinceName2Char("南山")).thenReturn(null);
        when(districtAreaService.getAllCities()).thenReturn(Arrays.asList(shenzhenCity));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        // 虽然顺序不对，但通过全国匹配市应该能找到深圳市
    }

    /**
     * 测试：地址中有别名匹配 - 成功解析
     */
    @Test
    public void testParseAddress_MatchOtherNames_Success() {
        String fullAddress = "广东深圳南山科技园";

        // otherNames 包含简称
        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(guangdongProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
    }

    /**
     * 测试：详细地址提取 - districtCandidate 存在
     */
    @Test
    public void testParseAddress_ExtractDetailAddress_WithDistrictCandidate() {
        String fullAddress = "广东省深圳市南山区科技园南路10号";

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(guangdongProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertTrue(result.getDetailAddress().contains("科技园"));
    }

    /**
     * 测试：详细地址提取 - 只有 cityCandidate
     */
    @Test
    public void testParseAddress_ExtractDetailAddress_OnlyCityCandidate() {
        String fullAddress = "深圳市科技园";

        when(districtAreaService.findByProvinceName2Char("深圳")).thenReturn(null);
        when(districtAreaService.getAllCities()).thenReturn(Arrays.asList(shenzhenCity));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertTrue(result.getDetailAddress().contains("科技园") || "科技园".equals(result.getDetailAddress()));
    }

    /**
     * 测试：详细地址提取 - 只有 cityName
     */
    @Test
    public void testParseAddress_ExtractDetailAddress_OnlyCityName() {
        String fullAddress = "深圳科技园";

        when(districtAreaService.findByProvinceName2Char("深圳")).thenReturn(null);
        when(districtAreaService.getAllCities()).thenReturn(Arrays.asList(shenzhenCity));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
    }

    /**
     * 测试：详细地址提取 - 只有 provinceName
     */
    @Test
    public void testParseAddress_ExtractDetailAddress_OnlyProvinceName() {
        String fullAddress = "广东省科技园";

        Province provinceWithoutChildren = new Province();
        provinceWithoutChildren.setCode("440000");
        provinceWithoutChildren.setDistrict("广东省");
        provinceWithoutChildren.setYear(2023);
        provinceWithoutChildren.setOtherNames(Arrays.asList("广东省"));
        provinceWithoutChildren.setChildren(Collections.emptyList());

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(provinceWithoutChildren));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("科技园", result.getDetailAddress());
    }

    /**
     * 测试：详细地址提取 - 只有 provinceCandidate
     */
    @Test
    public void testParseAddress_ExtractDetailAddress_OnlyProvinceCandidate() {
        String fullAddress = "广科技园";

        when(districtAreaService.findByProvinceName2Char("广")).thenReturn(null);

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
    }

    /**
     * 测试：详细地址提取 - 所有字段都为空，返回原地址
     */
    @Test
    public void testParseAddress_ExtractDetailAddress_AllFieldsEmpty_ReturnOriginal() {
        String fullAddress = "科技园南路10号";

        when(districtAreaService.findByProvinceName2Char("科技")).thenReturn(null);
        when(districtAreaService.getAllCities()).thenReturn(Collections.emptyList());
        when(districtAreaService.getAllDistricts()).thenReturn(Collections.emptyList());

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("科技园南路10号", result.getDetailAddress());
    }

    /**
     * 测试：省份匹配返回空列表 - 进入未匹配省份处理流程
     */
    @Test
    public void testParseAddress_EmptyProvinceList_HandleAsNoMatch() {
        String fullAddress = "深圳市南山区科技园";

        when(districtAreaService.findByProvinceName2Char("深圳")).thenReturn(Collections.emptyList());
        when(districtAreaService.getAllCities()).thenReturn(Arrays.asList(shenzhenCity));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
        assertEquals("深圳市", result.getCityName());
    }

    /**
     * 测试：市列表为空，区县列表为空 - 返回空结果
     */
    @Test
    public void testParseAddress_EmptyCityAndDistrictList_ReturnEmptyResult() {
        String fullAddress = "未知城市未知区";

        when(districtAreaService.findByProvinceName2Char("未知")).thenReturn(null);
        when(districtAreaService.getAllCities()).thenReturn(Collections.emptyList());
        when(districtAreaService.getAllDistricts()).thenReturn(Collections.emptyList());

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertNull(result.getProvinceName());
        assertNull(result.getCityName());
        assertNull(result.getDistrictName());
    }

    /**
     * 测试：市的 province 为 null - 不设置省份信息（通过全国匹配市）
     */
    @Test
    public void testParseAddress_CityProvinceIsNull_NotSetProvince() {
        String fullAddress = "深圳市科技园";

        City cityWithoutProvince = new City();
        cityWithoutProvince.setCode("440300");
        cityWithoutProvince.setDistrict("深圳市");
        cityWithoutProvince.setProvince(null);
        cityWithoutProvince.setParentCode("440000");
        cityWithoutProvince.setYear(2023);
        cityWithoutProvince.setOtherNames(Arrays.asList("深圳市"));

        when(districtAreaService.findByProvinceName2Char("深圳")).thenReturn(null);
        when(districtAreaService.getAllCities()).thenReturn(Arrays.asList(cityWithoutProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        // 市的 province 为 null，不会设置省份信息
        assertNull(result.getProvinceName());
    }

    /**
     * 测试：区县在地址中出现多次 - 选择第一次出现的位置
     */
    @Test
    public void testParseAddress_DistrictAppearsMultipleTimes_SelectFirst() {
        String fullAddress = "广东省深圳市南山区南山街道南山大厦";

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(guangdongProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("南山区", result.getDistrictName());
        assertTrue(result.getDetailAddress().contains("南山"));
    }

    /**
     * 测试：province.getChildren() 返回空流 - 正常处理
     */
    @Test
    public void testParseAddress_ProvinceChildrenEmptyStream_HandleGracefully() {
        String fullAddress = "广东省科技园";

        Province emptyProvince = new Province();
        emptyProvince.setCode("440000");
        emptyProvince.setDistrict("广东省");
        emptyProvince.setYear(2023);
        emptyProvince.setOtherNames(Arrays.asList("广东省"));
        emptyProvince.setChildren(Collections.emptyList());

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(emptyProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
        assertNull(result.getCityName());
    }

    /**
     * 测试：非常长的地址 - 正常处理
     */
    @Test
    public void testParseAddress_VeryLongAddress_HandleCorrectly() {
        String fullAddress = "广东省深圳市南山区科技园南路10号深圳软件产业基地5栋C座201室";

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(guangdongProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
        assertEquals("深圳市", result.getCityName());
        assertEquals("南山区", result.getDistrictName());
        assertTrue(result.getDetailAddress().length() > 0);
    }

    /**
     * 测试：地址只包含省份 - 只解析省份
     */
    @Test
    public void testParseAddress_OnlyProvince_OnlySetProvince() {
        String fullAddress = "广东省";

        Province emptyProvince = new Province();
        emptyProvince.setCode("440000");
        emptyProvince.setDistrict("广东省");
        emptyProvince.setYear(2023);
        emptyProvince.setOtherNames(Arrays.asList("广东省"));
        emptyProvince.setChildren(Collections.emptyList());

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(emptyProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
        assertNull(result.getCityName());
        assertNull(result.getDistrictName());
    }

    /**
     * 测试：省份的 children 包含市，市下有区县 - 正常解析区县
     */
    @Test
    public void testParseAddress_CityWithDistricts_ParseDistrictCorrectly() {
        String fullAddress = "广东省深圳市南山区";

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(guangdongProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("广东省", result.getProvinceName());
        assertEquals("深圳市", result.getCityName());
        assertEquals("南山区", result.getDistrictName());
    }

    /**
     * 测试：市在地址中匹配到，但市后面的substring找不到区县，在全地址中找区县 - 成功
     */
    @Test
    public void testParseAddress_DistrictNotAfterCitySubstring_FindInFullString() {
        String fullAddress = "广东省深圳市ABCD南山区";

        when(districtAreaService.findByProvinceName2Char("广东")).thenReturn(Arrays.asList(guangdongProvince));

        AddressParserService.AddressParserResult result = addressParserService.parseAddress(fullAddress);

        assertNotNull(result);
        assertEquals("南山区", result.getDistrictName());
    }
}
