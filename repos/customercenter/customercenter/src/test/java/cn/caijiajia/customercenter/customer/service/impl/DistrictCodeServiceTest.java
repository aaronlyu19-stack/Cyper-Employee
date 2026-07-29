package cn.caijiajia.customercenter.customer.service.impl;


import cn.caijiajia.customercenter.customer.po.AddressCode;
import cn.caijiajia.customercenter.customer.repository.DivisionCodeMappingRepo;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.DistrictCodeCache;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.DistrictCodeService;
import cn.caijiajia.customeroperation.common.req.CommonAddressReq;
import cn.caijiajia.customeroperation.common.req.IdAddressReq;
import cn.caijiajia.customeroperation.common.resp.DistrictCodeResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

/**
 * @author zhangnenghua
 * &#064;date  2025/3/5 18:04
 */
@RunWith(MockitoJUnitRunner.class)
public class DistrictCodeServiceTest {

    @InjectMocks
    private DistrictCodeService districtCodeService;

    @Mock
    private DistrictCodeCache addressCache;

    @Mock
    private DivisionCodeMappingRepo divisionCodeMappingRepo;

    @Before
    public void setUp() {
        List<AddressCode> provinceList = Arrays.asList(
                AddressCode.builder().code("110000").address("北京市").build(),
        AddressCode.builder().code("310000").address("上海市").build());
        List<AddressCode> cityList = Arrays.asList(
                AddressCode.builder().code("110100").address("北京市").parentCode("110000").build(),
                AddressCode.builder().code("310100").address("上海市").parentCode("310000").build());
        List<AddressCode> areaList = Arrays.asList(
                AddressCode.builder().code("110101").address("东城区").parentCode("110100").build(),
                AddressCode.builder().code("310101").address("黄浦区").parentCode("310100").build());

        when(addressCache.getProvinceList()).thenReturn(provinceList);
        when(addressCache.getCityList()).thenReturn(cityList);
        when(addressCache.getAreaList()).thenReturn(areaList);
    }

    @Test
    public void getIdAddressDivisionCode_IdAddressEmpty_ThrowsException() {
        IdAddressReq idAddressReq = new IdAddressReq();
        idAddressReq.setIdAddress("");

        assertThrows(CjjClientException.class, () -> districtCodeService.getIdAddressDivisionCode(idAddressReq));
    }

    @Test
    public void getIdAddressDivisionCode_ValidIdAddress_ReturnsDivisionCodeResp() {
        IdAddressReq idAddressReq = new IdAddressReq();
        idAddressReq.setIdAddress("北京市东城区");

        DistrictCodeResp expectedResp = new DistrictCodeResp();
        expectedResp.setProvince("北京市");
        expectedResp.setCity("北京市");
        expectedResp.setArea("东城区");
        expectedResp.setProvinceCode("110000");
        expectedResp.setCityCode("110100");
        expectedResp.setAreaCode("110101");

        DistrictCodeResp actualResp = districtCodeService.getIdAddressDivisionCode(idAddressReq);

        assertEquals(expectedResp, actualResp);
    }

    @Test
    public void getAddressCode_AllFieldsEmpty_ThrowsException() {
        CommonAddressReq commonAddressReq = new CommonAddressReq();
        commonAddressReq.setProvince("");
        commonAddressReq.setCity("");
        commonAddressReq.setArea("");

        assertThrows(CjjClientException.class, () -> districtCodeService.getAddressCode(commonAddressReq));
    }

    @Test
    public void getAddressCode_ValidAddress_ReturnsDivisionCodeResp() {
        CommonAddressReq commonAddressReq = new CommonAddressReq();
        commonAddressReq.setProvince("北京市");
        commonAddressReq.setCity("北京市");
        commonAddressReq.setArea("东城区");

        DistrictCodeResp expectedResp = new DistrictCodeResp();
        expectedResp.setProvince("北京市");
        expectedResp.setCity("北京市");
        expectedResp.setArea("东城区");
        expectedResp.setProvinceCode("110000");
        expectedResp.setCityCode("110100");
        expectedResp.setAreaCode("110101");

        DistrictCodeResp actualResp = districtCodeService.getAddressCode(commonAddressReq);

        assertEquals(expectedResp, actualResp);
    }

    @Test
    public void getDefaultAreaCode_Found_ReturnsAddressCode() {
        String cityCode = "110100";
        String address = "北京市东城区";

        AddressCode expectedAddressCode = AddressCode.builder().code("110101").address("东城区").parentCode("110100").build();
        when(divisionCodeMappingRepo.getAddressCodeList(Mockito.any(), Mockito.any())).thenReturn(Collections.singletonList(expectedAddressCode));

        AddressCode actualAddressCode = districtCodeService.getDefaultAreaCode(cityCode, address);

        assertEquals(expectedAddressCode, actualAddressCode);
    }

    @Test
    public void getDefaultAreaCode_NotFound_ThrowsException() {
        String cityCode = "110100";
        String address = "北京市东城区";

        when(divisionCodeMappingRepo.getAddressCodeList(Mockito.any(), Mockito.any())).thenReturn(Collections.emptyList());

        assertThrows(CjjClientException.class, () -> districtCodeService.getDefaultAreaCode(cityCode, address));
    }

    @Test
    public void getDivisionByIdNo_ValidIdNo_ReturnsDivisionCodeResp() {
        String idNo = "11010119900101001X";

        DistrictCodeResp expectedResp = new DistrictCodeResp();
        expectedResp.setProvince("北京市");
        expectedResp.setCity("北京市");
        expectedResp.setArea("东城区");
        expectedResp.setProvinceCode("110000");
        expectedResp.setCityCode("110100");
        expectedResp.setAreaCode("110101");
        DistrictCodeResp actualResp = districtCodeService.getDivisionByIdNo(idNo);

        assertEquals(expectedResp, actualResp);
    }

    @Test
    public void getDivisionByIdNo_InvalidIdNo_ReturnsNull() {
        String idNo = "";

        DistrictCodeResp actualResp = districtCodeService.getDivisionByIdNo(idNo);

        assertNull(actualResp);
    }

    @Test
    public void checkCode_ValidCodes_ReturnsDivisionCodeResp() {
        String provinceCode = "110000";
        String cityCode = "110100";
        String areaCode = "110101";
        String address = "北京市东城区";
        String province = "北京市";
        String city = "北京市";
        String area = "东城区";

        DistrictCodeResp expectedResp = new DistrictCodeResp();
        expectedResp.setProvince(province);
        expectedResp.setCity(city);
        expectedResp.setArea(area);
        expectedResp.setProvinceCode(provinceCode);
        expectedResp.setCityCode(cityCode);
        expectedResp.setAreaCode(areaCode);

        DistrictCodeResp actualResp = districtCodeService.checkCode(provinceCode, cityCode, areaCode, address, province, city, area);

        assertEquals(expectedResp, actualResp);
    }

    @Test
    public void checkCode_InvalidCodes_ThrowsException() {
        String provinceCode = "110000";
        String cityCode = "310100";
        String areaCode = "110101";
        String address = "北京市东城区";
        String province = "北京市";
        String city = "上海市";
        String area = "东城区";

        assertThrows(CjjClientException.class, () -> districtCodeService.checkCode(provinceCode, cityCode, areaCode, address, province, city, area));
    }
}
