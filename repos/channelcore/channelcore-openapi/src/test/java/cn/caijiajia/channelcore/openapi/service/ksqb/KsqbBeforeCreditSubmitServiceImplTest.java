package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.openapi.service.ImgFileTransferService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/5/16 17:05
 */
public class KsqbBeforeCreditSubmitServiceImplTest {

    @InjectMocks
    private KsqbBeforeCreditSubmitServiceImpl ksqbBeforeCreditSubmitService;

    @Mock
    private ImageDataService imageDataService;

    @Mock
    private ImgFileTransferService FileTransferService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(FileTransferService.userApplyFileMap(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    Map<String, List<UserApplyFile>> userApplyFileMap = Maps.newHashMap();

                    userApplyFileMap.put("facePhoto",Lists.newArrayList(new UserApplyFile()));
                    userApplyFileMap.put("idCardBack",Lists.newArrayList(new UserApplyFile()));
                    userApplyFileMap.put("idCardFront",Lists.newArrayList(new UserApplyFile()));
                    return userApplyFileMap;
                });

    }
    @Test
    public void beforeCreditSubmit() {

        Map<String, Object> extendData = Maps.newHashMap();
        extendData.put("originRequest","{\"method\":\"ks_credit_apply\",\"data\":{\"credit_apply_no\":\"CA532650498139099133\",\"basic_info\":{\"loan_person_name\":\"喻泽惠\",\"id_card_no\":\"420101199403163631\",\"phone_number\":\"13004711588\",\"id_card_front_pic_base64\":\"5q2j6Z2i6Lqr5Lu96K+B\",\"id_card_front_pic_extension\":\"JPG\",\"id_card_back_pic_base64\":\"6IOM6Z2i6Lqr5Lu96K+B\",\"id_card_back_pic_extension\":\"JPG\",\"gender\":\"MALE\",\"address\":\"江苏省宿迁市宿豫区浦东国际花园南33\",\"authority\":\"南京市公安局江宁分局\",\"card_valid_start\":\"2010-04-05\",\"card_valid_end\":\"长期\",\"nation\":\"01\"},\"loan_person_info\":{\"occupation\":\"NORMAL\",\"degree\":\"UNIVERSITY\",\"marital_status\":\"MARRIED\",\"month_income_range\":\"RANGE_10000_20000\",\"house_address\":{\"province\":\"北京市\",\"province_id\":\"110000\",\"city\":\"北京市\",\"city_id\":110000,\"country\":\"海淀区\",\"country_id\":110108,\"detail_address\":\"XX街道XX号\"},\"company_info\":{\"company_name\":\"XXX公司\",\"company_address\":{\"province\":\"北京市\",\"province_id\":\"110000\",\"city\":\"北京市\",\"city_id\":110000,\"country\":\"海淀区\",\"country_id\":110108,\"detail_address\":\"XX街道XX号\"}}},\"face_verify_info\":{\"face_score\":\"78.98\",\"face_provider\":\"ALI\",\"face_pic_base64\":\"5Lq66IS454Wn54mH\",\"face_time\":1695026982384,\"face_pic_extension\":\"JPG\"},\"emc_relation_info_list\":[{\"relation_person_name\":\"张大大\",\"relation_phone_number\":\"17632817361\",\"relation_type\":\"FATHER\"},{\"relation_person_name\":\"李四\",\"relation_phone_number\":\"13573268732\",\"relation_type\":\"FRIEND\"}],\"device_info\":{\"ip\":\"39.144.158.127\",\"imei\":\"\",\"app_name\":\"KUAISHOU\",\"app_version\":\"11.8.10.1810488\",\"country_code\":\"CN\",\"device_name\":\"iPhone\",\"device_id\":\"FCE7E2C6-C802-43FE-A7C3-CEC64B1EA237\",\"idfa\":\"FCE7E2C6-C802-43FE-A7C3-CEC64B1EA237\",\"network_type\":\"WIFI\",\"network_operator\":\"\",\"os_type\":\"iOS\",\"os_version\":\"iOS_16.5.1\",\"device_model\":\"iPhone14,5\"},\"modeling_reuslt\":{\"group\":\"1\",\"score_list\":[{\"score_id\":1,\"score_key\":\"m1\",\"score\":90,\"version\":\"0.1\"},{\"score_id\":2,\"score_key\":\"m2\",\"score\":85,\"version\":\"0.1\"},{\"score_id\":3,\"score_key\":\"m3\",\"score\":95,\"version\":\"0.1\"}]}}}");
        IdentificationInfoReq identificationInfoBO = new IdentificationInfoReq();
        CreditApplyRequest applyRequest = new CreditApplyRequest();
        applyRequest.setExtendData(extendData);
        applyRequest.setIdentificationInfoBO(identificationInfoBO);
        ksqbBeforeCreditSubmitService.beforeCreditSubmit(applyRequest);
    }
}