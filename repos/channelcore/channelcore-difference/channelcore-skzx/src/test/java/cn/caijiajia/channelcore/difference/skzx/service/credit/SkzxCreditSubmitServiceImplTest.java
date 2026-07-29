package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.CreditCoreDelegator;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.IdCardOcrResp;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxCreditSubmitServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxCreditSubmitServiceImpl service;
    @Mock
    private SkzxUserImageService skzxUserImageService;
    @Mock
    private CreditCoreDelegator creditCoreDelegator;
    @Mock
    private ConfigsUtil configsUtil;

    @Test
    public void test() throws Exception {
        when(skzxUserImageService, "getUserImagesForOcr", any(), any()).thenReturn(new HashMap<>());
        when(skzxUserImageService, "getUserImages", any(), any()).thenReturn(new HashMap<>());
        final IdCardOcrResp idCardOcrResp = new IdCardOcrResp();
        idCardOcrResp.setValidDate("19920915-20081217");
        when(creditCoreDelegator, "idCardOcr", any(), any(), any(), any(), any()).thenReturn(idCardOcrResp);
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject());
        service.afterPropertiesSet();
        service.getCreditChannel();
        service.beforeCreditSubmit(JSONObject.parseObject("{\n" +
                "\t\"applyNo\": \"C280E9F3-D1B7-7A81-c4b3-c8A85114C8ED4\",\n" +
                "\t\"channel\": \"SKZX\",\n" +
                "\t\"channelParams\": {\n" +
                "\t\t\"api_append_access_outs\": {}\n" +
                "\t},\n" +
                "\t\"contactInfoBO\": {\n" +
                "\t\t\"closeMobile\": \"18266768891\",\n" +
                "\t\t\"closeName\": \"孔晨\",\n" +
                "\t\t\"commonMobile\": \"18266768892\",\n" +
                "\t\t\"commonName\": \"孔涛\",\n" +
                "\t\t\"contactNameFst\": \"孔晨\",\n" +
                "\t\t\"contactNameSec\": \"孔涛\",\n" +
                "\t\t\"contactNbrFst\": \"18266768891\",\n" +
                "\t\t\"contactNbrSec\": \"18266768892\",\n" +
                "\t\t\"contactRelFst\": \"夫妻\",\n" +
                "\t\t\"contactRelSec\": \"其他\"\n" +
                "\t},\n" +
                "\t\"cuid\": \"12cdw1xsds1111\",\n" +
                "\t\"extendData\": {\n" +
                "\t\t\"originRequest\": {\n" +
                "\t\t\t\"linkmanInfo\": {\n" +
                "\t\t\t\t\"relationshipB\": \"70\",\n" +
                "\t\t\t\t\"relationshipA\": \"20\",\n" +
                "\t\t\t\t\"phoneB\": \"18266768892\",\n" +
                "\t\t\t\t\"nameB\": \"孔涛\",\n" +
                "\t\t\t\t\"nameA\": \"孔晨\",\n" +
                "\t\t\t\t\"phoneA\": \"18266768891\"\n" +
                "\t\t\t},\n" +
                "\t\t\t\"userInfo\": {\n" +
                "\t\t\t\t\"education\": \"60\",\n" +
                "\t\t\t\t\"province\": \"650000\",\n" +
                "\t\t\t\t\"city\": \"659000\",\n" +
                "\t\t\t\t\"marriage\": \"10\",\n" +
                "\t\t\t\t\"district\": \"659010\",\n" +
                "\t\t\t\t\"idCardNo\": \"420101198202124623\",\n" +
                "\t\t\t\t\"addrDetail\": \"新疆维吾尔自治区阿勒泰地区胡杨河市\",\n" +
                "\t\t\t\t\"mobile\": \"18266768899\",\n" +
                "\t\t\t\t\"name\": \"孔晨涛\",\n" +
                "\t\t\t\t\"workAddr\": \"新疆维吾尔自治区阿勒泰地区胡杨河市1111\",\n" +
                "\t\t\t\t\"monthlyIncome\": \"2\"\n" +
                "\t\t\t},\n" +
                "\t\t\t\"agreementTime\": \"20221223155101\",\n" +
                "\t\t\t\"bankCardInfo\": {\n" +
                "\t\t\t\t\"bankCode\": \"0005\",\n" +
                "\t\t\t\t\"bankCardNo\": \"327838290392033232323\",\n" +
                "\t\t\t\t\"userMobile\": \"18266768899\",\n" +
                "\t\t\t\t\"idCardNo\": \"420101198202124623\",\n" +
                "\t\t\t\t\"userName\": \"孔晨涛\"\n" +
                "\t\t\t},\n" +
                "\t\t\t\"productCode\": \"huanbei\",\n" +
                "\t\t\t\"idCardOcrInfo\": {\n" +
                "\t\t\t\t\"positive\": \"dwadwdw\",\n" +
                "\t\t\t\t\"negative\": \"dwdwdwdwdw\"\n" +
                "\t\t\t},\n" +
                "\t\t\t\"geoInfo\": {\n" +
                "\t\t\t\t\"latitude\": \"17.0914633\",\n" +
                "\t\t\t\t\"longitude\": \"21.150069\"\n" +
                "\t\t\t},\n" +
                "\t\t\t\"creditApplyNo\": \"C280E9F3-D1B7-7A81-c4b3-c8A85114C8ED4\",\n" +
                "\t\t\t\"applyTime\": \"20221223155101\",\n" +
                "\t\t\t\"faceInfo\": {\n" +
                "\t\t\t\t\"assayType\": \"FACEAA\",\n" +
                "\t\t\t\t\"assayTime\": \"20221223155101\"\n" +
                "\t\t\t},\n" +
                "\t\t\t\"userId\": \"12cdw1xsds1111\"\n" +
                "\t\t},\n" +
                "\t\t\"diversionFlag\": false\n" +
                "\t},\n" +
                "\t\"faceInfoBO\": {\n" +
                "\t\t\"facePhoto\": {\n" +
                "\t\t\t\"bucketName\": \"lattebank-applycenter-sit\",\n" +
                "\t\t\t\"fileName\": \"f4398f7d-d9ac-4f60-8ff6-aa45093aa0a1\",\n" +
                "\t\t\t\"filePath\": \"channelcore/DDJR/face/photo/\"\n" +
                "\t\t},\n" +
                "\t\t\"photo1\": {\n" +
                "\t\t\t\"$ref\": \"$.faceInfoBO.facePhoto\"\n" +
                "\t\t},\n" +
                "\t\t\"photo2\": {\n" +
                "\t\t\t\"$ref\": \"$.faceInfoBO.facePhoto\"\n" +
                "\t\t},\n" +
                "\t\t\"photo3\": {\n" +
                "\t\t\t\"$ref\": \"$.faceInfoBO.facePhoto\"\n" +
                "\t\t},\n" +
                "\t\t\"photo4\": {\n" +
                "\t\t\t\"$ref\": \"$.faceInfoBO.facePhoto\"\n" +
                "\t\t},\n" +
                "\t\t\"supplier\": \"TC\"\n" +
                "\t},\n" +
                "\t\"identificationInfoBO\": {\n" +
                "\t\t\"identificationAddress\": \"江苏省宿迁市宿豫区浦东国际花园南33\",\n" +
                "\t\t\"identificationNo\": \"420101198202124623\",\n" +
                "\t\t\"issueGroup\": \"关南京市公安局江宁分局\",\n" +
                "\t\t\"name\": \"孔晨涛\",\n" +
                "\t\t\"nation\": \"汉\",\n" +
                "\t\t\"validDate\": \"2010.04.05-2030.04.05\"\n" +
                "\t},\n" +
                "\t\"lawId\": \"973849d5-e0f1-4ff7-a479-8740f958d32b\",\n" +
                "\t\"lbsInfoBO\": {\n" +
                "\t\t\"city\": \"新疆维吾尔自治区自治区直辖县级行政区划\",\n" +
                "\t\t\"countryTown\": \"新疆维吾尔自治区阿勒泰地区胡杨河市\",\n" +
                "\t\t\"detailAddress\": \"新疆维吾尔自治区阿勒泰地区胡杨河市\",\n" +
                "\t\t\"meridian\": \"21.150069\",\n" +
                "\t\t\"parallel\": \"17.0914633\",\n" +
                "\t\t\"province\": \"新疆维吾尔自治区\"\n" +
                "\t},\n" +
                "\t\"uid\": \"49a32204-fb29-446a-8ff5-0b0975b4c222\",\n" +
                "\t\"userBaseInfoBO\": {\n" +
                "\t\t\"auditMobile\": \"18266768899\",\n" +
                "\t\t\"birthDay\": \"19820212\",\n" +
                "\t\t\"educationEnum\": \"SENIOR_SCHOOL\",\n" +
                "\t\t\"identificationNo\": \"420101198202124623\",\n" +
                "\t\t\"marriageEnum\": \"MARRIAGED\",\n" +
                "\t\t\"mobile\": \"18266768899\",\n" +
                "\t\t\"name\": \"孔晨涛\",\n" +
                "\t\t\"residenceAddress\": \"新疆维吾尔自治区阿勒泰地区胡杨河市\",\n" +
                "\t\t\"sex\": \"女\",\n" +
                "\t\t\"workType\": \"其他\"\n" +
                "\t},\n" +
                "\t\"userId\": \"12cdw1xsds1111\"\n" +
                "}", CreditApplyRequest.class));
    }
}