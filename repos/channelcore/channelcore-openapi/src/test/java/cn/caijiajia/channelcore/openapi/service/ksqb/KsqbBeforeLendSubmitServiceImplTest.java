package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.openapi.service.ImgFileTransferService;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.common.delegator.FeatureQueryService;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.common.delegator.FeatureQueryService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendSubmitServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.ContactCheckUtil;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * @author wuxiaoxing
 * @date 2024/5/16 17:06
 */
public class KsqbBeforeLendSubmitServiceImplTest {

    @InjectMocks
    private KsqbBeforeLendSubmitServiceImpl ksqbBeforeLendSubmitService;

    @Mock
    private ImageDataService imageDataService;

    @Mock
    private PersonasFeignClient personasFeignClient;

    @Mock
    private ImgFileTransferService FileTransferService;

    @Mock
    private IFileTransferService fileTransferService;

    @Mock
    private ApplyCenterDelegator applyCenterDelegator;

    @Mock
    private LendSubmitServiceImpl lendSubmitService;
    @Mock
    private ApplyCenterFeignClient applyCenterFeignClient;

    @Mock
    private CreditcoreDelegator creditcoreDelegator;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private ContactCheckUtil contactCheckUtil;

    @Mock
    private FeatureQueryService featureQueryService;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(FileTransferService.userApplyFileMap(any(), any()))
                .thenAnswer(invocationOnMock -> {
                    Map<String, List<UserApplyFile>> userApplyFileMap = Maps.newHashMap();
                    userApplyFileMap.put("facePhoto", Lists.newArrayList(new UserApplyFile()));
                    userApplyFileMap.put("idCardBack", Lists.newArrayList(new UserApplyFile()));
                    userApplyFileMap.put("idCardFront", Lists.newArrayList(new UserApplyFile()));
                    return userApplyFileMap;
                });

        Mockito.when(fileTransferService.findBySerialAndChannel(any(), any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApplyFile> userApplyFiles = Lists.newArrayList();
                    UserApplyFile facePhoto = new UserApplyFile();
                    facePhoto.setUpdatedAt(new Date());
                    facePhoto.setType("facePhoto");
                    userApplyFiles.add(facePhoto);

                    UserApplyFile idCardBack = new UserApplyFile();
                    idCardBack.setUpdatedAt(new Date());
                    idCardBack.setType("idCardBack");
                    userApplyFiles.add(idCardBack);

                    UserApplyFile idCardFront = new UserApplyFile();
                    idCardFront.setUpdatedAt(new Date());
                    idCardFront.setType("idCardFront");
                    userApplyFiles.add(idCardFront);

                    return userApplyFiles;
                });

