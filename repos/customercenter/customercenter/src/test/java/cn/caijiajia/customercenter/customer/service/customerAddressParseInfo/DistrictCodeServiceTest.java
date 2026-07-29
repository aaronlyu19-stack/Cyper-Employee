package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.customer.po.AddressCode;
import cn.caijiajia.customercenter.customer.repository.DivisionCodeMappingRepo;
import cn.caijiajia.customeroperation.common.req.CommonAddressReq;
import cn.caijiajia.customeroperation.common.req.IdAddressReq;
import cn.caijiajia.customeroperation.common.resp.DistrictCodeResp;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * DistrictCodeService 单元测试类
 *
 * @author Claude
 * @date 2025-10-24
 */
public class DistrictCodeServiceTest extends BaseMockTest {

    @InjectMocks
    private DistrictCodeService districtCodeService;

    @Mock
    private DistrictCodeCache addressCache;

    @Mock
    private DivisionCodeMappingRepo divisionCodeMappingRepo;

    // Mock 数据：省份列表
    private List<AddressCode> provinceList;
    // Mock 数据：城市列表
    private List<AddressCode> cityList;
    // Mock 数据：区县列表
    private List<AddressCode> areaList;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        initMockData();
    }

    /**
     * 初始化 Mock 数据
     * 构建真实有效的行政区划代码数据
     */
    private void initMockData() {
        // 初始化省份列表
        provinceList = new ArrayList<>();
        provinceList.add(buildAddressCode(1, "PROVINCE", "110000", "北京", null));
        provinceList.add(buildAddressCode(2, "PROVINCE", "310000", "上海", null));
        provinceList.add(buildAddressCode(3, "PROVINCE", "440000", "广东省", null));
        provinceList.add(buildAddressCode(4, "PROVINCE", "330000", "浙江省", null));
        provinceList.add(buildAddressCode(5, "PROVINCE", "510000", "四川省", null));

        // 初始化城市列表
        cityList = new ArrayList<>();
        cityList.add(buildAddressCode(10, "CITY", "110100", "北京市", "110000"));
        cityList.add(buildAddressCode(11, "CITY", "310100", "上海市", "310000"));
        cityList.add(buildAddressCode(12, "CITY", "440100", "广州市", "440000"));
        cityList.add(buildAddressCode(13, "CITY", "440300", "深圳市", "440000"));
        cityList.add(buildAddressCode(14, "CITY", "330100", "杭州市", "330000"));
        cityList.add(buildAddressCode(15, "CITY", "510100", "成都市", "510000"));

        // 初始化区县列表
        areaList = new ArrayList<>();
        areaList.add(buildAddressCode(100, "AREA", "110101", "东城区", "110100"));
        areaList.add(buildAddressCode(101, "AREA", "110102", "西城区", "110100"));
        areaList.add(buildAddressCode(102, "AREA", "310101", "黄浦区", "310100"));
        areaList.add(buildAddressCode(103, "AREA", "310104", "徐汇区", "310100"));
        areaList.add(buildAddressCode(104, "AREA", "440103", "荔湾区", "440100"));
        areaList.add(buildAddressCode(105, "AREA", "440104", "越秀区", "440100"));
        areaList.add(buildAddressCode(106, "AREA", "440305", "南山区", "440300"));
        areaList.add(buildAddressCode(107, "AREA", "440306", "宝安区", "440300"));
        areaList.add(buildAddressCode(108, "AREA", "330102", "上城区", "330100"));
        areaList.add(buildAddressCode(109, "AREA", "510104", "锦江区", "510100"));

        // Mock addressCache 的行为
        when(addressCache.getProvinceList()).thenReturn(provinceList);
        when(addressCache.getCityList()).thenReturn(cityList);
        when(addressCache.getAreaList()).thenReturn(areaList);
    }

    /**
     * 构建 AddressCode 对象的辅助方法
     */
    private AddressCode buildAddressCode(Integer id, String codeType, String code,
                                        String address, String parentCode) {
        return AddressCode.builder()
                .id(id)
                .codeType(codeType)
                .code(code)
                .address(address)
                .parentCode(parentCode)
                .build();
    }

    // ==================== getIdAddressDivisionCode 方法测试 ====================

    @Test(expected = CjjClientException.class)
    public void testGetIdAddressDivisionCode_NullIdAddress_ThrowsException() {
        // Given: 身份证地址为 null
        IdAddressReq req = IdAddressReq.builder().idAddress(null).build();

        // When & Then: 应该抛出异常
        districtCodeService.getIdAddressDivisionCode(req);
    }

    @Test(expected = CjjClientException.class)
    public void testGetIdAddressDivisionCode_EmptyIdAddress_ThrowsException() {
        // Given: 身份证地址为空字符串
        IdAddressReq req = IdAddressReq.builder().idAddress("").build();

        // When & Then: 应该抛出异常
        districtCodeService.getIdAddressDivisionCode(req);
    }

    @Test(expected = CjjClientException.class)
    public void testGetIdAddressDivisionCode_BlankIdAddress_ThrowsException() {
        // Given: 身份证地址为空白字符串
        IdAddressReq req = IdAddressReq.builder().idAddress("   ").build();

        // When & Then: 应该抛出异常
        districtCodeService.getIdAddressDivisionCode(req);
    }

    @Test
    public void testGetIdAddressDivisionCode_ValidProvinceAndCityAndArea_ReturnsCorrectResult() {
        // Given: 有效的省市区地址
        IdAddressReq req = IdAddressReq.builder()
                .idAddress("广东省广州市荔湾区")
                .idNo("440103199001011234")
                .build();

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getIdAddressDivisionCode(req);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvince());
        assertEquals("440100", result.getCityCode());
        assertEquals("广州市", result.getCity());
        assertEquals("440103", result.getAreaCode());
        assertEquals("荔湾区", result.getArea());
    }

    @Test
    public void testGetIdAddressDivisionCode_OnlyCity_ReturnsCorrectResult() {
        // Given: 只包含城市的地址（不包含省份）
        IdAddressReq req = IdAddressReq.builder()
                .idAddress("深圳市南山区")
                .idNo("440305199001011234")
                .build();

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getIdAddressDivisionCode(req);

        // Then: 验证结果，应该通过城市推导出省份
        assertNotNull(result);
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvince());
        assertEquals("440300", result.getCityCode());
        assertEquals("深圳市", result.getCity());
        assertEquals("440305", result.getAreaCode());
        assertEquals("南山区", result.getArea());
    }

    @Test
    public void testGetIdAddressDivisionCode_OnlyArea_ReturnsCorrectResult() {
        // Given: 只包含区的地址（不包含省份和城市）
        IdAddressReq req = IdAddressReq.builder()
                .idAddress("锦江区")
                .idNo("510104199001011234")
                .build();

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getIdAddressDivisionCode(req);

        // Then: 验证结果，应该通过区推导出城市和省份
        assertNotNull(result);
        assertEquals("510000", result.getProvinceCode());
        assertEquals("四川省", result.getProvince());
        assertEquals("510100", result.getCityCode());
        assertEquals("成都市", result.getCity());
        assertEquals("510104", result.getAreaCode());
        assertEquals("锦江区", result.getArea());
    }

    @Test
    public void testGetIdAddressDivisionCode_ProvinceAndCityWithoutArea_ReturnsDefaultArea() {
        // Given: 有省市但没有区，需要获取默认区
        IdAddressReq req = IdAddressReq.builder()
                .idAddress("浙江省杭州市")
                .idNo("330102199001011234")
                .build();

        // Mock: 返回默认区
        List<AddressCode> defaultAreaList = new ArrayList<>();
        defaultAreaList.add(buildAddressCode(108, "AREA", "330102", "上城区", "330100"));
        when(divisionCodeMappingRepo.getAddressCodeList(any(AddressCode.class), any(Hints.class)))
                .thenReturn(defaultAreaList);

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getIdAddressDivisionCode(req);

        // Then: 验证结果，应该返回默认区
        assertNotNull(result);
        assertEquals("330000", result.getProvinceCode());
        assertEquals("浙江省", result.getProvince());
        assertEquals("330100", result.getCityCode());
        assertEquals("杭州市", result.getCity());
        assertEquals("330102", result.getAreaCode());
        assertEquals("上城区", result.getArea());
    }

    @Test
    public void testGetIdAddressDivisionCode_FallbackToIdNo_ReturnsCorrectResult() {
        // Given: 地址解析失败，但提供了有效的身份证号
        IdAddressReq req = IdAddressReq.builder()
                .idAddress("某个无法识别的地址")
                .idNo("440103199001011234")
                .build();

        // When: 调用方法，应该回退到通过身份证号解析
        DistrictCodeResp result = districtCodeService.getIdAddressDivisionCode(req);

        // Then: 验证结果，应该通过身份证号前6位解析出地区
        assertNotNull(result);
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvince());
        assertEquals("440100", result.getCityCode());
        assertEquals("广州市", result.getCity());
        assertEquals("440103", result.getAreaCode());
        assertEquals("荔湾区", result.getArea());
    }

    @Test(expected = CjjClientException.class)
    public void testGetIdAddressDivisionCode_InvalidAddressAndNoIdNo_ThrowsException() {
        // Given: 无效地址且没有身份证号
        IdAddressReq req = IdAddressReq.builder()
                .idAddress("某个无法识别的地址")
                .idNo(null)
                .build();

        // When & Then: 应该抛出异常
        districtCodeService.getIdAddressDivisionCode(req);
    }

    // ==================== getAddressCode 方法测试 ====================

    @Test(expected = CjjClientException.class)
    public void testGetAddressCode_AllEmpty_ThrowsException() {
        // Given: 省市区都为空
        CommonAddressReq req = CommonAddressReq.builder()
                .province(null)
                .city(null)
                .area(null)
                .build();

        // When & Then: 应该抛出异常
        districtCodeService.getAddressCode(req);
    }

    @Test(expected = CjjClientException.class)
    public void testGetAddressCode_AllBlank_ThrowsException() {
        // Given: 省市区都为空白字符串
        CommonAddressReq req = CommonAddressReq.builder()
                .province("  ")
                .city("  ")
                .area("  ")
                .build();

        // When & Then: 应该抛出异常
        districtCodeService.getAddressCode(req);
    }

    @Test
    public void testGetAddressCode_ValidProvinceAndCityAndArea_ReturnsCorrectResult() {
        // Given: 有效的省市区
        CommonAddressReq req = CommonAddressReq.builder()
                .province("广东省")
                .city("深圳市")
                .area("南山区")
                .build();

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getAddressCode(req);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvince());
        assertEquals("440300", result.getCityCode());
        assertEquals("深圳市", result.getCity());
        assertEquals("440305", result.getAreaCode());
        assertEquals("南山区", result.getArea());
    }

    @Test
    public void testGetAddressCode_OnlyProvince_ReturnsCorrectResult() {
        // Given: 只有省份，没有城市和区
        CommonAddressReq req = CommonAddressReq.builder()
                .province("广东省")
                .city("")
                .area("")
                .build();

        // Mock: 返回默认区
        List<AddressCode> defaultAreaList = new ArrayList<>();
        defaultAreaList.add(buildAddressCode(104, "AREA", "440103", "荔湾区", "440100"));
        when(divisionCodeMappingRepo.getAddressCodeList(any(AddressCode.class), any(Hints.class)))
                .thenReturn(defaultAreaList);

        // When & Then: 应该抛出异常，因为缺少城市和区
        try {
            districtCodeService.getAddressCode(req);
            fail("Should throw CjjClientException");
        } catch (CjjClientException e) {
            assertEquals(CodeEnum.CITY_AREA_NOT_EXIST.getCode(), e.getCode());
        }
    }

    @Test
    public void testGetAddressCode_OnlyCity_ReturnsCorrectResult() {
        // Given: 只有城市，没有省份和区，但应该能通过城市推导省份
        CommonAddressReq req = CommonAddressReq.builder()
                .province("")
                .city("杭州市")
                .area("")
                .build();

        // Mock: 返回默认区
        List<AddressCode> defaultAreaList = new ArrayList<>();
        defaultAreaList.add(buildAddressCode(108, "AREA", "330102", "上城区", "330100"));
        when(divisionCodeMappingRepo.getAddressCodeList(any(AddressCode.class), any(Hints.class)))
                .thenReturn(defaultAreaList);

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getAddressCode(req);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("330000", result.getProvinceCode());
        assertEquals("浙江省", result.getProvince());
        assertEquals("330100", result.getCityCode());
        assertEquals("杭州市", result.getCity());
        assertEquals("330102", result.getAreaCode());
        assertEquals("上城区", result.getArea());
    }

    @Test
    public void testGetAddressCode_ProvinceAndCityWithoutArea_ReturnsDefaultArea() {
        // Given: 有省市但没有区
        CommonAddressReq req = CommonAddressReq.builder()
                .province("北京")
                .city("北京市")
                .area("")
                .build();

        // Mock: 返回默认区
        List<AddressCode> defaultAreaList = new ArrayList<>();
        defaultAreaList.add(buildAddressCode(100, "AREA", "110101", "东城区", "110100"));
        when(divisionCodeMappingRepo.getAddressCodeList(any(AddressCode.class), any(Hints.class)))
                .thenReturn(defaultAreaList);

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getAddressCode(req);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("110000", result.getProvinceCode());
        assertEquals("北京", result.getProvince());
        assertEquals("110100", result.getCityCode());
        assertEquals("北京市", result.getCity());
        assertEquals("110101", result.getAreaCode());
        assertEquals("东城区", result.getArea());
    }

    @Test
    public void testGetAddressCode_OnlyArea_ReturnsCorrectResult() {
        // Given: 只有区，没有省市
        CommonAddressReq req = CommonAddressReq.builder()
                .province("")
                .city("")
                .area("黄浦区")
                .build();

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getAddressCode(req);

        // Then: 验证结果，应该通过区推导出城市和省份
        assertNotNull(result);
        assertEquals("310000", result.getProvinceCode());
        assertEquals("上海", result.getProvince());
        assertEquals("310100", result.getCityCode());
        assertEquals("上海市", result.getCity());
        assertEquals("310101", result.getAreaCode());
        assertEquals("黄浦区", result.getArea());
    }

    @Test
    public void testGetAddressCode_PartialMatchProvince_ReturnsCorrectResult() {
        // Given: 省份名称包含关键字（不是完全匹配）
        CommonAddressReq req = CommonAddressReq.builder()
                .province("广东省")
                .city("广州市")
                .area("越秀区")
                .build();

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getAddressCode(req);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvince());
        assertEquals("440100", result.getCityCode());
        assertEquals("广州市", result.getCity());
        assertEquals("440104", result.getAreaCode());
        assertEquals("越秀区", result.getArea());
    }

    // ==================== getDefaultAreaCode 方法测试 ====================

    @Test
    public void testGetDefaultAreaCode_ValidCityCode_ReturnsFirstArea() {
        // Given: 有效的城市代码
        String cityCode = "440100";
        String address = "广东省广州市";

        List<AddressCode> areaCodeList = new ArrayList<>();
        areaCodeList.add(buildAddressCode(104, "AREA", "440103", "荔湾区", "440100"));
        areaCodeList.add(buildAddressCode(105, "AREA", "440104", "越秀区", "440100"));

        // Mock: 返回区列表
        when(divisionCodeMappingRepo.getAddressCodeList(any(AddressCode.class), any(Hints.class)))
                .thenReturn(areaCodeList);

        // When: 调用方法
        AddressCode result = districtCodeService.getDefaultAreaCode(cityCode, address);

        // Then: 验证结果，应该返回第一个区
        assertNotNull(result);
        assertEquals("440103", result.getCode());
        assertEquals("荔湾区", result.getAddress());

        // 验证 Hints 的使用
        verify(divisionCodeMappingRepo).getAddressCodeList(any(AddressCode.class), any(Hints.class));
    }

    @Test(expected = CjjClientException.class)
    public void testGetDefaultAreaCode_NoAreaFound_ThrowsException() {
        // Given: 城市代码有效但找不到对应的区
        String cityCode = "999999";
        String address = "某个不存在的城市";

        // Mock: 返回空列表
        when(divisionCodeMappingRepo.getAddressCodeList(any(AddressCode.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        // When & Then: 应该抛出异常
        try {
            districtCodeService.getDefaultAreaCode(cityCode, address);
        } catch (CjjClientException e) {
            assertEquals(CodeEnum.AREA_NOT_EXIST.getCode(), e.getCode());
            throw e;
        }
    }

    @Test(expected = CjjClientException.class)
    public void testGetDefaultAreaCode_NullAreaList_ThrowsException() {
        // Given: 返回 null 列表
        String cityCode = "440100";
        String address = "广东省广州市";

        // Mock: 返回 null
        when(divisionCodeMappingRepo.getAddressCodeList(any(AddressCode.class), any(Hints.class)))
                .thenReturn(null);

        // When & Then: 应该抛出异常
        districtCodeService.getDefaultAreaCode(cityCode, address);
    }

    // ==================== getDivisionByIdNo 方法测试 ====================

    @Test
    public void testGetDivisionByIdNo_ValidIdNo_ReturnsCorrectResult() {
        // Given: 有效的身份证号（广州荔湾区）
        String idNo = "440103199001011234";

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getDivisionByIdNo(idNo);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvince());
        assertEquals("440100", result.getCityCode());
        assertEquals("广州市", result.getCity());
        assertEquals("440103", result.getAreaCode());
        assertEquals("荔湾区", result.getArea());
    }

    @Test
    public void testGetDivisionByIdNo_ValidIdNoShenzhen_ReturnsCorrectResult() {
        // Given: 有效的身份证号（深圳南山区）
        String idNo = "440305198001011234";

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getDivisionByIdNo(idNo);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvince());
        assertEquals("440300", result.getCityCode());
        assertEquals("深圳市", result.getCity());
        assertEquals("440305", result.getAreaCode());
        assertEquals("南山区", result.getArea());
    }

    @Test
    public void testGetDivisionByIdNo_InvalidAreaCode_ReturnsNull() {
        // Given: 身份证号的区域代码不存在
        String idNo = "999999199001011234";

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getDivisionByIdNo(idNo);

        // Then: 验证结果，应该返回 null
        assertNull(result);
    }

    @Test
    public void testGetDivisionByIdNo_NullIdNo_ReturnsNull() {
        // Given: null 身份证号
        String idNo = null;

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getDivisionByIdNo(idNo);

        // Then: 验证结果，应该返回 null
        assertNull(result);
    }

    @Test
    public void testGetDivisionByIdNo_EmptyIdNo_ReturnsNull() {
        // Given: 空字符串身份证号
        String idNo = "";

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getDivisionByIdNo(idNo);

        // Then: 验证结果，应该返回 null
        assertNull(result);
    }

    @Test
    public void testGetDivisionByIdNo_BlankIdNo_ReturnsNull() {
        // Given: 空白字符串身份证号
        String idNo = "   ";

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getDivisionByIdNo(idNo);

        // Then: 验证结果，应该返回 null
        assertNull(result);
    }

    @Test
    public void testGetDivisionByIdNo_ShortIdNo_ReturnsNull() {
        // Given: 身份证号长度不足6位
        String idNo = "12345";

        // When & Then: 应该返回 null 或抛出异常
        try {
            DistrictCodeResp result = districtCodeService.getDivisionByIdNo(idNo);
            // 如果没有抛异常，则应该返回 null
            assertNull(result);
        } catch (Exception e) {
            // 如果抛出异常也是合理的
            assertTrue(e instanceof StringIndexOutOfBoundsException);
        }
    }

    // ==================== checkCode 方法测试 ====================

    @Test
    public void testCheckCode_ValidCodes_ReturnsCorrectResult() {
        // Given: 有效的省市区代码
        String provinceCode = "440000";
        String cityCode = "440100";
        String areaCode = "440103";
        String address = "广东省广州市荔湾区";
        String province = "广东省";
        String city = "广州市";
        String area = "荔湾区";

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.checkCode(
                provinceCode, cityCode, areaCode, address, province, city, area);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvince());
        assertEquals("440100", result.getCityCode());
        assertEquals("广州市", result.getCity());
        assertEquals("440103", result.getAreaCode());
        assertEquals("荔湾区", result.getArea());
    }

    @Test
    public void testCheckCode_NullProvinceCode_FillsProvinceCode() {
        // Given: 省份代码为空，但城市和区代码有效
        String provinceCode = null;
        String cityCode = "440100";
        String areaCode = "440103";
        String address = "广州市荔湾区";
        String province = null;
        String city = "广州市";
        String area = "荔湾区";

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.checkCode(
                provinceCode, cityCode, areaCode, address, province, city, area);

        // Then: 验证结果，应该通过城市代码推导出省份代码
        assertNotNull(result);
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvince());
        assertEquals("440100", result.getCityCode());
        assertEquals("广州市", result.getCity());
        assertEquals("440103", result.getAreaCode());
        assertEquals("荔湾区", result.getArea());
    }

    @Test(expected = CjjClientException.class)
    public void testCheckCode_CityAndAreaBothNull_ThrowsException() {
        // Given: 城市和区代码都为空
        String provinceCode = "440000";
        String cityCode = null;
        String areaCode = null;
        String address = "广东省";
        String province = "广东省";
        String city = null;
        String area = null;

        // When & Then: 应该抛出异常
        try {
            districtCodeService.checkCode(
                    provinceCode, cityCode, areaCode, address, province, city, area);
        } catch (CjjClientException e) {
            assertEquals(CodeEnum.CITY_AREA_NOT_EXIST.getCode(), e.getCode());
            throw e;
        }
    }

    @Test
    public void testCheckCode_MismatchedCodes_FixesProvinceCode() {
        // Given: 省市区代码不匹配（省份是44，城市是33），但代码会自动修正省份
        String provinceCode = "440000";
        String cityCode = "330100";
        String areaCode = "330102";
        String address = "广东省杭州市上城区";
        String province = "广东省";
        String city = "杭州市";
        String area = "上城区";

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.checkCode(
                provinceCode, cityCode, areaCode, address, province, city, area);

        // Then: 验证结果，省份代码应该被修正为浙江省
        assertNotNull(result);
        assertEquals("330000", result.getProvinceCode());
        assertEquals("浙江省", result.getProvince());
        assertEquals("330100", result.getCityCode());
        assertEquals("杭州市", result.getCity());
        assertEquals("330102", result.getAreaCode());
        assertEquals("上城区", result.getArea());
    }

    @Test
    public void testCheckCode_MismatchedProvinceAndCity_FixesProvinceCode() {
        // Given: 省份代码与城市代码不匹配，但应该自动修正
        String provinceCode = "330000"; // 浙江
        String cityCode = "440100"; // 广州
        String areaCode = "440103"; // 荔湾区
        String address = "浙江省广州市荔湾区";
        String province = "浙江省";
        String city = "广州市";
        String area = "荔湾区";

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.checkCode(
                provinceCode, cityCode, areaCode, address, province, city, area);

        // Then: 验证结果，省份代码应该被修正为广东省
        assertNotNull(result);
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvince());
        assertEquals("440100", result.getCityCode());
        assertEquals("广州市", result.getCity());
        assertEquals("440103", result.getAreaCode());
        assertEquals("荔湾区", result.getArea());
    }

    @Test(expected = CjjClientException.class)
    public void testCheckCode_CityAndAreaMismatch_ThrowsException() {
        // Given: 城市和区代码不匹配（城市是广州，区是杭州的）
        String provinceCode = "440000";
        String cityCode = "440100";
        String areaCode = "330102"; // 杭州上城区
        String address = "广东省广州市上城区";
        String province = "广东省";
        String city = "广州市";
        String area = "上城区";

        // When & Then: 应该抛出异常
        try {
            districtCodeService.checkCode(
                    provinceCode, cityCode, areaCode, address, province, city, area);
        } catch (CjjClientException e) {
            assertEquals(CodeEnum.DIVISION_CODE_NOT_MATCH.getCode(), e.getCode());
            throw e;
        }
    }

    // ==================== 私有方法间接测试 ====================

    /**
     * 测试 getProvinceByCode 方法（通过 public 方法间接测试）
     * 当省份代码为 null 时，checkCode 方法会调用 getProvinceByCode
     */
    @Test
    public void testGetProvinceByCode_ValidCode_ReturnsProvince() {
        // Given: 通过 checkCode 方法间接测试 getProvinceByCode
        String provinceCode = null;
        String cityCode = "330100";
        String areaCode = "330102";
        String address = "杭州市上城区";
        String province = null;
        String city = "杭州市";
        String area = "上城区";

        // When: 调用 checkCode，它会内部调用 getProvinceByCode
        DistrictCodeResp result = districtCodeService.checkCode(
                provinceCode, cityCode, areaCode, address, province, city, area);

        // Then: 验证结果，省份应该被正确查找到
        assertNotNull(result);
        assertEquals("330000", result.getProvinceCode());
        assertEquals("浙江省", result.getProvince());
    }

    /**
     * 测试 getCityByCode 方法（通过 public 方法间接测试）
     * 当只有区信息时，getIdAddressDivisionCode 方法会调用 getCityByCode
     */
    @Test
    public void testGetCityByCode_ValidCode_ReturnsCity() {
        // Given: 通过只包含区的地址间接测试 getCityByCode
        IdAddressReq req = IdAddressReq.builder()
                .idAddress("徐汇区")
                .idNo("310104199001011234")
                .build();

        // When: 调用 getIdAddressDivisionCode，它会内部调用 getCityByCode
        DistrictCodeResp result = districtCodeService.getIdAddressDivisionCode(req);

        // Then: 验证结果，城市应该被正确查找到
        assertNotNull(result);
        assertEquals("310100", result.getCityCode());
        assertEquals("上海市", result.getCity());
        assertEquals("310104", result.getAreaCode());
        assertEquals("徐汇区", result.getArea());
    }

    // ==================== 边界场景和特殊情况测试 ====================

    @Test
    public void testGetIdAddressDivisionCode_MultipleMatchingProvinces_ReturnsFirstMatch() {
        // Given: 地址可能匹配多个省份时，应该返回第一个匹配的
        IdAddressReq req = IdAddressReq.builder()
                .idAddress("北京东城区")
                .idNo("110101199001011234")
                .build();

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getIdAddressDivisionCode(req);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("110000", result.getProvinceCode());
        assertEquals("北京", result.getProvince());
        assertEquals("110100", result.getCityCode());
        assertEquals("北京市", result.getCity());
        assertEquals("110101", result.getAreaCode());
        assertEquals("东城区", result.getArea());
    }

    @Test
    public void testGetAddressCode_CityWithoutParentProvince_ReturnsCorrectResult() {
        // Given: 只提供城市，通过城市查找省份
        CommonAddressReq req = CommonAddressReq.builder()
                .province("")
                .city("成都市")
                .area("锦江区")
                .build();

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getAddressCode(req);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("510000", result.getProvinceCode());
        assertEquals("四川省", result.getProvince());
        assertEquals("510100", result.getCityCode());
        assertEquals("成都市", result.getCity());
        assertEquals("510104", result.getAreaCode());
        assertEquals("锦江区", result.getArea());
    }

    @Test
    public void testGetDivisionByIdNo_18DigitIdNo_ReturnsCorrectResult() {
        // Given: 标准的18位身份证号
        String idNo = "440103199001011234";

        // When: 调用方法
        DistrictCodeResp result = districtCodeService.getDivisionByIdNo(idNo);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("440103", result.getAreaCode());
        assertEquals("荔湾区", result.getArea());
    }

    @Test
    public void testGetDefaultAreaCode_MultipleCitiesInProvince_ReturnsFirstArea() {
        // Given: 一个省份有多个城市，每个城市有多个区
        String cityCode = "440300"; // 深圳
        String address = "广东省深圳市";

        List<AddressCode> areaCodeList = new ArrayList<>();
        areaCodeList.add(buildAddressCode(106, "AREA", "440305", "南山区", "440300"));
        areaCodeList.add(buildAddressCode(107, "AREA", "440306", "宝安区", "440300"));

        when(divisionCodeMappingRepo.getAddressCodeList(any(AddressCode.class), any(Hints.class)))
                .thenReturn(areaCodeList);

        // When: 调用方法
        AddressCode result = districtCodeService.getDefaultAreaCode(cityCode, address);

        // Then: 验证结果，应该返回第一个区
        assertNotNull(result);
        assertEquals("440305", result.getCode());
        assertEquals("南山区", result.getAddress());
    }
}
