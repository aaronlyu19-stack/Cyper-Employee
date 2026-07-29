package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.req.CustomerMobileReq;
import cn.caijiajia.customercenter.base.req.customer.*;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressForm;
import cn.caijiajia.customercenter.base.resp.CustomerEventDto;
import cn.caijiajia.customercenter.base.resp.customer.*;
import cn.caijiajia.customercenter.card.consumer.DeleteCardConsumer;
import cn.caijiajia.customercenter.card.service.CardService;
import cn.caijiajia.customercenter.customer.bo.CustomerInfoBaseBo;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.configuration.CustomerSwitchConfigs;
import cn.caijiajia.customercenter.customer.feignclient.LbsdataFeignClient;
import cn.caijiajia.customercenter.customer.feignclient.reps.LbsInfoBO;
import cn.caijiajia.customercenter.customer.po.*;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.service.*;
import cn.caijiajia.customercenter.customer.verify.CustomerVerify;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.ImmutableSet;
import org.apache.commons.compress.utils.Sets;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ConfigurationException;
import org.modelmapper.MappingException;
import org.modelmapper.ModelMapper;

import java.util.*;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CustomerServiceImplTest {

    @Mock
    private ICustomerMainService customerMainService;
    @Mock
    private ICustomerChannelService mockCustomerChannelService;
    @Mock
    private ICustomerContactService mockCustomerContactService;
    @Mock
    private ICustomerWorkService mockCustomerWorkService;
    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private CustomerSnapshotService mockCustomerSnapshotService;
    @Mock
    private CustomerVerify mockCustomerVerify;
    @Mock
    private ICustomerHashService mockCustomerHashService;
    @Mock
    private CardService mockCardService;
    @Mock
    private ICustomerEducationService mockCustomerEducationService;
    @Mock
    private CustomerProducer mockCustomerProducer;
    @Mock
    private LbsdataFeignClient mockLbsdataFeignClient;
    @Mock
    private CustomerFixService mockCustomerFixService;
    @Mock
    private ImagedataService mockImagedataService;
    @Mock
    private CharacterFilterService mockCharacterFilterService;
    @Mock
    private CommonConfigs mockCommonConfigs;
    @Mock
    private CustomerSwitchConfigs customerSwitchConfigs;
    @Mock
    private CustomerConfigs customerConfigs;
    @Mock
    private DeleteCardConsumer mockDeleteCardConsumer;

    @InjectMocks
    private CustomerServiceImpl customerServiceImplUnderTest;

    public static final Set<CustomerInfoType> ALL_TYPE = ImmutableSet.of(CustomerInfoType.MAIN_INFO, CustomerInfoType.CONTACT_INFO,
            CustomerInfoType.ADDRESS_INFO, CustomerInfoType.MOBILE_INFO, CustomerInfoType.IMAGE_INFO, CustomerInfoType.CHANNEL_INFO);

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        // Mock ImageQueryConfig to avoid NPE in findCustomer methods
        cn.caijiajia.customercenter.customer.bo.ImageQueryConfig imageQueryConfig =
            new cn.caijiajia.customercenter.customer.bo.ImageQueryConfig();
        imageQueryConfig.setQueryMainInfoSwitch(false);
        when(customerConfigs.getCustomerImageConfig()).thenReturn(imageQueryConfig);
    }

    @Test
    public void testPreCreate() {
        // Setup
        final CustomerPreCreateReq req = new CustomerPreCreateReq();
        req.setUid("uid");
        req.setCustomerNo("customerNo");
        req.setScene(SceneEnum.FLASH_PAY);
        req.setBizSerial("bizSerial");
        req.setChannel("channel");
        req.setReason("reason");

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);
        when(customerMainService.createCustomer(any(CustomerCreateReq.class), any(CustomerRealnameStatus.class))).thenReturn(customerMainInfo);

        // Run the test
        final String result = customerServiceImplUnderTest.preCreate(req);

        // Verify the results
        assertThat(result).isEqualTo("customerNo");
    }


    @Test
    public void testPreCreate_CustomerVerifyThrowsCjjClientException() {
        // Setup
        final CustomerPreCreateReq req = new CustomerPreCreateReq();
        req.setUid("uid");
        req.setCustomerNo("customerNo");
        req.setScene(SceneEnum.FLASH_PAY);
        req.setBizSerial("bizSerial");
        req.setChannel("channel");
        req.setReason("reason");

        when(customerMainService.findCustomerByUid("uid")).thenReturn(null);

        // Configure CustomerVerify.customerPreCreateVerify(...).
        final CustomerPreCreateReq req1 = new CustomerPreCreateReq();
        req1.setUid("uid");
        req1.setCustomerNo("customerNo");
        req1.setScene(SceneEnum.FLASH_PAY);
        req1.setBizSerial("bizSerial");
        req1.setChannel("channel");
        req1.setReason("reason");
        doThrow(CjjClientException.class).when(mockCustomerVerify).customerPreCreateVerify(req1);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.preCreate(req)).isInstanceOf(CjjClientException.class);
    }

    @Test
    public void testCreate() {
        // Setup
        final CustomerCreateReq req = CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build();
        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Configure LbsdataFeignClient.getLbsByUid(...).
        final LbsInfoBO lbsInfoBO = LbsInfoBO.builder()
                .province("province")
                .city("city")
                .district("district")
                .address("address")
                .meridian("longitude")
                .parallel("latitude")
                .build();
        when(mockLbsdataFeignClient.getLbsByUid("uid")).thenReturn(lbsInfoBO);

        // Configure ICustomerMainService.createCustomerMainInfo(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.createCustomerMainInfo(any(CustomerCreateReq.class))).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerMobileReq customerMobileReq = CustomerMobileReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .mobileType(MobileTypeEnum.REIGSTER)
                .isValid(false)
                .build();
        when(mockModelMapper.map(any(CustomerCreateReq.class), eq(CustomerMobileReq.class))).thenReturn(customerMobileReq);

        when(customerConfigs.getCertificateValidToLongTermList()).thenReturn(Sets.newHashSet("9999.12.31", "9999.01.01", "2999.12.31", "2999.01.01", "2099.01.01", "2099.12.31"));

        // Run the test
        final String result = customerServiceImplUnderTest.create(req);

        // Verify the results
        assertThat(result).isEqualTo("customerNo");
        verify(mockCustomerVerify).customerCreateVerify(any(CustomerCreateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setRecognitionInfo("recognitionInfoJson");
        verify(mockCustomerChannelService).createCustomerChannelInfo(any(CustomerCreateReq.class));
        verify(mockCustomerContactService).createCustomerContactInfo(any(CustomerCreateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerContactService).createCustomerAddress(any(CustomerCreateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerContactService).createCustomerMobileHandle(any(CustomerCreateReq.class));
        verify(mockCustomerContactService).addCustomerMobile(CustomerMobileReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .mobileType(MobileTypeEnum.REIGSTER)
                .isValid(false)
                .build());
        verify(customerMainService).updateAddressId("customerNo", "uid", 0L, 0L);
        verify(mockCustomerWorkService).createCustomerWorkInfo(any(CustomerCreateReq.class));
        verify(mockCustomerHashService).saveOrUpdateCustomerHash(any(CustomerInfoBaseBo.class));
        verify(mockCardService).dealCardRealName("uid", "customerNo", "certificateNo");
        verify(mockCustomerEducationService).saveCustomerEducation(any(CustomerEducationReq.class));
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
    }

    @Test
    public void testCreate_LbsdataFeignClientReturnsNull() {
        // Setup
        final CustomerCreateReq req = CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build();
        when(mockLbsdataFeignClient.getLbsByUid("uid")).thenReturn(null);

        // Configure ICustomerMainService.createCustomerMainInfo(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.createCustomerMainInfo(any(CustomerCreateReq.class))).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerMobileReq customerMobileReq = CustomerMobileReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .mobileType(MobileTypeEnum.REIGSTER)
                .isValid(false)
                .build();
        when(mockModelMapper.map(any(CustomerCreateReq.class), eq(CustomerMobileReq.class))).thenReturn(customerMobileReq);

        when(customerConfigs.getCertificateValidToLongTermList()).thenReturn(Sets.newHashSet("9999.12.31", "9999.01.01", "2999.12.31", "2999.01.01", "2099.01.01", "2099.12.31"));

        // Run the test
        final String result = customerServiceImplUnderTest.create(req);

        // Verify the results
        assertThat(result).isEqualTo("customerNo");
        verify(mockCustomerVerify).customerCreateVerify(any(CustomerCreateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setRecognitionInfo("recognitionInfoJson");
        verify(mockCustomerChannelService).createCustomerChannelInfo(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build());
        verify(mockCustomerContactService).createCustomerContactInfo(any(CustomerCreateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerContactService).createCustomerAddress(eq(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build()), any(CustomerMainInfo.class));
        verify(mockCustomerContactService).createCustomerMobileHandle(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build());
        verify(mockCustomerContactService).addCustomerMobile(CustomerMobileReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .mobileType(MobileTypeEnum.REIGSTER)
                .isValid(false)
                .build());
        verify(customerMainService).updateAddressId("customerNo", "uid", 0L, 0L);
        verify(mockCustomerWorkService).createCustomerWorkInfo(any(CustomerCreateReq.class));
        verify(mockCustomerHashService).saveOrUpdateCustomerHash(any(CustomerInfoBaseBo.class));
        verify(mockCardService).dealCardRealName("uid", "customerNo", "certificateNo");
        verify(mockCustomerEducationService).saveCustomerEducation(any(CustomerEducationReq.class));
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
    }

    @Test
    public void testCreate_CustomerVerifyThrowsCjjClientException() {
        // Setup
        final CustomerCreateReq req = CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build();
        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        doThrow(CjjClientException.class).when(mockCustomerVerify).customerCreateVerify(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build(), customerMainInfo);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.create(req)).isInstanceOf(CjjClientException.class);
    }

    @Test
    public void testCreate_ModelMapperThrowsConfigurationException() {
        // Setup
        final CustomerCreateReq req = CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build();
        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Configure ICustomerMainService.createCustomerMainInfo(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.createCustomerMainInfo(any(CustomerCreateReq.class))).thenReturn(customerMainInfo);

        when(mockModelMapper.map(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build(), CustomerMobileReq.class)).thenThrow(ConfigurationException.class);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.create(req)).isInstanceOf(ConfigurationException.class);
        verify(mockCustomerVerify).customerCreateVerify(any(CustomerCreateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setRecognitionInfo("recognitionInfoJson");
        verify(mockCustomerChannelService).createCustomerChannelInfo(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build());
        verify(mockCustomerContactService).createCustomerContactInfo(any(CustomerCreateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerContactService).createCustomerAddress(eq(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build()), any(CustomerMainInfo.class));
        verify(mockCustomerContactService).createCustomerMobileHandle(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build());
    }

    @Test
    public void testCreate_ModelMapperThrowsMappingException() {
        // Setup
        final CustomerCreateReq req = CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build();
        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Configure ICustomerMainService.createCustomerMainInfo(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.createCustomerMainInfo(any(CustomerCreateReq.class))).thenReturn(customerMainInfo);

        when(mockModelMapper.map(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build(), CustomerMobileReq.class)).thenThrow(MappingException.class);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.create(req)).isInstanceOf(MappingException.class);
        verify(mockCustomerVerify).customerCreateVerify(any(CustomerCreateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setRecognitionInfo("recognitionInfoJson");
        verify(mockCustomerChannelService).createCustomerChannelInfo(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build());
        verify(mockCustomerContactService).createCustomerContactInfo(any(CustomerCreateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerContactService).createCustomerAddress(eq(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build()), any(CustomerMainInfo.class));
        verify(mockCustomerContactService).createCustomerMobileHandle(CustomerCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .birthday("1980.11.11")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .address("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .addressRecognitionType(DataRecognitionType.MANUAL)
                .addressRecognitionSerial("addressRecognitionSerial")
                .build());
    }

    @Test
    public void testRealName() {
        // Setup
        final CustomerRealNameReq realNameReq = CustomerRealNameReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .realnameStatus(CustomerRealnameStatus.TO_REALNAME)
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);
        when(customerMainService.findCustomerNotCache("uid", "customerNo")).thenReturn(customerMainInfo);

        // Run the test
        final String result = customerServiceImplUnderTest.realName(realNameReq);

        // Verify the results
        assertThat(result).isEqualTo("customerNo");
        verify(mockCustomerVerify).realNameVerify(eq(CustomerRealNameReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .realnameStatus(CustomerRealnameStatus.TO_REALNAME)
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build()), any(CustomerMainInfo.class));
        verify(mockCardService).dealCardRealName("uid", "customerNo", "certificateNo");
        verify(customerMainService).updateCustomerRealnameStatus(any(CustomerMainInfo.class),
                eq(CustomerRealnameStatus.TO_REALNAME), eq(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
    }

    @Test
    public void testRealName_CustomerVerifyThrowsCjjClientException() {
        // Setup
        final CustomerRealNameReq realNameReq = CustomerRealNameReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .realnameStatus(CustomerRealnameStatus.TO_REALNAME)
                .realnameTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);
        when(customerMainService.findCustomerNotCache("uid", "customerNo")).thenReturn(customerMainInfo);

        doThrow(CjjClientException.class).when(mockCustomerVerify).realNameVerify(any(CustomerRealNameReq.class), any(CustomerMainInfo.class));

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.realName(realNameReq))
                .isInstanceOf(CjjClientException.class);
    }

    @Test
    public void testFindCustomer() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final CustomerInfoDto expectedResult = CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        // Configure ICustomerChannelService.findChannelCustomer(...).
        final CustomerChannelInfo customerChannelInfo = CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build();
        when(mockCustomerChannelService.findChannelCustomer("uid", "channel")).thenReturn(customerChannelInfo);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final CustomerInfoDto result = customerServiceImplUnderTest.findCustomer(customerQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build()), any(CustomerMainInfo.class));
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomer_CustomerVerifyThrowsCjjClientException() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        doThrow(CjjClientException.class).when(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build()), any(CustomerMainInfo.class));

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.findCustomer(customerQueryReq))
                .isInstanceOf(CjjClientException.class);
    }

    @Test
    public void testFindCustomer_ModelMapperThrowsConfigurationException() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenThrow(ConfigurationException.class);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.findCustomer(customerQueryReq))
                .isInstanceOf(ConfigurationException.class);
        verify(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build()), any(CustomerMainInfo.class));
    }

    @Test
    public void testFindCustomer_ModelMapperThrowsMappingException() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenThrow(MappingException.class);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.findCustomer(customerQueryReq))
                .isInstanceOf(MappingException.class);
        verify(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build()), any(CustomerMainInfo.class));
    }

    @Test
    public void testFindCustomer_ICustomerChannelServiceFindChannelByUidReturnsNoItems() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final CustomerInfoDto expectedResult = CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(Collections.emptyList());

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final CustomerInfoDto result = customerServiceImplUnderTest.findCustomer(customerQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build()), any(CustomerMainInfo.class));
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomer_ICustomerChannelServiceFindChannelCustomerReturnsNull() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final CustomerInfoDto expectedResult = CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        when(mockCustomerChannelService.findChannelCustomer("uid", "channel")).thenReturn(null);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);
        when(customerSwitchConfigs.getQueryCustomerInfoSwitch()).thenReturn(1);

        // Run the test
        final CustomerInfoDto result = customerServiceImplUnderTest.findCustomer(customerQueryReq);

        // Verify the results
        assertThat(result.getCustomerNo()).isEqualTo(expectedResult.getCustomerNo());
        verify(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(ALL_TYPE)
                .build()), any(CustomerMainInfo.class));
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());

    }

    @Test
    public void testFindCustomer_ICustomerContactServiceFindContactListReturnsNoItems() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final CustomerInfoDto expectedResult = CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(Collections.emptyList());

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final CustomerInfoDto result = customerServiceImplUnderTest.findCustomer(customerQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build()), any(CustomerMainInfo.class));
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomer_ICustomerWorkServiceReturnsNoItems() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final CustomerInfoDto expectedResult = CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(Collections.emptyList());

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final CustomerInfoDto result = customerServiceImplUnderTest.findCustomer(customerQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build()), any(CustomerMainInfo.class));
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomer_ICustomerEducationServiceReturnsNull() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final CustomerInfoDto expectedResult = CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(null);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final CustomerInfoDto result = customerServiceImplUnderTest.findCustomer(customerQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build()), any(CustomerMainInfo.class));
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomer_ICustomerEducationServiceReturnsNoItems() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final CustomerInfoDto expectedResult = CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(Collections.emptyList());

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final CustomerInfoDto result = customerServiceImplUnderTest.findCustomer(customerQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build()), any(CustomerMainInfo.class));
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomer_ICustomerContactServiceFindAddressListReturnsNoItems() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final CustomerInfoDto expectedResult = CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(Collections.emptyList());

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final CustomerInfoDto result = customerServiceImplUnderTest.findCustomer(customerQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build()), any(CustomerMainInfo.class));
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomer_ICustomerContactServiceFindMoblieListReturnsNoItems() {
        // Setup
        final CustomerQueryReq customerQueryReq = CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final CustomerInfoDto expectedResult = CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo", CertificateType.ID_CARD,
                "certificateNo")).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(Collections.emptyList());

        // Run the test
        final CustomerInfoDto result = customerServiceImplUnderTest.findCustomer(customerQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(eq(CustomerQueryReq.builder()
                .customerNo("customerNo")
                .uid("uid")
                .channel("channel")
                .certificateType(CertificateType.ID_CARD)
                .certificateNo("certificateNo")
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build()), any(CustomerMainInfo.class));
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testCustomerCloseAction() {
        // Setup
        final CustomerCloseActionReq closeActionReq = CustomerCloseActionReq.builder()
                .uid("uid")
                .bizSerial("bizSerial")
                .reason("reason")
                .build();
        final CustomerCloseActionResult expectedResult = CustomerCloseActionResult.builder()
                .result(false)
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);

        // Run the test
        final CustomerCloseActionResult result = customerServiceImplUnderTest.customerCloseAction(closeActionReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerSnapshotService).executeWithLockAndRecordLog(any(Supplier.class), any(BaseReq.class), eq(ActionEnum.UPDATE), eq("operator"));
        verify(mockCustomerProducer).customerEvent(CustomerEventDto.builder()
                .uid("uid")
                .channel("channel")
                .customerNo("customerNo")
                .eventTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .eventSerial("bizSerial")
                .eventType(CustomerEventType.PRE_CREATE)
                .build());
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
        verify(mockDeleteCardConsumer).receiveUserCloseMsg("msg");
        verify(mockCustomerProducer).sendCustomerCloseActionMsg("uid");
    }

    @Test
    public void testCustomerCloseAction_ICustomerMainServiceFindCustomerReturnsNull() {
        // Setup
        final CustomerCloseActionReq closeActionReq = CustomerCloseActionReq.builder()
                .uid("uid")
                .bizSerial("bizSerial")
                .reason("reason")
                .build();
        final CustomerCloseActionResult expectedResult = CustomerCloseActionResult.builder()
                .result(false)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(null);

        // Run the test
        final CustomerCloseActionResult result = customerServiceImplUnderTest.customerCloseAction(closeActionReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerStatusUpdateVerify(eq(CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build()), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setBeforeMainInfo(any(CustomerMainInfo.class));
        verify(customerMainService).updateCustomerStatus(any(CustomerMainInfo.class),
                eq(CustomerStatusEnum.ACTIVE));
        verify(mockCustomerSnapshotService).setAfterMainInfo(any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).executeWithLockAndRecordLog(any(Supplier.class), any(BaseReq.class), eq(ActionEnum.UPDATE), eq("operator"));
        verify(mockCustomerProducer).customerEvent(CustomerEventDto.builder()
                .uid("uid")
                .channel("channel")
                .customerNo("customerNo")
                .eventTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .eventSerial("bizSerial")
                .eventType(CustomerEventType.PRE_CREATE)
                .build());
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
        verify(mockDeleteCardConsumer).receiveUserCloseMsg("msg");
        verify(mockCustomerProducer).sendCustomerCloseActionMsg("uid");
    }

    @Test
    public void testCustomerCloseAction_CustomerVerifyThrowsCjjClientException() {
        // Setup
        final CustomerCloseActionReq closeActionReq = CustomerCloseActionReq.builder()
                .uid("uid")
                .bizSerial("bizSerial")
                .reason("reason")
                .build();
        final CustomerCloseActionResult expectedResult = CustomerCloseActionResult.builder()
                .result(false)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(null);
        doThrow(CjjClientException.class).when(mockCustomerVerify).customerStatusUpdateVerify(
                eq(CustomerStatusReq.builder()
                        .uid("uid")
                        .customerNo("customerNo")
                        .scene(SceneEnum.FLASH_PAY)
                        .bizSerial("bizSerial")
                        .channel("channel")
                        .reason("reason")
                        .operator("operator")
                        .build()), any(CustomerMainInfo.class));

        // Run the test
        final CustomerCloseActionResult result = customerServiceImplUnderTest.customerCloseAction(closeActionReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void testFindCustomerBatch() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final List<CustomerInfoDto> expectedResult = Collections.singletonList(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());

        // Configure ICustomerMainService.findCustomerBatch(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(customerMainInfos);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        // Configure ICustomerChannelService.findChannelCustomer(...).
        final CustomerChannelInfo customerChannelInfo = CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build();
        when(mockCustomerChannelService.findChannelCustomer("uid", "channel")).thenReturn(customerChannelInfo);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final List<CustomerInfoDto> result = customerServiceImplUnderTest.findCustomerBatch(batchQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomerBatch_CustomerVerifyThrowsCjjClientException() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        doThrow(CjjClientException.class).when(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.findCustomerBatch(batchQueryReq))
                .isInstanceOf(CjjClientException.class);
    }

    @Test
    public void testFindCustomerBatch_ICustomerMainServiceReturnsNoItems() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(Collections.emptyList());

        // Run the test
        final List<CustomerInfoDto> result = customerServiceImplUnderTest.findCustomerBatch(batchQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(Collections.emptyList());
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
    }

    @Test
    public void testFindCustomerBatch_ModelMapperThrowsConfigurationException() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();

        // Configure ICustomerMainService.findCustomerBatch(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(customerMainInfos);

        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenThrow(ConfigurationException.class);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.findCustomerBatch(batchQueryReq))
                .isInstanceOf(ConfigurationException.class);
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
    }

    @Test
    public void testFindCustomerBatch_ModelMapperThrowsMappingException() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();

        // Configure ICustomerMainService.findCustomerBatch(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(customerMainInfos);

        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenThrow(MappingException.class);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.findCustomerBatch(batchQueryReq))
                .isInstanceOf(MappingException.class);
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
    }

    @Test
    public void testFindCustomerBatch_ICustomerChannelServiceFindChannelByUidReturnsNoItems() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final List<CustomerInfoDto> expectedResult = Collections.singletonList(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());

        // Configure ICustomerMainService.findCustomerBatch(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(customerMainInfos);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(Collections.emptyList());

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final List<CustomerInfoDto> result = customerServiceImplUnderTest.findCustomerBatch(batchQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomerBatch_ICustomerChannelServiceFindChannelCustomerReturnsNull() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final List<CustomerInfoDto> expectedResult = Collections.singletonList(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());

        // Configure ICustomerMainService.findCustomerBatch(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(customerMainInfos);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        when(mockCustomerChannelService.findChannelCustomer("uid", "channel")).thenReturn(null);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final List<CustomerInfoDto> result = customerServiceImplUnderTest.findCustomerBatch(batchQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomerBatch_ICustomerContactServiceFindContactListReturnsNoItems() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final List<CustomerInfoDto> expectedResult = Collections.singletonList(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());

        // Configure ICustomerMainService.findCustomerBatch(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(customerMainInfos);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(Collections.emptyList());

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final List<CustomerInfoDto> result = customerServiceImplUnderTest.findCustomerBatch(batchQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomerBatch_ICustomerWorkServiceReturnsNoItems() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final List<CustomerInfoDto> expectedResult = Collections.singletonList(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());

        // Configure ICustomerMainService.findCustomerBatch(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(customerMainInfos);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(Collections.emptyList());

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final List<CustomerInfoDto> result = customerServiceImplUnderTest.findCustomerBatch(batchQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomerBatch_ICustomerEducationServiceReturnsNull() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final List<CustomerInfoDto> expectedResult = Collections.singletonList(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());

        // Configure ICustomerMainService.findCustomerBatch(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(customerMainInfos);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(null);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final List<CustomerInfoDto> result = customerServiceImplUnderTest.findCustomerBatch(batchQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomerBatch_ICustomerEducationServiceReturnsNoItems() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final List<CustomerInfoDto> expectedResult = Collections.singletonList(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());

        // Configure ICustomerMainService.findCustomerBatch(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(customerMainInfos);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.lastChannelInfo("uid")).thenReturn(customerChannelInfos.get(0));

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(Collections.emptyList());

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findCustomerAddress(any(CustomerMainInfo.class)))
                .thenReturn(customerAddressDtos);

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.lastMobileInfo("customerNo", MobileTypeEnum.AUDIT)).thenReturn(customerMobileInfos);

        // Run the test
        final List<CustomerInfoDto> result = customerServiceImplUnderTest.findCustomerBatch(batchQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomerBatch_ICustomerContactServiceFindAddressListReturnsNoItems() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final List<CustomerInfoDto> expectedResult = Collections.singletonList(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());

        // Configure ICustomerMainService.findCustomerBatch(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(customerMainInfos);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(Collections.emptyList());

        // Configure ICustomerContactService.findMoblieList(...).
        final List<CustomerMobileInfo> customerMobileInfos = Collections.singletonList(CustomerMobileInfo.builder().build());
        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(customerMobileInfos);

        // Run the test
        final List<CustomerInfoDto> result = customerServiceImplUnderTest.findCustomerBatch(batchQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testFindCustomerBatch_ICustomerContactServiceFindMoblieListReturnsNoItems() {
        // Setup
        final CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build();
        final List<CustomerInfoDto> expectedResult = Collections.singletonList(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());

        // Configure ICustomerMainService.findCustomerBatch(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerBatch(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build())).thenReturn(customerMainInfos);

        // Configure ModelMapper.map(...).
        final CustomerMainDto customerMainDto = CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build();
        when(mockModelMapper.map(any(Object.class), eq(CustomerMainDto.class))).thenReturn(customerMainDto);

        // Configure ICustomerChannelService.findChannelByUid(...).
        final List<CustomerChannelInfo> customerChannelInfos = Collections.singletonList(CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build());
        when(mockCustomerChannelService.channelInfoList("uid")).thenReturn(customerChannelInfos);

        // Configure ICustomerContactService.findContactList(...).
        final List<CustomerContactInfo> customerContactInfos = Collections.singletonList(CustomerContactInfo.builder().build());
        when(mockCustomerContactService.findContactList("uid", "channel", false)).thenReturn(customerContactInfos);

        // Configure ICustomerWorkService.findWorkInfo(...).
        final CustomerWorkInfo customerWorkInfo = new CustomerWorkInfo();
        customerWorkInfo.setId(0L);
        customerWorkInfo.setUid("uid");
        customerWorkInfo.setCustomerNo("customerNo");
        customerWorkInfo.setChannel("channel");
        customerWorkInfo.setWorkStatus("workStatus");
        final List<CustomerWorkInfo> customerWorkInfos = Collections.singletonList(customerWorkInfo);
        when(mockCustomerWorkService.findWorkInfo("uid", "channel", false)).thenReturn(customerWorkInfos);

        // Configure ICustomerEducationService.findCustomerEducation(...).
        final CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setId(0L);
        customerEducationInfo.setUid("uid");
        customerEducationInfo.setCustomerNo("customerNo");
        customerEducationInfo.setChannel("channel");
        customerEducationInfo.setAcademic("academic");
        final List<CustomerEducationInfo> customerEducationInfos = Collections.singletonList(customerEducationInfo);
        when(mockCustomerEducationService.findCustomerEducation("uid", "channel")).thenReturn(customerEducationInfos);

        // Configure ICustomerContactService.findAddressList(...).
        final List<CustomerAddressDto> customerAddressDtos = Collections.singletonList(CustomerAddressDto.builder()
                .id(0L)
                .build());
        when(mockCustomerContactService.findAddressList("uid", "channel", "addressType"))
                .thenReturn(customerAddressDtos);

        when(mockCustomerContactService.findMoblieList("uid", "channel")).thenReturn(Collections.emptyList());

        // Run the test
        final List<CustomerInfoDto> result = customerServiceImplUnderTest.findCustomerBatch(batchQueryReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockCustomerVerify).customerQueryVerify(CustomerBatchQueryReq.builder()
                .customerInfoTypeSet(new HashSet<>(ALL_TYPE))
                .build());
        verify(mockImagedataService).handleIdCard(CustomerMainDto.builder()
                .realname(false)
                .applyAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .residenceAddress(CustomerAddressDto.builder()
                        .id(0L)
                        .build())
                .build());
        verify(mockCharacterFilterService).filterCustomerInfo(CustomerInfoDto.builder()
                .uid("uid")
                .customerNo("customerNo")
                .customerMainDto(CustomerMainDto.builder()
                        .realname(false)
                        .applyAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .residenceAddress(CustomerAddressDto.builder()
                                .id(0L)
                                .build())
                        .build())
                .customerChannelDtoList(Collections.singletonList(CustomerChannelDto.builder().build()))
                .customerContactDtoList(Collections.singletonList(CustomerContactDto.builder().build()))
                .customerWorkDtoList(Collections.singletonList(CustomerWorkDto.builder().build()))
                .customerEducationDtoList(Collections.singletonList(new CustomerEducationDto()))
                .customerAddressDtoList(Collections.singletonList(CustomerAddressDto.builder()
                        .id(0L)
                        .build()))
                .customerMobileDtoList(Collections.singletonList(CustomerMobileDto.builder().build()))
                .build());
    }

    @Test
    public void testUpdateInfo() {
        // Setup
        final CustomerUpdateReq req = CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);
        when(customerMainService.findCustomerNotCache("uid", "customerNo")).thenReturn(customerMainInfo);

        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Configure LbsdataFeignClient.getLbsByUid(...).
        final LbsInfoBO lbsInfoBO = LbsInfoBO.builder()
                .province("province")
                .city("city")
                .district("district")
                .address("address")
                .meridian("longitude")
                .parallel("latitude")
                .build();
        when(mockLbsdataFeignClient.getLbsByUid("uid")).thenReturn(lbsInfoBO);

        // Configure ICustomerMainService.updateCustomer(...).
        final CustomerMainInfo customerMainInfo1 = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.updateCustomer(CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build())).thenReturn(customerMainInfo1);

        // Configure ModelMapper.map(...).
        final CustomerChannelInfo customerChannelInfo = CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build();
        when(mockModelMapper.map(any(CustomerUpdateReq.class), eq(CustomerChannelInfo.class))).thenReturn(customerChannelInfo);
        // Mock CustomerUpdateReq to CustomerMobileReq conversion
        when(mockModelMapper.map(any(CustomerUpdateReq.class), eq(CustomerMobileReq.class)))
            .thenReturn(CustomerMobileReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .mobile("13167000976")
                .build());

        // Mock CustomerAddressForm to CustomerAddressCreateReq conversion
        when(mockModelMapper.map(any(CustomerAddressForm.class), eq(CustomerAddressCreateReq.class)))
            .thenReturn(CustomerAddressCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                .address("address")
                .build());

        when(mockCustomerContactService.addAddress(any(CustomerAddressCreateReq.class))).thenReturn(0L);

        // Mock CustomerUpdateReq to CustomerEducationReq conversion
        when(mockModelMapper.map(any(CustomerUpdateReq.class), eq(CustomerEducationReq.class)))
            .thenReturn(CustomerEducationReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .academic(AcademicEnum.DOCTOR)
                .build());

        // Run the test
        final boolean result = customerServiceImplUnderTest.updateInfo(req);

        // Verify the results
        assertThat(result).isTrue();
        verify(mockCustomerVerify).customerUpdateVerify(any(CustomerUpdateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerHashService).saveOrUpdateCustomerHash(any(CustomerInfoBaseBo.class));
        verify(mockCustomerChannelService).updateChannelCustomer(any(CustomerChannelInfo.class));
        verify(mockCustomerContactService).addCustomerMobile(any(CustomerMobileReq.class));
        verify(mockCustomerEducationService).saveCustomerEducation(any(CustomerEducationReq.class));
        verify(customerMainService).updateAddressId("customerNo", "uid", 0L, 0L);
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
    }

    @Test
    public void testUpdateInfo_LbsdataFeignClientReturnsNull() {
        // Setup
        final CustomerUpdateReq req = CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);
        when(customerMainService.findCustomerNotCache("uid", "customerNo")).thenReturn(customerMainInfo);

        when(mockLbsdataFeignClient.getLbsByUid("uid")).thenReturn(null);

        // Configure ICustomerMainService.updateCustomer(...).
        final CustomerMainInfo customerMainInfo1 = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.updateCustomer(CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build())).thenReturn(customerMainInfo1);

        // Configure ModelMapper.map(...).
        final CustomerChannelInfo customerChannelInfo = CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build();
        when(mockModelMapper.map(any(CustomerUpdateReq.class), eq(CustomerChannelInfo.class))).thenReturn(customerChannelInfo);
        // Mock CustomerUpdateReq to CustomerMobileReq conversion
        when(mockModelMapper.map(any(CustomerUpdateReq.class), eq(CustomerMobileReq.class)))
            .thenReturn(CustomerMobileReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .mobile("13167000976")
                .build());

        // Mock CustomerAddressForm to CustomerAddressCreateReq conversion
        when(mockModelMapper.map(any(CustomerAddressForm.class), eq(CustomerAddressCreateReq.class)))
            .thenReturn(CustomerAddressCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                .address("address")
                .build());

        when(mockCustomerContactService.addAddress(any(CustomerAddressCreateReq.class))).thenReturn(0L);

        // Mock CustomerUpdateReq to CustomerEducationReq conversion
        when(mockModelMapper.map(any(CustomerUpdateReq.class), eq(CustomerEducationReq.class)))
            .thenReturn(CustomerEducationReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .academic(AcademicEnum.DOCTOR)
                .build());

        // Run the test
        final boolean result = customerServiceImplUnderTest.updateInfo(req);

        // Verify the results
        assertThat(result).isTrue();
        verify(mockCustomerVerify).customerUpdateVerify(any(CustomerUpdateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerHashService).saveOrUpdateCustomerHash(any(CustomerInfoBaseBo.class));
        verify(mockCustomerChannelService).updateChannelCustomer(any(CustomerChannelInfo.class));
        verify(mockCustomerContactService).addCustomerMobile(any(CustomerMobileReq.class));
        verify(mockCustomerEducationService).saveCustomerEducation(any(CustomerEducationReq.class));
        verify(customerMainService).updateAddressId("customerNo", "uid", 0L, 0L);
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
    }

    @Test
    public void testUpdateInfo_ModelMapperThrowsConfigurationException() {
        // Setup
        final CustomerUpdateReq req = CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);
        when(customerMainService.findCustomerNotCache("uid", "customerNo")).thenReturn(customerMainInfo);

        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Configure ICustomerMainService.updateCustomer(...).
        final CustomerMainInfo customerMainInfo1 = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.updateCustomer(CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build())).thenReturn(customerMainInfo1);

        when(mockModelMapper.map(CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build(), CustomerChannelInfo.class)).thenThrow(ConfigurationException.class);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.updateInfo(req))
                .isInstanceOf(ConfigurationException.class);
        verify(mockCustomerVerify).customerUpdateVerify(any(CustomerUpdateReq.class), any(CustomerMainInfo.class));
    }

    @Test
    public void testUpdateInfo_ModelMapperThrowsMappingException() {
        // Setup
        final CustomerUpdateReq req = CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);
        when(customerMainService.findCustomerNotCache("uid", "customerNo")).thenReturn(customerMainInfo);

        when(mockCommonConfigs.getIsCqxdOrZhx()).thenReturn(0);

        // Configure ICustomerMainService.updateCustomer(...).
        final CustomerMainInfo customerMainInfo1 = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.updateCustomer(CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build())).thenReturn(customerMainInfo1);

        when(mockModelMapper.map(any(CustomerUpdateReq.class), eq(CustomerChannelInfo.class))).thenThrow(MappingException.class);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.updateInfo(req)).isInstanceOf(MappingException.class);
        verify(mockCustomerVerify).customerUpdateVerify(any(CustomerUpdateReq.class), any(CustomerMainInfo.class));
    }

    @Test
    public void testEducationProcess() {
        // Setup
        final CustomerEducationReq req = CustomerEducationReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .academic(AcademicEnum.DOCTOR)
                .degree(DegreeEnum.DOCTOR)
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);

        // Run the test
        final boolean result = customerServiceImplUnderTest.educationProcess(req);

        // Verify the results
        assertThat(result).isTrue();
        verify(mockCustomerVerify).customerEducationInfoVerify(eq(CustomerEducationReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .academic(AcademicEnum.DOCTOR)
                .degree(DegreeEnum.DOCTOR)
                .build()), any(CustomerMainInfo.class));
        verify(mockCustomerEducationService).saveCustomerEducation(any(CustomerEducationReq.class));
        verify(customerMainService).updateCustomerDegree(eq(DegreeEnum.DOCTOR), eq(AcademicEnum.DOCTOR),
                any(CustomerMainInfo.class));
    }

    @Test
    public void testUpdateCustomerCertificate() {
        // Setup
        final CustomerCertificateUpdateReq req = CustomerCertificateUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .birthday("1980.11.11")
                .identificationAddress("address")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);
        when(customerMainService.findCustomerNotCache("uid", "customerNo")).thenReturn(customerMainInfo);

        // Configure ModelMapper.map(...).
        final CustomerChannelInfo customerChannelInfo = CustomerChannelInfo.builder()
                .detailAddress("address")
                .province("province")
                .city("city")
                .countryTown("countryTown")
                .longitude("longitude")
                .latitude("latitude")
                .build();
        when(mockModelMapper.map(any(CustomerCertificateUpdateReq.class), eq(CustomerChannelInfo.class))).thenReturn(customerChannelInfo);

        // Mock CustomerCertificateUpdateReq to CustomerAddressCreateReq conversion
        when(mockModelMapper.map(any(CustomerCertificateUpdateReq.class), eq(CustomerAddressCreateReq.class)))
            .thenReturn(CustomerAddressCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .addressType(CustomerAddressType.HOUSEHOLD_ADDRESS)
                .address("address")
                .build());

        // Run the test
        final boolean result = customerServiceImplUnderTest.updateCustomerCertificate(req);

        // Verify the results
        assertThat(result).isTrue();
        verify(mockCustomerVerify).customerCertificateUpdateVerify(any(CustomerCertificateUpdateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setRecognitionInfo("recognitionInfoJson");
        verify(customerMainService).updateCustomerCertificate(any(CustomerCertificateUpdateReq.class));
        verify(mockCustomerChannelService).updateChannelCustomer(any(CustomerChannelInfo.class));
        verify(mockCustomerHashService).saveOrUpdateCustomerHash(any(CustomerInfoBaseBo.class));
        verify(mockCustomerContactService).addAddress(CustomerAddressCreateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                .address("address")
                .build());
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
    }

    @Test
    public void testUpdateCustomerCertificate_CustomerVerifyThrowsCjjClientException() {
        // Setup
        final CustomerCertificateUpdateReq req = CustomerCertificateUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .birthday("1980.11.11")
                .identificationAddress("address")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);
        when(customerMainService.findCustomerNotCache("uid", "customerNo")).thenReturn(customerMainInfo);

        doThrow(CjjClientException.class).when(mockCustomerVerify).customerCertificateUpdateVerify(
                any(CustomerCertificateUpdateReq.class), any(CustomerMainInfo.class));

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.updateCustomerCertificate(req))
                .isInstanceOf(CjjClientException.class);
    }

    @Test
    public void testUpdateCustomerCertificate_ModelMapperThrowsConfigurationException() {
        // Setup
        final CustomerCertificateUpdateReq req = CustomerCertificateUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .birthday("1980.11.11")
                .identificationAddress("address")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);
        when(customerMainService.findCustomerNotCache("uid", "customerNo")).thenReturn(customerMainInfo);

        when(mockModelMapper.map(any(CustomerCertificateUpdateReq.class), eq(CustomerChannelInfo.class))).thenThrow(ConfigurationException.class);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.updateCustomerCertificate(req))
                .isInstanceOf(ConfigurationException.class);
        verify(mockCustomerVerify).customerCertificateUpdateVerify(any(CustomerCertificateUpdateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setRecognitionInfo("recognitionInfoJson");
        verify(customerMainService).updateCustomerCertificate(any(CustomerCertificateUpdateReq.class));
    }

    @Test
    public void testUpdateCustomerCertificate_ModelMapperThrowsMappingException() {
        // Setup
        final CustomerCertificateUpdateReq req = CustomerCertificateUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .name("name")
                .certificateNo("certificateNo")
                .certificateRecognitionType(DataRecognitionType.MANUAL)
                .certificateRecognitionSerial("certificateRecognitionSerial")
                .birthday("1980.11.11")
                .identificationAddress("address")
                .certificateValidFrom("1980.11.11")
                .certificateValidTo("2080.11.11")
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);
        when(customerMainService.findCustomerNotCache("uid", "customerNo")).thenReturn(customerMainInfo);

        when(mockModelMapper.map(any(CustomerCertificateUpdateReq.class), eq(CustomerChannelInfo.class))).thenThrow(MappingException.class);

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.updateCustomerCertificate(req))
                .isInstanceOf(MappingException.class);
        verify(mockCustomerVerify).customerCertificateUpdateVerify(any(CustomerCertificateUpdateReq.class), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setRecognitionInfo("recognitionInfoJson");
        verify(customerMainService).updateCustomerCertificate(any(CustomerCertificateUpdateReq.class));
    }

    @Test
    public void testClose() {
        // Setup
        final CustomerStatusReq req = CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);

        // Run the test
        final boolean result = customerServiceImplUnderTest.close(req);

        // Verify the results
        assertThat(result).isTrue();
        verify(mockCustomerSnapshotService).executeWithLockAndRecordLog(any(Supplier.class), any(BaseReq.class), eq(ActionEnum.UPDATE), eq("operator"));
        verify(mockCustomerProducer).customerEvent(CustomerEventDto.builder()
                .uid("uid")
                .channel("channel")
                .customerNo("customerNo")
                .eventTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .eventSerial("bizSerial")
                .eventType(CustomerEventType.PRE_CREATE)
                .build());
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
    }

    @Test
    public void testClose_ICustomerMainServiceFindCustomerReturnsNull() {
        // Setup
        final CustomerStatusReq req = CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(null);

        // Run the test
        final boolean result = customerServiceImplUnderTest.close(req);

        // Verify the results
        assertThat(result).isTrue();
        verify(mockCustomerVerify).customerStatusUpdateVerify(eq(CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build()), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setBeforeMainInfo(any(CustomerMainInfo.class));
        verify(customerMainService).updateCustomerStatus(any(CustomerMainInfo.class),
                eq(CustomerStatusEnum.ACTIVE));
        verify(mockCustomerSnapshotService).setAfterMainInfo(any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).executeWithLockAndRecordLog(any(Supplier.class), any(BaseReq.class), eq(ActionEnum.UPDATE), eq("operator"));
        verify(mockCustomerProducer).customerEvent(CustomerEventDto.builder()
                .uid("uid")
                .channel("channel")
                .customerNo("customerNo")
                .eventTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .eventSerial("bizSerial")
                .eventType(CustomerEventType.PRE_CREATE)
                .build());
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
    }

    @Test
    public void testClose_CustomerVerifyThrowsCjjClientException() {
        // Setup
        final CustomerStatusReq req = CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build();

        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);
        when(customerMainService.findCustomerNotCache("uid", "customerNo")).thenReturn(customerMainInfo);

        doThrow(CjjClientException.class).when(mockCustomerVerify).customerStatusUpdateVerify(
                any(CustomerStatusReq.class), any(CustomerMainInfo.class));

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.close(req)).isInstanceOf(CjjClientException.class);
    }

    @Test
    public void testBlock() {
        // Setup
        final CustomerStatusReq req = CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);

        // Run the test
        final boolean result = customerServiceImplUnderTest.block(req);

        // Verify the results
        assertThat(result).isTrue();
    }

    @Test
    public void testBlock_ICustomerMainServiceFindCustomerReturnsNull() {
        // Setup
        final CustomerStatusReq req = CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(null);

        // Run the test
        final boolean result = customerServiceImplUnderTest.block(req);

        // Verify the results
        assertThat(result).isTrue();
        verify(mockCustomerVerify).customerStatusUpdateVerify(eq(CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build()), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setBeforeMainInfo(any(CustomerMainInfo.class));
        verify(customerMainService).updateCustomerStatus(any(CustomerMainInfo.class),
                eq(CustomerStatusEnum.ACTIVE));
        verify(mockCustomerSnapshotService).setAfterMainInfo(any(CustomerMainInfo.class));
    }

    @Test
    public void testBlock_CustomerVerifyThrowsCjjClientException() {
        // Setup
        final CustomerStatusReq req = CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(null);
        doThrow(CjjClientException.class).when(mockCustomerVerify).customerStatusUpdateVerify(
                eq(CustomerStatusReq.builder()
                        .uid("uid")
                        .customerNo("customerNo")
                        .scene(SceneEnum.FLASH_PAY)
                        .bizSerial("bizSerial")
                        .channel("channel")
                        .reason("reason")
                        .operator("operator")
                        .build()), any(CustomerMainInfo.class));

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.block(req)).isInstanceOf(CjjClientException.class);
    }

    @Test
    public void testChangeMobile() {
        // Setup
        // Configure ICustomerMainService.findCustomerByMobile(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerByMobile("mobile")).thenReturn(customerMainInfos);

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo1 = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo1);

        // Configure ICustomerMainService.updateCustomer(...).
        final CustomerMainInfo customerMainInfo2 = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.updateCustomer(CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build())).thenReturn(customerMainInfo2);

        // Run the test
        final boolean result = customerServiceImplUnderTest.changeMobile("bizSerial", "13167000976", "uid");

        // Verify the results
        assertThat(result).isFalse();
        verify(mockCustomerSnapshotService).executeWithLockAndRecordLog(any(Supplier.class), any(BaseReq.class), eq(ActionEnum.UPDATE), eq("operator"));
        verify(mockCustomerProducer).customerEvent(CustomerEventDto.builder()
                .uid("uid")
                .channel("channel")
                .customerNo("customerNo")
                .eventTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .eventSerial("bizSerial")
                .eventType(CustomerEventType.PRE_CREATE)
                .build());
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
        verify(mockCustomerContactService).addCustomerMobile(CustomerMobileReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .mobileType(MobileTypeEnum.REIGSTER)
                .isValid(false)
                .build());
    }

    @Test
    public void testChangeMobile_ICustomerMainServiceFindCustomerByMobileReturnsNoItems() {
        // Setup
        when(customerMainService.findCustomerByMobile("mobile")).thenReturn(Collections.emptyList());

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);

        // Configure ICustomerMainService.updateCustomer(...).
        final CustomerMainInfo customerMainInfo1 = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.updateCustomer(CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build())).thenReturn(customerMainInfo1);

        // Run the test
        final boolean result = customerServiceImplUnderTest.changeMobile("bizSerial", "13167000976", "uid");

        // Verify the results
        assertThat(result).isFalse();
        verify(mockCustomerSnapshotService).executeWithLockAndRecordLog(any(Supplier.class), any(BaseReq.class), eq(ActionEnum.UPDATE), eq("operator"));
        verify(mockCustomerProducer).customerEvent(CustomerEventDto.builder()
                .uid("uid")
                .channel("channel")
                .customerNo("customerNo")
                .eventTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .eventSerial("bizSerial")
                .eventType(CustomerEventType.PRE_CREATE)
                .build());
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
        verify(mockCustomerContactService).addCustomerMobile(CustomerMobileReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .mobileType(MobileTypeEnum.REIGSTER)
                .isValid(false)
                .build());
    }

    @Test
    public void testChangeMobile_ICustomerMainServiceFindCustomerReturnsNull() {
        // Setup
        // Configure ICustomerMainService.findCustomerByMobile(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerByMobile("mobile")).thenReturn(customerMainInfos);

        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(null);

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);

        // Configure ICustomerMainService.updateCustomer(...).
        final CustomerMainInfo customerMainInfo1 = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.updateCustomer(CustomerUpdateReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .academic(AcademicEnum.DOCTOR)
                .operator("operator")
                .addressForms(Collections.singletonList(CustomerAddressForm.builder()
                        .addressType(CustomerAddressType.APPLY_LBS_ADDRESS)
                        .address("address")
                        .province("province")
                        .city("city")
                        .countryTown("countryTown")
                        .longitude("longitude")
                        .latitude("latitude")
                        .build()))
                .build())).thenReturn(customerMainInfo1);

        // Run the test
        final boolean result = customerServiceImplUnderTest.changeMobile("bizSerial", "13167000976", "uid");

        // Verify the results
        assertThat(result).isFalse();
        verify(mockCustomerVerify).customerStatusUpdateVerify(eq(CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build()), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setBeforeMainInfo(any(CustomerMainInfo.class));
        verify(customerMainService).updateCustomerStatus(any(CustomerMainInfo.class),
                eq(CustomerStatusEnum.ACTIVE));
        verify(mockCustomerSnapshotService).setAfterMainInfo(any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).executeWithLockAndRecordLog(any(Supplier.class), any(BaseReq.class), eq(ActionEnum.UPDATE), eq("operator"));
        verify(mockCustomerProducer).customerEvent(CustomerEventDto.builder()
                .uid("uid")
                .channel("channel")
                .customerNo("customerNo")
                .eventTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .eventSerial("bizSerial")
                .eventType(CustomerEventType.PRE_CREATE)
                .build());
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
        verify(mockCustomerContactService).addCustomerMobile(CustomerMobileReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .mobile("13167000976")
                .mobileType(MobileTypeEnum.REIGSTER)
                .isValid(false)
                .build());
    }

    @Test
    public void testChangeMobile_CustomerVerifyThrowsCjjClientException() {
        // Setup
        // Configure ICustomerMainService.findCustomerByMobile(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerByMobile("mobile")).thenReturn(customerMainInfos);

        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(null);
        doThrow(CjjClientException.class).when(mockCustomerVerify).customerStatusUpdateVerify(
                eq(CustomerStatusReq.builder()
                        .uid("uid")
                        .customerNo("customerNo")
                        .scene(SceneEnum.FLASH_PAY)
                        .bizSerial("bizSerial")
                        .channel("channel")
                        .reason("reason")
                        .operator("operator")
                        .build()), any(CustomerMainInfo.class));

        // Run the test
        assertThatThrownBy(
                () -> customerServiceImplUnderTest.changeMobile("bizSerial", "13167000976", "uid"))
                .isInstanceOf(CjjClientException.class);
    }

    @Test
    public void testChangeMobile_ICustomerMainServiceFindCustomerByUidReturnsNull() {
        // Setup
        // Configure ICustomerMainService.findCustomerByMobile(...).
        final List<CustomerMainInfo> customerMainInfos = Collections.singletonList(CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build());
        when(customerMainService.findCustomerByMobile("mobile")).thenReturn(customerMainInfos);

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);

        when(customerMainService.findCustomerByUid("uid")).thenReturn(null);

        // Run the test
        final boolean result = customerServiceImplUnderTest.changeMobile("bizSerial", "13167000976", "uid");

        // Verify the results
        assertThat(result).isFalse();
        verify(mockCustomerSnapshotService).executeWithLockAndRecordLog(any(Supplier.class), any(BaseReq.class), eq(ActionEnum.UPDATE), eq("operator"));
        verify(mockCustomerProducer).customerEvent(CustomerEventDto.builder()
                .uid("uid")
                .channel("channel")
                .customerNo("customerNo")
                .eventTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .eventSerial("bizSerial")
                .eventType(CustomerEventType.PRE_CREATE)
                .build());
        verify(mockCustomerProducer).customerEvent(any(CustomerEventDto.class));
    }

    @Test
    public void testDeleteAllInfoByUid() {
        // Setup
        final BaseReq req = BaseReq.baseReqBuilder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .buildBaseReq();

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);

        // Run the test
        final String result = customerServiceImplUnderTest.deleteAllInfoByUid(req);

        // Verify the results
        assertThat(result).isEqualTo("customerNo");
        verify(mockCustomerVerify).customerDeleteVerify(any(CustomerMainInfo.class), eq(BaseReq.baseReqBuilder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .buildBaseReq()));
        verify(customerMainService).delete(any(CustomerMainInfo.class));
        verify(mockCustomerChannelService).deleteByUid("uid");
        verify(mockCustomerContactService).deleteByUid("uid");
        verify(mockCustomerEducationService).deleteByUid("uid");
    }

    @Test
    public void testDeleteAllInfoByUid_ICustomerMainServiceFindCustomerByUidReturnsNull() {
        // Setup
        final BaseReq req = BaseReq.baseReqBuilder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .buildBaseReq();
        when(customerMainService.findCustomerByUid("uid")).thenReturn(null);

        // Run the test
        final String result = customerServiceImplUnderTest.deleteAllInfoByUid(req);

        // Verify the results
        assertThat(result).isNull();
    }

    @Test
    public void testDeleteAllInfoByUid_CustomerVerifyThrowsCjjClientException() {
        // Setup
        final BaseReq req = BaseReq.baseReqBuilder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .buildBaseReq();

        // Configure ICustomerMainService.findCustomerByUid(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomerByUid("uid")).thenReturn(customerMainInfo);

        doThrow(CjjClientException.class).when(mockCustomerVerify).customerDeleteVerify(any(CustomerMainInfo.class),
                eq(BaseReq.baseReqBuilder()
                        .uid("uid")
                        .customerNo("customerNo")
                        .scene(SceneEnum.FLASH_PAY)
                        .bizSerial("bizSerial")
                        .channel("channel")
                        .reason("reason")
                        .buildBaseReq()));

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.deleteAllInfoByUid(req))
                .isInstanceOf(CjjClientException.class);
    }

    @Test
    public void testUnblock() {
        // Setup
        final CustomerStatusReq req = CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build();

        // Configure ICustomerMainService.findCustomer(...).
        final CustomerMainInfo customerMainInfo = CustomerMainInfo.builder()
                .uid("uid")
                .customerNo("customerNo")
                .name("name")
                .certificateNo("certificateNo")
                .identificationAddress("identificationAddress")
                .latestMobile("13167000976")
                .realname((byte) 0b0)
                .status("status")
                .applyAddressId(0L)
                .residenceAddressId(0L)
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(customerMainInfo);

        // Run the test
        final boolean result = customerServiceImplUnderTest.unblock(req);

        // Verify the results
        assertThat(result).isTrue();
    }

    @Test
    public void testUnblock_ICustomerMainServiceFindCustomerReturnsNull() {
        // Setup
        final CustomerStatusReq req = CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(null);

        // Run the test
        final boolean result = customerServiceImplUnderTest.unblock(req);

        // Verify the results
        assertThat(result).isTrue();
        verify(mockCustomerVerify).customerStatusUpdateVerify(eq(CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build()), any(CustomerMainInfo.class));
        verify(mockCustomerSnapshotService).setBeforeMainInfo(any(CustomerMainInfo.class));
        verify(customerMainService).updateCustomerStatus(any(CustomerMainInfo.class),
                eq(CustomerStatusEnum.ACTIVE));
        verify(mockCustomerSnapshotService).setAfterMainInfo(any(CustomerMainInfo.class));
    }

    @Test
    public void testUnblock_CustomerVerifyThrowsCjjClientException() {
        // Setup
        final CustomerStatusReq req = CustomerStatusReq.builder()
                .uid("uid")
                .customerNo("customerNo")
                .scene(SceneEnum.FLASH_PAY)
                .bizSerial("bizSerial")
                .channel("channel")
                .reason("reason")
                .operator("operator")
                .build();
        when(customerMainService.findCustomer("uid", "customerNo")).thenReturn(null);
        doThrow(CjjClientException.class).when(mockCustomerVerify).customerStatusUpdateVerify(
                eq(CustomerStatusReq.builder()
                        .uid("uid")
                        .customerNo("customerNo")
                        .scene(SceneEnum.FLASH_PAY)
                        .bizSerial("bizSerial")
                        .channel("channel")
                        .reason("reason")
                        .operator("operator")
                        .build()), any(CustomerMainInfo.class));

        // Run the test
        assertThatThrownBy(() -> customerServiceImplUnderTest.unblock(req)).isInstanceOf(CjjClientException.class);
    }
}