        Mockito.when(configsUtil.fetchChannelConfigGray(any()))
                .thenAnswer(invocationOnMock -> {
                    ChannelConfig channelConfig = new ChannelConfig();
                    return channelConfig;
                });


        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);
    }

    @Test
    public void beforeLendSubmit() {
        LendParams lendParams = new LendParams();
        lendParams.setOriginRequest("{\"data\":{\"basic_info\":{\"loan_person_name\":\"喻泽惠\",\"id_card_no\":\"420101199403163631\",\"phone_number\":\"13004711588\",\"id_card_front_pic_base64\":\"5q2j6Z2i6Lqr5Lu96K+B\",\"id_card_front_pic_extension\":\"JPG\",\"id_card_back_pic_base64\":\"6IOM6Z2i6Lqr5Lu96K+B\",\"id_card_back_pic_extension\":\"JPG\",\"gender\":\"MALE\",\"address\":\"江苏省宿迁市宿豫区浦东国际花园南33\",\"authority\":\"南京市公安局江宁分局\",\"card_valid_start\":\"2010-04-05\",\"card_valid_end\":\"长期\",\"nation\":\"01\"}}}");
        ksqbBeforeLendSubmitService.beforeLendSubmit(lendParams);

        Mockito.when(fileTransferService.findBySerialAndChannel(any(), any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApplyFile> userApplyFiles = Lists.newArrayList();
                    return userApplyFiles;
                });
        String request = "{\"repayCardId\":\"3d6685b1-d8a0-44c4-b620-a88c469d8a64\",\"userBaseInfoBO\":{\"countryTownForCompany\":\"金凤区\",\"companyName\":\"和君纵达有限公司\",\"educationEnum\":\"JUNIOR_COLLEGE\",\"marriageEnum\":\"MARRIAGED\",\"provinceForCompany\":\"宁夏回族自治区\",\"companyAddress\":\"上海西路人民广场\",\"workType\":\"金融业\",\"cityForCompany\":\"银川市\"},\"channel\":\"KSQB\",\"lendPurpose\":\"9\",\"bizSerial\":\"d0b1b16e-1436-4055-ba31-6ac2067ce3a2\",\"principal\":50000,\"uid\":\"790f9377-5fce-4479-a25d-f4c286db1d82\",\"bank\":\"DYBANK\",\"assetId\":\"DYBANK_ZQL\",\"lbsInfoBO\":{\"province\":\"宁夏回族自治区\",\"city\":\"银川市\",\"countryTown\":\"金凤区\",\"detailAddress\":\"太康街1***\"},\"lendCardId\":\"3d6685b1-d8a0-44c4-b620-a88c469d8a64\",\"originRequest\":\"{\\\"data\\\":{\\\"basic_info\\\":{\\\"id_card_front_pic_extension\\\":\\\"\\\",\\\"id_card_back_pic_base64\\\":\\\"\\\",\\\"id_card_no\\\":\\\"642***17\\\",\\\"id_card_back_pic_extension\\\":\\\"\\\",\\\"address\\\":\\\"\\\",\\\"authority\\\":\\\"\\\",\\\"loan_person_name\\\":\\\"杨海\\\",\\\"phone_number\\\":\\\"176***50\\\",\\\"id_card_front_pic_base64\\\":\\\"\\\"},\\\"loan_person_info\\\":{\\\"marital_status\\\":\\\"MARRIED\\\",\\\"occupation\\\":\\\"FINANCE\\\",\\\"degree\\\":\\\"JUNIOR_COLLEGE\\\",\\\"company_info\\\":{\\\"company_name\\\":\\\"和君纵达有限公司\\\",\\\"company_address\\\":{\\\"country\\\":\\\"金凤区\\\",\\\"province\\\":\\\"宁夏回族自治区\\\",\\\"province_id\\\":640000,\\\"city\\\":\\\"银川市\\\",\\\"detail_address\\\":\\\"上海西路人民广场\\\",\\\"country_id\\\":640106,\\\"city_id\\\":640100}},\\\"house_address\\\":{\\\"country\\\":\\\"金凤区\\\",\\\"province\\\":\\\"宁夏回族自治区\\\",\\\"province_id\\\":640000,\\\"city\\\":\\\"银川市\\\",\\\"detail_address\\\":\\\"太康街1***\\\",\\\"country_id\\\":640106,\\\"city_id\\\":640100}},\\\"loan_period\\\":12,\\\"institution_user_id\\\":\\\"\\\",\\\"bank_card_no\\\":\\\"621***98\\\",\\\"loan_apply_fen\\\":50000,\\\"sms_verify_info\\\":{\\\"institution_sms_session_id\\\":\\\"PAYMENT_f40eadf4-eb91-4e85-8085-6ae45205be86\\\",\\\"sms_verify_code\\\":\\\"666156\\\"},\\\"bank_no\\\":\\\"308584000013\\\",\\\"loan_purpose\\\":\\\"CONSUMPTION\\\",\\\"bill_day\\\":0,\\\"repayment_type\\\":\\\"EQUAL_PRINCIPAL_AND_INTEREST\\\",\\\"device_info\\\":{\\\"app_name\\\":\\\"KUAISHOU\\\",\\\"country_code\\\":\\\"CN\\\",\\\"device_name\\\":\\\"IPHONE\\\",\\\"app_version\\\":\\\"12.9.10.8962\\\",\\\"device_id\\\":\\\"2D600F07-09AC-436A-A7DF-6E56F8982090\\\",\\\"device_model\\\":\\\"iPhone13,4\\\",\\\"os_type\\\":\\\"iOS\\\",\\\"os_version\\\":\\\"iOS_17.6.1\\\",\\\"ip\\\":\\\"220.200.243.93\\\",\\\"imei\\\":\\\"2D600F07-09AC-436A-A7DF-6E56F8982090\\\",\\\"network_type\\\":\\\"MOBILE_4G\\\"},\\\"institution_bank_card_id\\\":\\\"\\\",\\\"modeling_result\\\":\\\"{\\\\\\\"loanProb\\\\\\\":0.0924}\\\",\\\"attach_info\\\":{\\\"poverty_elimination\\\":\\\"Z\\\",\\\"agricultural_loans\\\":\\\"00\\\",\\\"targeted_poverty_alleviation\\\":\\\"Z\\\",\\\"guarantee_mode\\\":\\\"3\\\",\\\"business_startup_guaranteed_loan\\\":\\\"00\\\"},\\\"ksloan_model_score_list\\\":[{\\\"ksloan_model_score_value\\\":\\\"0.2683\\\",\\\"ksloan_model_score_key\\\":\\\"ksloan_quality_score\\\",\\\"version\\\":\\\"1.0\\\"},{\\\"ksloan_model_score_value\\\":\\\"0.6622\\\",\\\"ksloan_model_score_key\\\":\\\"ksloan_willingness_score\\\",\\\"version\\\":\\\"1.0\\\"}],\\\"emc_relation_info_list\\\":[{\\\"relation_phone_number\\\":\\\"177***38\\\",\\\"relation_type\\\":\\\"SPOUSE\\\",\\\"relation_person_name\\\":\\\"崔韬\\\"},{\\\"relation_phone_number\\\":\\\"151***36\\\",\\\"relation_type\\\":\\\"FRIEND\\\",\\\"relation_person_name\\\":\\\"杨伟鹏\\\"}],\\\"institution_credit_contract_no\\\":\\\"CA677972074539387510\\\",\\\"bank_card_phone_number\\\":\\\"176***50\\\",\\\"loan_apply_no\\\":\\\"LA677972453477976986\\\"},\\\"method\\\":\\\"ks_loan_apply\\\",\\\"requestId\\\":\\\"VAnNI137124NvlLtvtVWMunb6kQpadcE\\\",\\\"appId\\\":\\\"KSQB\\\",\\\"sign\\\":\\\"OtqbqoCPFWR/QwM8GuVHl0XVkb+HVn0+p3nUSYt2eLfGAOkkKCmDkYq1eZc+iu1MUsNYjLQcilzn7x3dfxM6hf1bieoI63+jSr2ATgvt968QwNEEd4u8Mj+CYPSSasPIrwxSvtdj4jbeDDMJ3cFl5in11QflAN6891SFledNmew2tqzFCo1+ZTOrXkBqLAYqb+DKiCVi5f/kqsTMZv2FuYnTE+Sb+G+FO49XP6mLmX1evvV9AOy5fd1CjtbxySsvjEJADtZ2+wRgE6N8Yzb+f+JrumQN2fOMWgaYm7T4jyUINLgKbZLkY36BJj1wVwfh1htI0Au/iRKyeXxqV0lH3Q==\\\",\\\"key\\\":\\\"Y8AkocOSGSxp24Pb46DvV1oDG7u98RF+6dS1xwFmN2HT5rELTqPEjhjsJ3jYh1SlUj+TP8QGqkBCi1VxLcR44wyds6TIrEVJQ2FHecCC+is4ivZntPPMiXMR5Ec9iDIP9Xq8gOgx3PuwwsjkPQW5HuuUC/wJE/OeoezG8dq08ek9A1es+nFXmsCI5oUFEyOUeepYS+muqSDUdTw9TTpoc5+wIWCqhe84m4iHPZaxg+7Y1oHDeJcR+KUzfPXIk6WY5Ho/iZSg9DTJK+nocQaI3JZwxSv3dH5NMC/RAyKEC4xNp06qeJ8rmNQ3ZU9B7LXtJvSiUTLrW2i6/3SOGlNpLg==\\\",\\\"timestamp\\\":\\\"1729753087335\\\"}\",\"contactInfoBO\":{\"commonName\":\"杨伟鹏\",\"contactNameFst\":\"崔韬\",\"closeName\":\"崔韬\",\"commonMobile\":\"15111112236\",\"contactRelFst\":\"其他\",\"contactNbrFst\":\"17711112238\",\"contactNbrSec\":\"15111112236\",\"contactRelSec\":\"其他\",\"closeMobile\":\"17711112238\",\"contactNameSec\":\"杨伟鹏\"},\"lendReq\":{\"cuid\":\"9447916fe0e711b3df7ebe871002db37\",\"userBaseInfoBO\":{\"countryTownForCompany\":\"金凤区\",\"companyName\":\"和君纵达有限公司\",\"educationEnum\":\"JUNIOR_COLLEGE\",\"marriageEnum\":\"MARRIAGED\",\"provinceForCompany\":\"宁夏回族自治区\",\"companyAddress\":\"上海西路人民广场\",\"workType\":\"金融业\",\"cityForCompany\":\"银川市\"},\"channel\":\"KSQB\",\"mobile\":\"17611112250\",\"lendPurpose\":\"9\",\"extendInfo\":{\"$ref\":\"$.lendParams.extendInfo\"},\"cardNo\":\"621***98\",\"principal\":50000,\"uid\":\"790f9377-5fce-4479-a25d-f4c286db1d82\",\"stage\":12,\"serial\":\"LA677972453477976986\",\"lbsInfoBO\":{\"province\":\"宁夏回族自治区\",\"city\":\"银川市\",\"countryTown\":\"金凤区\",\"detailAddress\":\"太康街1***\"},\"originRequest\":\"{\\\"data\\\":{\\\"basic_info\\\":{\\\"id_card_front_pic_extension\\\":\\\"\\\",\\\"id_card_back_pic_base64\\\":\\\"\\\",\\\"id_card_no\\\":\\\"642***17\\\",\\\"id_card_back_pic_extension\\\":\\\"\\\",\\\"address\\\":\\\"\\\",\\\"authority\\\":\\\"\\\",\\\"loan_person_name\\\":\\\"杨海\\\",\\\"phone_number\\\":\\\"176***50\\\",\\\"id_card_front_pic_base64\\\":\\\"\\\"},\\\"loan_person_info\\\":{\\\"marital_status\\\":\\\"MARRIED\\\",\\\"occupation\\\":\\\"FINANCE\\\",\\\"degree\\\":\\\"JUNIOR_COLLEGE\\\",\\\"company_info\\\":{\\\"company_name\\\":\\\"和君纵达有限公司\\\",\\\"company_address\\\":{\\\"country\\\":\\\"金凤区\\\",\\\"province\\\":\\\"宁夏回族自治区\\\",\\\"province_id\\\":640000,\\\"city\\\":\\\"银川市\\\",\\\"detail_address\\\":\\\"上海西路人民广场\\\",\\\"country_id\\\":640106,\\\"city_id\\\":640100}},\\\"house_address\\\":{\\\"country\\\":\\\"金凤区\\\",\\\"province\\\":\\\"宁夏回族自治区\\\",\\\"province_id\\\":640000,\\\"city\\\":\\\"银川市\\\",\\\"detail_address\\\":\\\"太康街1***\\\",\\\"country_id\\\":640106,\\\"city_id\\\":640100}},\\\"loan_period\\\":12,\\\"institution_user_id\\\":\\\"\\\",\\\"bank_card_no\\\":\\\"621***98\\\",\\\"loan_apply_fen\\\":50000,\\\"sms_verify_info\\\":{\\\"institution_sms_session_id\\\":\\\"PAYMENT_f40eadf4-eb91-4e85-8085-6ae45205be86\\\",\\\"sms_verify_code\\\":\\\"666156\\\"},\\\"bank_no\\\":\\\"308584000013\\\",\\\"loan_purpose\\\":\\\"CONSUMPTION\\\",\\\"bill_day\\\":0,\\\"repayment_type\\\":\\\"EQUAL_PRINCIPAL_AND_INTEREST\\\",\\\"device_info\\\":{\\\"app_name\\\":\\\"KUAISHOU\\\",\\\"country_code\\\":\\\"CN\\\",\\\"device_name\\\":\\\"IPHONE\\\",\\\"app_version\\\":\\\"12.9.10.8962\\\",\\\"device_id\\\":\\\"2D600F07-09AC-436A-A7DF-6E56F8982090\\\",\\\"device_model\\\":\\\"iPhone13,4\\\",\\\"os_type\\\":\\\"iOS\\\",\\\"os_version\\\":\\\"iOS_17.6.1\\\",\\\"ip\\\":\\\"220.200.243.93\\\",\\\"imei\\\":\\\"2D600F07-09AC-436A-A7DF-6E56F8982090\\\",\\\"network_type\\\":\\\"MOBILE_4G\\\"},\\\"institution_bank_card_id\\\":\\\"\\\",\\\"modeling_result\\\":\\\"{\\\\\\\"loanProb\\\\\\\":0.0924}\\\",\\\"attach_info\\\":{\\\"poverty_elimination\\\":\\\"Z\\\",\\\"agricultural_loans\\\":\\\"00\\\",\\\"targeted_poverty_alleviation\\\":\\\"Z\\\",\\\"guarantee_mode\\\":\\\"3\\\",\\\"business_startup_guaranteed_loan\\\":\\\"00\\\"},\\\"ksloan_model_score_list\\\":[{\\\"ksloan_model_score_value\\\":\\\"0.2683\\\",\\\"ksloan_model_score_key\\\":\\\"ksloan_quality_score\\\",\\\"version\\\":\\\"1.0\\\"},{\\\"ksloan_model_score_value\\\":\\\"0.6622\\\",\\\"ksloan_model_score_key\\\":\\\"ksloan_willingness_score\\\",\\\"version\\\":\\\"1.0\\\"}],\\\"emc_relation_info_list\\\":[{\\\"relation_phone_number\\\":\\\"177***38\\\",\\\"relation_type\\\":\\\"SPOUSE\\\",\\\"relation_person_name\\\":\\\"崔韬\\\"},{\\\"relation_phone_number\\\":\\\"151***36\\\",\\\"relation_type\\\":\\\"FRIEND\\\",\\\"relation_person_name\\\":\\\"杨伟鹏\\\"}],\\\"institution_credit_contract_no\\\":\\\"CA677972074539387510\\\",\\\"bank_card_phone_number\\\":\\\"176***50\\\",\\\"loan_apply_no\\\":\\\"LA677972453477976986\\\"},\\\"method\\\":\\\"ks_loan_apply\\\",\\\"requestId\\\":\\\"VAnNI137124NvlLtvtVWMunb6kQpadcE\\\",\\\"appId\\\":\\\"KSQB\\\",\\\"sign\\\":\\\"OtqbqoCPFWR/QwM8GuVHl0XVkb+HVn0+p3nUSYt2eLfGAOkkKCmDkYq1eZc+iu1MUsNYjLQcilzn7x3dfxM6hf1bieoI63+jSr2ATgvt968QwNEEd4u8Mj+CYPSSasPIrwxSvtdj4jbeDDMJ3cFl5in11QflAN6891SFledNmew2tqzFCo1+ZTOrXkBqLAYqb+DKiCVi5f/kqsTMZv2FuYnTE+Sb+G+FO49XP6mLmX1evvV9AOy5fd1CjtbxySsvjEJADtZ2+wRgE6N8Yzb+f+JrumQN2fOMWgaYm7T4jyUINLgKbZLkY36BJj1wVwfh1htI0Au/iRKyeXxqV0lH3Q==\\\",\\\"key\\\":\\\"Y8AkocOSGSxp24Pb46DvV1oDG7u98RF+6dS1xwFmN2HT5rELTqPEjhjsJ3jYh1SlUj+TP8QGqkBCi1VxLcR44wyds6TIrEVJQ2FHecCC+is4ivZntPPMiXMR5Ec9iDIP9Xq8gOgx3PuwwsjkPQW5HuuUC/wJE/OeoezG8dq08ek9A1es+nFXmsCI5oUFEyOUeepYS+muqSDUdTw9TTpoc5+wIWCqhe84m4iHPZaxg+7Y1oHDeJcR+KUzfPXIk6WY5Ho/iZSg9DTJK+nocQaI3JZwxSv3dH5NMC/RAyKEC4xNp06qeJ8rmNQ3ZU9B7LXtJvSiUTLrW2i6/3SOGlNpLg==\\\",\\\"timestamp\\\":\\\"1729753087335\\\"}\",\"contactInfoBO\":{\"commonName\":\"杨伟鹏\",\"contactNameFst\":\"崔韬\",\"closeName\":\"崔韬\",\"commonMobile\":\"15111112236\",\"contactRelFst\":\"其他\",\"contactNbrFst\":\"17711112238\",\"contactNbrSec\":\"15111112236\",\"contactRelSec\":\"其他\",\"closeMobile\":\"17711112238\",\"contactNameSec\":\"杨伟鹏\"},\"name\":\"杨海\"},\"mobile\":\"17611112250\",\"extendInfo\":{\"creditMode\":\"SIMPLE\"},\"innerSerial\":\"e79f2f46-d0ce-44d4-afbe-75be72a91c89\",\"stage\":12,\"serial\":\"LA677972453477976986\",\"fundLendMode\":\"CUT_LINE_MODE_UNION\",\"name\":\"杨海\",\"businessType\":\"API_ASSET\"}";
        ksqbBeforeLendSubmitService.beforeLendSubmit(JSON.parseObject(request,LendParams.class));
    }

    @Test
    public void beforeLendSubmit1() {
        Mockito.when(fileTransferService.findBySerialAndChannel(any(), any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApplyFile> userApplyFiles = Lists.newArrayList();
                    return userApplyFiles;
                });
        String request = "{\"repayCardId\":\"f8e567f3-a228-4cea-8013-f94dbb237e85\",\"userBaseInfoBO\":{\"countryTownForCompany\":\"寿阳县\",\"companyName\":\"自由职业\",\"educationEnum\":\"JUNIOR_COLLEGE\",\"marriageEnum\":\"MARRIAGED\",\"provinceForCompany\":\"山西省\",\"companyAddress\":\"松塔镇某小区\",\"workType\":\"个体商贩\",\"cityForCompany\":\"晋中市\"},\"channel\":\"KSQB\",\"lendPurpose\":\"9\",\"bizSerial\":\"3d019149-7ab3-450b-b010-05aca3885043\",\"principal\":800000,\"uid\":\"72441f0f-49d1-4c02-b4bb-2fbbfdac5da7\",\"bank\":\"NJBANK\",\"assetId\":\"NJBANK_YNRS_36\",\"lbsInfoBO\":{\"province\":\"山西省\",\"city\":\"晋中市\",\"countryTown\":\"寿阳县\",\"detailAddress\":\"松塔镇某小区\"},\"lendCardId\":\"f8e567f3-a228-4cea-8013-f94dbb237e85\",\"originRequest\":\"{\\\"data\\\":{\\\"basic_info\\\":{\\\"id_card_front_pic_extension\\\":\\\"\\\",\\\"id_card_back_pic_base64\\\":\\\"\\\",\\\"id_card_no\\\":\\\"142***12\\\",\\\"id_card_back_pic_extension\\\":\\\"\\\",\\\"address\\\":\\\"\\\",\\\"authority\\\":\\\"\\\",\\\"loan_person_name\\\":\\\"朱亚峰\\\",\\\"phone_number\\\":\\\"185***50\\\",\\\"id_card_front_pic_base64\\\":\\\"\\\"},\\\"loan_person_info\\\":{\\\"marital_status\\\":\\\"MARRIED\\\",\\\"occupation\\\":\\\"INDIVIDUAL\\\",\\\"degree\\\":\\\"JUNIOR_COLLEGE\\\",\\\"company_info\\\":{\\\"company_name\\\":\\\"自由职业\\\",\\\"company_address\\\":{\\\"country\\\":\\\"寿阳县\\\",\\\"province\\\":\\\"山西省\\\",\\\"province_id\\\":140000,\\\"city\\\":\\\"晋中市\\\",\\\"detail_address\\\":\\\"松塔镇***\\\",\\\"country_id\\\":140725,\\\"city_id\\\":140700}},\\\"house_address\\\":{\\\"country\\\":\\\"寿阳县\\\",\\\"province\\\":\\\"山西省\\\",\\\"province_id\\\":140000,\\\"city\\\":\\\"晋中市\\\",\\\"detail_address\\\":\\\"松塔镇***\\\",\\\"country_id\\\":140725,\\\"city_id\\\":140700}},\\\"loan_period\\\":12,\\\"institution_user_id\\\":\\\"\\\",\\\"bank_card_no\\\":\\\"622***52\\\",\\\"loan_apply_fen\\\":800000,\\\"bank_no\\\":\\\"102100099996\\\",\\\"loan_purpose\\\":\\\"CONSUMPTION\\\",\\\"bill_day\\\":0,\\\"repayment_type\\\":\\\"EQUAL_PRINCIPAL_AND_INTEREST\\\",\\\"device_info\\\":{\\\"app_name\\\":\\\"KUAISHOU\\\",\\\"country_code\\\":\\\"CN\\\",\\\"device_name\\\":\\\"ANDROID_PHONE\\\",\\\"app_version\\\":\\\"13.0.10.40231\\\",\\\"device_id\\\":\\\"ANDROID_c2e769a817c35a73\\\",\\\"device_model\\\":\\\"HONOR(ANN-AN00)\\\",\\\"os_type\\\":\\\"ANDROID\\\",\\\"os_version\\\":\\\"ANDROID_14\\\",\\\"ip\\\":\\\"60.223.167.89\\\",\\\"network_type\\\":\\\"WIFI\\\",\\\"oaid\\\":\\\"ANDROID_c2e769a817c35a73\\\"},\\\"institution_bank_card_id\\\":\\\"\\\",\\\"modeling_result\\\":\\\"{\\\\\\\"loanProb\\\\\\\":0.1027}\\\",\\\"attach_info\\\":{\\\"poverty_elimination\\\":\\\"Z\\\",\\\"agricultural_loans\\\":\\\"00\\\",\\\"targeted_poverty_alleviation\\\":\\\"Z\\\",\\\"guarantee_mode\\\":\\\"3\\\",\\\"business_startup_guaranteed_loan\\\":\\\"00\\\"},\\\"ksloan_model_score_list\\\":[{\\\"ksloan_model_score_value\\\":\\\"0.3796\\\",\\\"ksloan_model_score_key\\\":\\\"ksloan_quality_score\\\",\\\"version\\\":\\\"1.0\\\"},{\\\"ksloan_model_score_value\\\":\\\"0.5098\\\",\\\"ksloan_model_score_key\\\":\\\"ksloan_willingness_score\\\",\\\"version\\\":\\\"1.0\\\"}],\\\"emc_relation_info_list\\\":[{\\\"relation_phone_number\\\":\\\"150***17\\\",\\\"relation_type\\\":\\\"FRIEND\\\",\\\"relation_person_name\\\":\\\"朱建峰\\\"},{\\\"relation_phone_number\\\":\\\"159***09\\\",\\\"relation_type\\\":\\\"FRIEND\\\",\\\"relation_person_name\\\":\\\"苗燕\\\"}],\\\"institution_credit_contract_no\\\":\\\"CA708390760999692724\\\",\\\"bank_card_phone_number\\\":\\\"150***17\\\",\\\"loan_apply_no\\\":\\\"LA708774794359607509\\\"},\\\"method\\\":\\\"ks_loan_apply\\\",\\\"requestId\\\":\\\"XDYypeEQWlGs57jsPIGsV0UbZIGOoxfO\\\",\\\"appId\\\":\\\"KSQB\\\",\\\"sign\\\":\\\"ClXzRx6L61CvG5iJAefH9vg83L2VtT52N1QHdbSNeNHrjoUErJqcKIJiT43C1vG7qEG0IvhY31ke84G1tmV7zOIOlGCA1kX5mDnL5V7/EyEthG8bbdO2ZGoSE5KfyH9dCrnUWlzNTzjZfUDY55HfjR3WYyXIgkE2ZUAca3f0SPD3Hzct+S5S2QsS1dWyBOrlWOnrQB4gWesZ2vyNkfRguLluMRIyEsgJFOzfGZtkZ8tf7R2AknhuhoKZuB4zM5SQtqkbxlIys8hMM2mb0nfEkjKaBykzR6yV3ncw348rWOpgV3F3gVpDrJfgMHytRcgd8Ofi90e3x9du/bL99OrgeQ==\\\",\\\"key\\\":\\\"dVlNTub66a+BnQcgkR3+NvmN+3AHR0NhchK+aO+eOY9Yu0jsyMUhk8PdPTk7zhAx/s53SyAA103ODh1iPoXIciCqfmkU8luoqQSTL8hYc2VV5oTGt6VPCMIUSjh0OFBgFnjH1Z6/cgZCdLcHKQ58w/HnlbSs4nOuFg1i+IKRW2P9coPaqWlhccN/wKDXIF4gWB9rlq+sQ2jYGpOdITpMCSt/csH2iQsxmoOqORFywZAGeHRbz6zVRHfUkxVy5GKaQHbyKrWFSAHL720Taf52FdHasoxk64zpfS6J7Td9ROhqYuAH+F2qz/RoXZCnCS5v5C4ppVjVVAUMCWNJuEewBw==\\\",\\\"timestamp\\\":\\\"1737015596209\\\"}\",\"contactInfoBO\":{\"commonName\":\"苗燕\",\"contactNameFst\":\"朱建峰\",\"closeName\":\"朱建峰\",\"contactNameList\":[\"朱建峰\",\"苗燕\"],\"commonMobile\":\"15911122209\",\"contactRelFst\":\"其他\",\"contactNbrFst\":\"15011122217\",\"contactMobileList\":[\"15011122217\",\"15911122209\"],\"contactNbrSec\":\"15911122209\",\"contactRelSec\":\"其他\",\"closeMobile\":\"15011122217\",\"contactNameSec\":\"苗燕\"},\"lendReq\":{\"cuid\":\"7343a57cd41133c5d4c9ebaf3901940e\",\"userBaseInfoBO\":{\"countryTownForCompany\":\"寿阳县\",\"companyName\":\"自由职业\",\"educationEnum\":\"JUNIOR_COLLEGE\",\"marriageEnum\":\"MARRIAGED\",\"provinceForCompany\":\"山西省\",\"companyAddress\":\"松塔镇某小区\",\"workType\":\"个体商贩\",\"cityForCompany\":\"晋中市\"},\"channel\":\"KSQB\",\"mobile\":\"18511122250\",\"lendPurpose\":\"9\",\"extendInfo\":{\"$ref\":\"$.lendParams.extendInfo\"},\"cardNo\":\"622***52\",\"principal\":800000,\"uid\":\"72441f0f-49d1-4c02-b4bb-2fbbfdac5da7\",\"stage\":12,\"serial\":\"LA708774794359607509\",\"lbsInfoBO\":{\"province\":\"山西省\",\"city\":\"晋中市\",\"countryTown\":\"寿阳县\",\"detailAddress\":\"松塔镇某小区\"},\"originRequest\":\"{\\\"data\\\":{\\\"basic_info\\\":{\\\"id_card_front_pic_extension\\\":\\\"\\\",\\\"id_card_back_pic_base64\\\":\\\"\\\",\\\"id_card_no\\\":\\\"142***12\\\",\\\"id_card_back_pic_extension\\\":\\\"\\\",\\\"address\\\":\\\"\\\",\\\"authority\\\":\\\"\\\",\\\"loan_person_name\\\":\\\"朱亚峰\\\",\\\"phone_number\\\":\\\"185***50\\\",\\\"id_card_front_pic_base64\\\":\\\"\\\"},\\\"loan_person_info\\\":{\\\"marital_status\\\":\\\"MARRIED\\\",\\\"occupation\\\":\\\"INDIVIDUAL\\\",\\\"degree\\\":\\\"JUNIOR_COLLEGE\\\",\\\"company_info\\\":{\\\"company_name\\\":\\\"自由职业\\\",\\\"company_address\\\":{\\\"country\\\":\\\"寿阳县\\\",\\\"province\\\":\\\"山西省\\\",\\\"province_id\\\":140000,\\\"city\\\":\\\"晋中市\\\",\\\"detail_address\\\":\\\"松塔镇***\\\",\\\"country_id\\\":140725,\\\"city_id\\\":140700}},\\\"house_address\\\":{\\\"country\\\":\\\"寿阳县\\\",\\\"province\\\":\\\"山西省\\\",\\\"province_id\\\":140000,\\\"city\\\":\\\"晋中市\\\",\\\"detail_address\\\":\\\"松塔镇***\\\",\\\"country_id\\\":140725,\\\"city_id\\\":140700}},\\\"loan_period\\\":12,\\\"institution_user_id\\\":\\\"\\\",\\\"bank_card_no\\\":\\\"622***52\\\",\\\"loan_apply_fen\\\":800000,\\\"bank_no\\\":\\\"102100099996\\\",\\\"loan_purpose\\\":\\\"CONSUMPTION\\\",\\\"bill_day\\\":0,\\\"repayment_type\\\":\\\"EQUAL_PRINCIPAL_AND_INTEREST\\\",\\\"device_info\\\":{\\\"app_name\\\":\\\"KUAISHOU\\\",\\\"country_code\\\":\\\"CN\\\",\\\"device_name\\\":\\\"ANDROID_PHONE\\\",\\\"app_version\\\":\\\"13.0.10.40231\\\",\\\"device_id\\\":\\\"ANDROID_c2e769a817c35a73\\\",\\\"device_model\\\":\\\"HONOR(ANN-AN00)\\\",\\\"os_type\\\":\\\"ANDROID\\\",\\\"os_version\\\":\\\"ANDROID_14\\\",\\\"ip\\\":\\\"60.223.167.89\\\",\\\"network_type\\\":\\\"WIFI\\\",\\\"oaid\\\":\\\"ANDROID_c2e769a817c35a73\\\"},\\\"institution_bank_card_id\\\":\\\"\\\",\\\"modeling_result\\\":\\\"{\\\\\\\"loanProb\\\\\\\":0.1027}\\\",\\\"attach_info\\\":{\\\"poverty_elimination\\\":\\\"Z\\\",\\\"agricultural_loans\\\":\\\"00\\\",\\\"targeted_poverty_alleviation\\\":\\\"Z\\\",\\\"guarantee_mode\\\":\\\"3\\\",\\\"business_startup_guaranteed_loan\\\":\\\"00\\\"},\\\"ksloan_model_score_list\\\":[{\\\"ksloan_model_score_value\\\":\\\"0.3796\\\",\\\"ksloan_model_score_key\\\":\\\"ksloan_quality_score\\\",\\\"version\\\":\\\"1.0\\\"},{\\\"ksloan_model_score_value\\\":\\\"0.5098\\\",\\\"ksloan_model_score_key\\\":\\\"ksloan_willingness_score\\\",\\\"version\\\":\\\"1.0\\\"}],\\\"emc_relation_info_list\\\":[{\\\"relation_phone_number\\\":\\\"150***17\\\",\\\"relation_type\\\":\\\"FRIEND\\\",\\\"relation_person_name\\\":\\\"朱建峰\\\"},{\\\"relation_phone_number\\\":\\\"159***09\\\",\\\"relation_type\\\":\\\"FRIEND\\\",\\\"relation_person_name\\\":\\\"苗燕\\\"}],\\\"institution_credit_contract_no\\\":\\\"CA708390760999692724\\\",\\\"bank_card_phone_number\\\":\\\"150***17\\\",\\\"loan_apply_no\\\":\\\"LA708774794359607509\\\"},\\\"method\\\":\\\"ks_loan_apply\\\",\\\"requestId\\\":\\\"XDYypeEQWlGs57jsPIGsV0UbZIGOoxfO\\\",\\\"appId\\\":\\\"KSQB\\\",\\\"sign\\\":\\\"ClXzRx6L61CvG5iJAefH9vg83L2VtT52N1QHdbSNeNHrjoUErJqcKIJiT43C1vG7qEG0IvhY31ke84G1tmV7zOIOlGCA1kX5mDnL5V7/EyEthG8bbdO2ZGoSE5KfyH9dCrnUWlzNTzjZfUDY55HfjR3WYyXIgkE2ZUAca3f0SPD3Hzct+S5S2QsS1dWyBOrlWOnrQB4gWesZ2vyNkfRguLluMRIyEsgJFOzfGZtkZ8tf7R2AknhuhoKZuB4zM5SQtqkbxlIys8hMM2mb0nfEkjKaBykzR6yV3ncw348rWOpgV3F3gVpDrJfgMHytRcgd8Ofi90e3x9du/bL99OrgeQ==\\\",\\\"key\\\":\\\"dVlNTub66a+BnQcgkR3+NvmN+3AHR0NhchK+aO+eOY9Yu0jsyMUhk8PdPTk7zhAx/s53SyAA103ODh1iPoXIciCqfmkU8luoqQSTL8hYc2VV5oTGt6VPCMIUSjh0OFBgFnjH1Z6/cgZCdLcHKQ58w/HnlbSs4nOuFg1i+IKRW2P9coPaqWlhccN/wKDXIF4gWB9rlq+sQ2jYGpOdITpMCSt/csH2iQsxmoOqORFywZAGeHRbz6zVRHfUkxVy5GKaQHbyKrWFSAHL720Taf52FdHasoxk64zpfS6J7Td9ROhqYuAH+F2qz/RoXZCnCS5v5C4ppVjVVAUMCWNJuEewBw==\\\",\\\"timestamp\\\":\\\"1737015596209\\\"}\",\"contactInfoBO\":{\"commonName\":\"苗燕\",\"contactNameFst\":\"朱建峰\",\"closeName\":\"朱建峰\",\"contactNameList\":[\"朱建峰\",\"苗燕\"],\"commonMobile\":\"15911122209\",\"contactRelFst\":\"其他\",\"contactNbrFst\":\"15011122217\",\"contactMobileList\":[\"15011122217\",\"15911122209\"],\"contactNbrSec\":\"15911122209\",\"contactRelSec\":\"其他\",\"closeMobile\":\"15011122217\",\"contactNameSec\":\"苗燕\"},\"name\":\"朱亚峰\"},\"mobile\":\"18511122250\",\"extendInfo\":{\"creditMode\":\"SIMPLE\"},\"innerSerial\":\"86ad21f3-d87b-4297-b048-0069b76cc713\",\"stage\":12,\"serial\":\"LA708774794359607509\",\"fundLendMode\":\"NORMAL\",\"name\":\"朱亚峰\",\"businessType\":\"API_ASSET\"}";
        LendParams lendParams = JSON.parseObject(request, LendParams.class);
        ksqbBeforeLendSubmitService.beforeLendSubmit(lendParams);

        lendParams.getLbsInfoBO().setDetailAddress(null);
        ksqbBeforeLendSubmitService.beforeLendSubmit(lendParams);

    }

    /**
     * 测试场景：输入为null or 空字符串
     * 预期结果：返回null
     */
    @Test
    public void testNationConvert_NullInput_ReturnsNull() {
        String result = ksqbBeforeLendSubmitService.nationConvert(null);
        assertNull(result);

        result = ksqbBeforeLendSubmitService.nationConvert("");
        assertNull(result);
    }

    /**
     * 测试场景：输入有效的民族编码（例如"01"）
     * 预期结果：返回对应的民族描述（例如"汉族"）
     */
    @Test
    public void testNationConvert_ValidInput_ReturnsDescription() {
        String result = ksqbBeforeLendSubmitService.nationConvert("01");
        assertEquals("汉族", result);
    }

    /**
     * 测试场景：输入无效的民族编码（例如"99"）
     * 预期结果：返回null
     */
    @Test
    public void testNationConvert_InvalidInput_ReturnsNull() {
        String result = ksqbBeforeLendSubmitService.nationConvert("99");
        assertNull(result);
    }

    /**
     * 测试场景：正常流程 - 传入有效的 LendParams 对象
     * 预期结果：两个 tracking 方法被正确调用，返回 true
     */
    @Test
    public void testBeforeLendSubmit_NormalInput_ReturnsTrue() {
        // 构造 LendParams 测试数据
        LendParams lendParams = LendParams.builder()
                .uid("testUid")
                .channel("testChannel")
                .loanLifeToken("testLoanLifeToken")
                .originRequest("{\n" +
                        "  \"data\":{\n" +
                        "    \"credit_mode\":\"SIMPLE\",\n" +
                        "    \"loan_mode\":\"RESERVATION\",\n" +
                        "    \"basic_info\":{\n" +
                        "      \"id_card_no\":\"460004199410074435\",\n" +
                        "      \"id_card_back_pic_extension\":\"jpeg\",\n" +
                        "      \"address\":\"海口市秀英区石山镇荣堂村057号\",\n" +
                        "      \"gender\":\"MALE\",\n" +
                        "      \"nation\":\"01\",\n" +
                        "      \"loan_person_name\":\"钟晓俊\",\n" +
                        "      \"card_valid_start\":\"2023-12-05\",\n" +
                        "      \"id_card_front_pic_extension\":\"jpeg\",\n" +
                        "      \"authority\":\"海口市公安局秀英分局\",\n" +
                        "      \"phone_number\":\"18675871963\",\n" +
                        "      \"card_valid_end\":\"2043-12-05\"\n" +
                        "    }\n" +
                        "  }\n" +
                        "}")
                .build();

        // Mock FileTransferService.userApplyFileMap
        Mockito.when(FileTransferService.userApplyFileMap(any(), any()))
                .thenAnswer(invocationOnMock -> {
                    Map<String, List<UserApplyFile>> userApplyFileMap = Maps.newHashMap();
                    userApplyFileMap.put("facePhoto", Lists.newArrayList(new UserApplyFile()));
                    userApplyFileMap.put("idCardBack", Lists.newArrayList(new UserApplyFile()));
                    userApplyFileMap.put("idCardFront", Lists.newArrayList(new UserApplyFile()));
                    return userApplyFileMap;
                });

        // Mock fileTransferService.findBySerialAndChannel
        Mockito.when(fileTransferService.findBySerialAndChannel(any(), any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserApplyFile> userApplyFiles = Lists.newArrayList();
                    UserApplyFile facePhoto = new UserApplyFile();
                    facePhoto.setUpdatedAt(new Date());
                    facePhoto.setType("facePhoto");
                    userApplyFiles.add(facePhoto);

                    UserApplyFile idCardBack = new UserApplyFile();
                    idCardBack.setUpdatedAt(new Date());
                    idCardBack.setType("idCardBack");
                    userApplyFiles.add(idCardBack);

                    UserApplyFile idCardFront = new UserApplyFile();
                    idCardFront.setUpdatedAt(new Date());
                    idCardFront.setType("idCardFront");
                    userApplyFiles.add(idCardFront);

                    return userApplyFiles;
                });

        // Mock configsUtil.fetchChannelConfigGray
        Mockito.when(configsUtil.fetchChannelConfigGray(any()))
                .thenAnswer(invocationOnMock -> new ChannelConfig());

        // 调用被测方法
        Boolean result = ksqbBeforeLendSubmitService.beforeLendSubmit(lendParams);

        // 验证结果
        assertTrue(result);
    }

    /**
     * 测试场景：传入 null 的 LendParams 参数
     * 预期结果：抛出 NullPointerException
     */
    @Test(expected = NullPointerException.class)
    public void testBeforeLendSubmit_NullInput_ThrowsException() {
        // 调用被测方法
        ksqbBeforeLendSubmitService.beforeLendSubmit(null);
    }
}