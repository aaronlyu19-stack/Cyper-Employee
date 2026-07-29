package cn.caijiajia.customercenter.customer.service.district;

import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.DistrictAreaChangeInfo;
import cn.caijiajia.customercenter.customer.repository.DistrictAreaChangeInfoRepo;
import cn.caijiajia.customercenter.customer.repository.DistrictAreaInfoRepo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DistrictAreaServiceTest {

    @Mock
    private DistrictAreaInfoRepo mockDistrictAreaInfoRepo;
    @Mock
    private DistrictAreaChangeInfoRepo mockDistrictAreaChangeInfoRepo;
    @Mock
    private CustomerConfigs mockConfigs;

    @InjectMocks
    private DistrictAreaService districtAreaServiceUnderTest;


    @Test
    public void testAfterPropertiesSet() {
        // Setup
        // Run the test
        districtAreaServiceUnderTest.afterPropertiesSet();

        // Verify the results
    }

    @Test
    public void testShutdown() {
        // Setup
        // Run the test
        districtAreaServiceUnderTest.shutdown();

        // Verify the results
    }

    @Test
    public void testRefreshDistrictAreaChange() {
        // Setup
        // Configure DistrictAreaChangeInfoRepo.findAllDistrictAreaChangeInfos(...).
        final DistrictAreaChangeInfo districtAreaChangeInfo = new DistrictAreaChangeInfo();
        districtAreaChangeInfo.setId(0L);
        districtAreaChangeInfo.setCodeType("codeType");
        districtAreaChangeInfo.setCode("code");
        districtAreaChangeInfo.setOldDistrict("oldDistrict");
        districtAreaChangeInfo.setNewestCode("newestCode");
        final List<DistrictAreaChangeInfo> districtAreaChangeInfos = Collections.singletonList(districtAreaChangeInfo);
        when(mockDistrictAreaChangeInfoRepo.findAllDistrictAreaChangeInfos()).thenReturn(districtAreaChangeInfos);

        // Run the test
        districtAreaServiceUnderTest.refreshDistrictAreaChange();

        // Verify the results
    }

    @Test
    public void testRefreshDistrictAreaChange_DistrictAreaChangeInfoRepoReturnsNoItems() {
        // Setup
        when(mockDistrictAreaChangeInfoRepo.findAllDistrictAreaChangeInfos()).thenReturn(Collections.emptyList());

        // Run the test
        districtAreaServiceUnderTest.refreshDistrictAreaChange();

        // Verify the results
    }

    @Test
    public void testObjectToByteArray() {
        byte[] objs = districtAreaServiceUnderTest.objectToByteArray("obj");
        assertEquals(10, objs.length);
    }

    @Test
    public void testIsProvincialCounties() {
        assertFalse(districtAreaServiceUnderTest.isProvincialCounties("provinceName", "districtName"));
    }

    @Test
    public void testFindDistrictByDistrictName() {
        // Setup
        final District expectedResult = new District();
        expectedResult.setParentCode("code");
        expectedResult.setCode("code");
        expectedResult.setDistrict("address");
        expectedResult.setOtherNames(Arrays.asList("value"));
        expectedResult.setChildren(Arrays.asList());
        expectedResult.setVersion(0);
        expectedResult.setYear(2020);
        final Province province = new Province();
        province.setParentCode("code");
        province.setCode("code");
        province.setDistrict("address");
        province.setOtherNames(Arrays.asList("value"));
        province.setChildren(Arrays.asList());
        province.setVersion(0);
        province.setYear(2020);
        expectedResult.setProvince(province);
        final City city = new City();
        city.setParentCode("code");
        city.setCode("code");
        city.setDistrict("address");
        city.setOtherNames(Arrays.asList("value"));
        city.setChildren(Arrays.asList());
        city.setVersion(0);
        city.setYear(2020);
        final Province province1 = new Province();
        province1.setParentCode("code");
        province1.setCode("code");
        province1.setDistrict("address");
        province1.setOtherNames(Arrays.asList("value"));
        province1.setChildren(Arrays.asList());
        province1.setVersion(0);
        province1.setYear(2020);
        city.setProvince(province1);
        expectedResult.setCity(city);

        // Run the test
        final District result = districtAreaServiceUnderTest.findDistrictByDistrictName("districtName");

        // Verify the results
        assertEquals(null, result);
    }

    @Test
    public void testFindDistrictByProvinceCityDistrict() {
        // Setup
        final District expectedResult = new District();
        expectedResult.setParentCode("code");
        expectedResult.setCode("code");
        expectedResult.setDistrict("address");
        expectedResult.setOtherNames(Arrays.asList("value"));
        expectedResult.setChildren(Arrays.asList());
        expectedResult.setVersion(0);
        expectedResult.setYear(2020);
        final Province province = new Province();
        province.setParentCode("code");
        province.setCode("code");
        province.setDistrict("address");
        province.setOtherNames(Arrays.asList("value"));
        province.setChildren(Arrays.asList());
        province.setVersion(0);
        province.setYear(2020);
        expectedResult.setProvince(province);
        final City city = new City();
        city.setParentCode("code");
        city.setCode("code");
        city.setDistrict("address");
        city.setOtherNames(Arrays.asList("value"));
        city.setChildren(Arrays.asList());
        city.setVersion(0);
        city.setYear(2020);
        final Province province1 = new Province();
        province1.setParentCode("code");
        province1.setCode("code");
        province1.setDistrict("address");
        province1.setOtherNames(Arrays.asList("value"));
        province1.setChildren(Arrays.asList());
        province1.setVersion(0);
        province1.setYear(2020);
        city.setProvince(province1);
        expectedResult.setCity(city);

        // Run the test
        final District result = districtAreaServiceUnderTest.findDistrictByProvinceCityDistrict("provinceName",
                "cityName", "districtName");

        // Verify the results
        assertEquals(null, result);
    }

    @Test
    public void testFindNewestAreaData() {
        // Setup
        // Run the test
        final DistrictAreaChangeInfo result = districtAreaServiceUnderTest.findNewestAreaData("code");

        // Verify the results
    }

    @Test
    public void testFindDistrictByProvinceAndOtherName() {
        // Setup
        final District expectedResult = new District();
        expectedResult.setParentCode("code");
        expectedResult.setCode("code");
        expectedResult.setDistrict("address");
        expectedResult.setOtherNames(Arrays.asList("value"));
        expectedResult.setChildren(Arrays.asList());
        expectedResult.setVersion(0);
        expectedResult.setYear(2020);
        final Province province = new Province();
        province.setParentCode("code");
        province.setCode("code");
        province.setDistrict("address");
        province.setOtherNames(Arrays.asList("value"));
        province.setChildren(Arrays.asList());
        province.setVersion(0);
        province.setYear(2020);
        expectedResult.setProvince(province);
        final City city = new City();
        city.setParentCode("code");
        city.setCode("code");
        city.setDistrict("address");
        city.setOtherNames(Arrays.asList("value"));
        city.setChildren(Arrays.asList());
        city.setVersion(0);
        city.setYear(2020);
        final Province province1 = new Province();
        province1.setParentCode("code");
        province1.setCode("code");
        province1.setDistrict("address");
        province1.setOtherNames(Arrays.asList("value"));
        province1.setChildren(Arrays.asList());
        province1.setVersion(0);
        province1.setYear(2020);
        city.setProvince(province1);
        expectedResult.setCity(city);

        // Run the test
        final District result = districtAreaServiceUnderTest.findDistrictByProvinceAndOtherName("provinceName",
                "districtName");

        // Verify the results
        assertEquals(null, result);
    }

    @Test
    public void testFindDistrictByProvinceCityDistrictTown() {
        // Setup
        final District expectedResult = new District();
        expectedResult.setParentCode("code");
        expectedResult.setCode("code");
        expectedResult.setDistrict("address");
        expectedResult.setOtherNames(Arrays.asList("value"));
        expectedResult.setChildren(Arrays.asList());
        expectedResult.setVersion(0);
        expectedResult.setYear(2020);
        final Province province = new Province();
        province.setParentCode("code");
        province.setCode("code");
        province.setDistrict("address");
        province.setOtherNames(Arrays.asList("value"));
        province.setChildren(Arrays.asList());
        province.setVersion(0);
        province.setYear(2020);
        expectedResult.setProvince(province);
        final City city = new City();
        city.setParentCode("code");
        city.setCode("code");
        city.setDistrict("address");
        city.setOtherNames(Arrays.asList("value"));
        city.setChildren(Arrays.asList());
        city.setVersion(0);
        city.setYear(2020);
        final Province province1 = new Province();
        province1.setParentCode("code");
        province1.setCode("code");
        province1.setDistrict("address");
        province1.setOtherNames(Arrays.asList("value"));
        province1.setChildren(Arrays.asList());
        province1.setVersion(0);
        province1.setYear(2020);
        city.setProvince(province1);
        expectedResult.setCity(city);

        // Run the test
        final District result = districtAreaServiceUnderTest.findDistrictByProvinceCityDistrictTown("name");

        // Verify the results
        assertEquals(null, result);
    }

    @Test
    public void testFindDistrictByCityDistrict() {
        // Setup
        final District expectedResult = new District();
        expectedResult.setParentCode("code");
        expectedResult.setCode("code");
        expectedResult.setDistrict("address");
        expectedResult.setOtherNames(Arrays.asList("value"));
        expectedResult.setChildren(Arrays.asList());
        expectedResult.setVersion(0);
        expectedResult.setYear(2020);
        final Province province = new Province();
        province.setParentCode("code");
        province.setCode("code");
        province.setDistrict("address");
        province.setOtherNames(Arrays.asList("value"));
        province.setChildren(Arrays.asList());
        province.setVersion(0);
        province.setYear(2020);
        expectedResult.setProvince(province);
        final City city = new City();
        city.setParentCode("code");
        city.setCode("code");
        city.setDistrict("address");
        city.setOtherNames(Arrays.asList("value"));
        city.setChildren(Arrays.asList());
        city.setVersion(0);
        city.setYear(2020);
        final Province province1 = new Province();
        province1.setParentCode("code");
        province1.setCode("code");
        province1.setDistrict("address");
        province1.setOtherNames(Arrays.asList("value"));
        province1.setChildren(Arrays.asList());
        province1.setVersion(0);
        province1.setYear(2020);
        city.setProvince(province1);
        expectedResult.setCity(city);

        // Run the test
        final District result = districtAreaServiceUnderTest.findDistrictByCityDistrict("cityName", "districtName");

        // Verify the results
        assertEquals(null, result);
    }

    @Test
    public void testFindDistrictByProvinceDistrictAndCityDistrict() {
        // Setup
        final District expectedResult = new District();
        expectedResult.setParentCode("code");
        expectedResult.setCode("code");
        expectedResult.setDistrict("address");
        expectedResult.setOtherNames(Arrays.asList("value"));
        expectedResult.setChildren(Arrays.asList());
        expectedResult.setVersion(0);
        expectedResult.setYear(2020);
        final Province province = new Province();
        province.setParentCode("code");
        province.setCode("code");
        province.setDistrict("address");
        province.setOtherNames(Arrays.asList("value"));
        province.setChildren(Arrays.asList());
        province.setVersion(0);
        province.setYear(2020);
        expectedResult.setProvince(province);
        final City city = new City();
        city.setParentCode("code");
        city.setCode("code");
        city.setDistrict("address");
        city.setOtherNames(Arrays.asList("value"));
        city.setChildren(Arrays.asList());
        city.setVersion(0);
        city.setYear(2020);
        final Province province1 = new Province();
        province1.setParentCode("code");
        province1.setCode("code");
        province1.setDistrict("address");
        province1.setOtherNames(Arrays.asList("value"));
        province1.setChildren(Arrays.asList());
        province1.setVersion(0);
        province1.setYear(2020);
        city.setProvince(province1);
        expectedResult.setCity(city);

        // Run the test
        final District result = districtAreaServiceUnderTest.findDistrictByProvinceDistrictAndCityDistrict(
                "provinceName", "cityName", "districtName");

        // Verify the results
        assertEquals(null, result);
    }

    @Test
    public void testFindCityByProvinceCity() {
        // Setup
        final City expectedResult = new City();
        expectedResult.setParentCode("code");
        expectedResult.setCode("code");
        expectedResult.setDistrict("address");
        expectedResult.setOtherNames(Arrays.asList("value"));
        expectedResult.setChildren(Arrays.asList());
        expectedResult.setVersion(0);
        expectedResult.setYear(2020);
        final Province province = new Province();
        province.setParentCode("code");
        province.setCode("code");
        province.setDistrict("address");
        province.setOtherNames(Arrays.asList("value"));
        province.setChildren(Arrays.asList());
        province.setVersion(0);
        province.setYear(2020);
        expectedResult.setProvince(province);

        // Run the test
        final City result = districtAreaServiceUnderTest.findCityByProvinceCity("provinceName", "cityName");

        // Verify the results
        assertEquals(null, result);
    }

    @Test
    public void testFindCityByCityName() {
        // Setup
        final City expectedResult = new City();
        expectedResult.setParentCode("code");
        expectedResult.setCode("code");
        expectedResult.setDistrict("address");
        expectedResult.setOtherNames(Arrays.asList("value"));
        expectedResult.setChildren(Arrays.asList());
        expectedResult.setVersion(0);
        expectedResult.setYear(2020);
        final Province province = new Province();
        province.setParentCode("code");
        province.setCode("code");
        province.setDistrict("address");
        province.setOtherNames(Arrays.asList("value"));
        province.setChildren(Arrays.asList());
        province.setVersion(0);
        province.setYear(2020);
        expectedResult.setProvince(province);

        // Run the test
        final City result = districtAreaServiceUnderTest.findCityByCityName("shanghai");

        // Verify the results
        assertEquals(null, result);
    }

    @Test
    public void testFindProvinceByName() {
        // Setup
        final Province expectedResult = new Province();
        expectedResult.setParentCode("code");
        expectedResult.setCode("code");
        expectedResult.setDistrict("address");
        expectedResult.setOtherNames(Arrays.asList("value"));
        expectedResult.setChildren(Arrays.asList());
        expectedResult.setVersion(0);
        expectedResult.setYear(2020);

        // Run the test
        final Province result = districtAreaServiceUnderTest.findProvinceByName("name");

        // Verify the results
        assertEquals(null, result);
    }

    @Test
    public void testFindByCode() {
        // Setup
        final AreaData expectedResult = null;

        // Run the test
        final AreaData result = districtAreaServiceUnderTest.findByCode("code");

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testFindAreaByCompanyName() {
        // Setup
        final AreaData expectedResult = null;

        // Run the test
        final AreaData result = districtAreaServiceUnderTest.findAreaByCompanyName("companyName");

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testFindByProvinceName2Char() {
        // Setup
        final Province province = new Province();
        province.setParentCode("code");
        province.setCode("code");
        province.setDistrict("address");
        province.setOtherNames(Arrays.asList("value"));
        province.setChildren(Arrays.asList());
        province.setVersion(0);
        province.setYear(2020);
        final List<Province> expectedResult = Arrays.asList(province);

        // Run the test
        final List<Province> result = districtAreaServiceUnderTest.findByProvinceName2Char("provinceName2Char");

        // Verify the results
        assertEquals(null, result);
    }

    @Test
    public void testGetAllCities() {
        // Setup
        final City city = new City();
        city.setParentCode("code");
        city.setCode("code");
        city.setDistrict("address");
        city.setOtherNames(Arrays.asList("value"));
        city.setChildren(Arrays.asList());
        city.setVersion(0);
        city.setYear(2020);
        final Province province = new Province();
        province.setParentCode("code");
        province.setCode("code");
        province.setDistrict("address");
        province.setOtherNames(Arrays.asList("value"));
        province.setChildren(Arrays.asList());
        province.setVersion(0);
        province.setYear(2020);
        city.setProvince(province);
        final List<City> expectedResult = Arrays.asList(city);

        // Run the test
        final List<City> result = districtAreaServiceUnderTest.getAllCities();

        // Verify the results
        assertEquals(null, result);
    }

    @Test
    public void testGetAllDistricts() {
        // Setup
        final District district = new District();
        district.setParentCode("code");
        district.setCode("code");
        district.setDistrict("address");
        district.setOtherNames(Arrays.asList("value"));
        district.setChildren(Arrays.asList());
        district.setVersion(0);
        district.setYear(2020);
        final Province province = new Province();
        province.setParentCode("code");
        province.setCode("code");
        province.setDistrict("address");
        province.setOtherNames(Arrays.asList("value"));
        province.setChildren(Arrays.asList());
        province.setVersion(0);
        province.setYear(2020);
        district.setProvince(province);
        final City city = new City();
        city.setParentCode("code");
        city.setCode("code");
        city.setDistrict("address");
        city.setOtherNames(Arrays.asList("value"));
        city.setChildren(Arrays.asList());
        city.setVersion(0);
        city.setYear(2020);
        final Province province1 = new Province();
        province1.setParentCode("code");
        province1.setCode("code");
        province1.setDistrict("address");
        province1.setOtherNames(Arrays.asList("value"));
        province1.setChildren(Arrays.asList());
        province1.setVersion(0);
        province1.setYear(2020);
        city.setProvince(province1);
        district.setCity(city);
        final List<District> expectedResult = Arrays.asList(district);

        // Run the test
        final List<District> result = districtAreaServiceUnderTest.getAllDistricts();

        // Verify the results
        assertEquals(null, result);
    }
}
