package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.applycenter.common.bo.apply.*;
import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.applycenter.common.constant.SceneEnum;
import cn.caijiajia.applycenter.common.req.api.ApplyReq;
import cn.caijiajia.applycenter.common.req.collect.CustomerContactDto;
import cn.caijiajia.applycenter.common.req.collect.CustomerReq;
import cn.caijiajia.applycenter.common.resp.ApplySubmitRecordResp;
import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.applycenter.common.resp.audit.AuditStatusResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyResp;
import cn.caijiajia.channelcoreapi.constants.credit.*;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import cn.caijiajia.channelcoreapi.domain.applycenter.AuditStatusBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.*;
import cn.caijiajia.channelcoreapi.domain.creditcore.LbsCreditBO;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataBO;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.po.FileRecord;
import cn.caijiajia.tradengine.apply.common.bo.ImgStoreInfoBo;
import cn.caijiajia.tradengine.apply.common.req.CustomerSupplementReq;
import org.junit.Before;
import org.junit.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.Assert.*;

/**
 * CreditApplyMapping单元测试
 *
 * @author wangtaotao
 * @date 2025/12/9
 */
public class CreditApplyMappingTest {

    private static final String TEST_CHANNEL = "ZHX";
    private static final String TEST_APPLY_SERIAL = "REQ202512090001";
    private static final String TEST_UID = "1234567890";
    private static final String TEST_CUID = "CUID123456";
    private static final String TEST_NAME = "张三";
    private static final String TEST_MOBILE = "13800138000";
    private static final String TEST_ID_NO = "110101199001011234";
    private CreditApplyMapping creditApplyMapping;

    @Before
    public void setUp() {
        creditApplyMapping = Mappers.getMapper(CreditApplyMapping.class);
    }

    /**
     * 测试进件扩展参数对象转换
     */
    @Test
    public void testConvertCreditApplyExtend() {
        // 准备测试数据
        CreditApplyReq.CreditApplyChannelExtendFacts extendFacts = new CreditApplyReq.CreditApplyChannelExtendFacts();

        // 执行转换
        CreditApplyExtendFacts result = creditApplyMapping.convertCreditApplyExtend(extendFacts);

        // 验证结果
        assertNotNull(result);
    }

    /**
     * 测试进件扩展参数对象转换 - null场景
     */
    @Test
    public void testConvertCreditApplyExtend_Null() {
        // 执行转换
        CreditApplyExtendFacts result = creditApplyMapping.convertCreditApplyExtend(null);

        // 验证结果
        assertNull(result);
    }

    /**
     * 测试进件请求对象转换
     */
    @Test
    public void testConvertCreditApplyBO() {
        // 准备测试数据
        CreditApplyReq creditApplyReq = new CreditApplyReq();
        creditApplyReq.setChannel(TEST_CHANNEL);
        creditApplyReq.setChannelCreditApplySerial(TEST_APPLY_SERIAL);
        creditApplyReq.setChannelAccountId("ACCOUNT123");
        creditApplyReq.setCuid(TEST_CUID);
        creditApplyReq.setUid(TEST_UID);

        // 执行转换
        CreditApplyBO result = creditApplyMapping.convertCreditApplyBO(creditApplyReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(TEST_CHANNEL, result.getChannel());
        assertEquals(TEST_APPLY_SERIAL, result.getApplySerial());
        assertEquals("ACCOUNT123", result.getChannelAccountId());
        assertEquals(TEST_CUID, result.getCuid());
        assertEquals(TEST_UID, result.getUid());
        assertNotNull(result.getLawId()); // lawId应该由UUID生成
    }

    /**
     * 测试进件上下文对象转换
     */
    @Test
    public void testConvertCreditApplyContext() {
        // 准备测试数据
        CreditApplyReq creditApplyReq = new CreditApplyReq();
        creditApplyReq.setChannel(TEST_CHANNEL);
        creditApplyReq.setChannelCreditApplySerial(TEST_APPLY_SERIAL);
        creditApplyReq.setUid(TEST_UID);

        // 执行转换
        CreditApplyContext result = creditApplyMapping.convertCreditApplyContext(creditApplyReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(TEST_APPLY_SERIAL, result.getApplySerial());
        assertNotNull(result.getCreditApplyBO());
        assertEquals(TEST_CHANNEL, result.getCreditApplyBO().getChannel());
    }

    /**
     * 测试进件响应对象转换
     */
    @Test
    public void testConvertCreditApplyResponse() {
        // 准备测试数据
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setChannel(TEST_CHANNEL);
        creditApplyBO.setApplySerial(TEST_APPLY_SERIAL);
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.INIT);
        creditApplyBO.setUid(TEST_UID);

        // 执行转换
        CreditApplyResp result = creditApplyMapping.convertCreditApplyResponse(creditApplyBO);

        // 验证结果
        assertNotNull(result);
        assertEquals(CreditApplyStatus.INIT.getCreditStatus(), result.getCreditStatus());
    }

    /**
     * 测试位置对象转换
     */
    @Test
    public void testConvertLbsCreditBO() {
        // 准备测试数据
        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setDetailAddress("北京市朝阳区xx路xx号");
        lbsInfo.setProvince("北京市");
        lbsInfo.setCity("北京市");
        lbsInfo.setMeridian("116.40");
        lbsInfo.setParallel("39.90");

        // 执行转换
        LbsCreditBO result = creditApplyMapping.convertLbsCreditBO(lbsInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals("北京市朝阳区xx路xx号", result.getAddress());
        assertEquals("北京市", result.getProvince());
        assertEquals("北京市", result.getCity());
    }

    /**
     * 测试位置对象转换 - null场景
     */
    @Test
    public void testConvertLbsCreditBO_Null() {
        // 执行转换
        LbsCreditBO result = creditApplyMapping.convertLbsCreditBO(null);

        // 验证结果
        assertNull(result);
    }

    /**
     * 测试影像件对象转换
     */
    @Test
    public void testConvertImageInfo() {
        // 准备测试数据
        FileRecord fileRecord = new FileRecord();
        fileRecord.setFileBucketName("bucket123");
        fileRecord.setFilePath("/path/to/file.jpg");
        fileRecord.setFileType(ImageType.IDCARD_FRONT);

        // 执行转换
        ImageInfo result = creditApplyMapping.convertImageInfo(fileRecord);

        // 验证结果
        assertNotNull(result);
        assertEquals("bucket123", result.getBucketName());
        assertEquals("/path/to/file.jpg", result.getFileName());
    }

    /**
     * 测试工作类型对象转换
     */
    @Test
    public void testConvertWorkType() {
        // 测试有效值
        String result = creditApplyMapping.convertWorkType(WorkType.WORK01);
        assertNotNull(result);
        assertEquals(WorkType.WORK01.getDesc(), result);

        // 测试null值
        String nullResult = creditApplyMapping.convertWorkType(null);
        assertNull(nullResult);
    }

    /**
     * 测试月收入对象转换
     */
    @Test
    public void testConvertMonthlyIncome() {
        // 测试有效值
        String result = creditApplyMapping.convertMonthlyIncome(MonthlyIncomeLever.MONTH_LEVEL_1);
        assertNotNull(result);
        assertEquals(MonthlyIncomeLever.MONTH_LEVEL_1.getDesc(), result);

        // 测试null值
        String nullResult = creditApplyMapping.convertMonthlyIncome(null);
        assertNull(nullResult);
    }

    /**
     * 测试居住类型对象转换
     */
    @Test
    public void testConvertResidenceType() {
        // 测试有效值
        String result = creditApplyMapping.convertResidenceType(ResidenceType.OWNED);
        assertNotNull(result);
        assertEquals(ResidenceType.OWNED.getDesc(), result);

        // 测试null值
        String nullResult = creditApplyMapping.convertResidenceType(null);
        assertNull(nullResult);
    }

    /**
     * 测试性别对象转换
     */
    @Test
    public void testConvertGender() {
        // 测试有效值 - 男性
        String maleResult = creditApplyMapping.convertGender(Gender.MALE);
        assertNotNull(maleResult);
        assertEquals(Gender.MALE.getDesc(), maleResult);

        // 测试有效值 - 女性
        String femaleResult = creditApplyMapping.convertGender(Gender.FEMALE);
        assertNotNull(femaleResult);
        assertEquals(Gender.FEMALE.getDesc(), femaleResult);

        // 测试null值
        String nullResult = creditApplyMapping.convertGender(null);
        assertNull(nullResult);
    }

    /**
     * 测试学历对象转换
     */
    @Test
    public void testConvertApplyEducationEnum() {
        // 测试有效值
        ApplyEducationEnum result = creditApplyMapping.convertApplyEducationEnum(Education.PRIMARY_SCHOOL);
        assertNotNull(result);
        assertEquals(Education.PRIMARY_SCHOOL.getApplyEducationEnum(), result);

        // 测试null值
        ApplyEducationEnum nullResult = creditApplyMapping.convertApplyEducationEnum(null);
        assertNull(nullResult);
    }

    /**
     * 测试婚姻对象转换
     */
    @Test
    public void testConvertApplyMarriageEnum() {
        // 测试有效值 - 已婚
        ApplyMarriageEnum marriedResult = creditApplyMapping.convertApplyMarriageEnum(Marriage.MARRIAGE);
        assertNotNull(marriedResult);
        assertEquals(Marriage.MARRIAGE.getApplyMarriageEnum(), marriedResult);

        // 测试有效值 - 未婚
        ApplyMarriageEnum singleResult = creditApplyMapping.convertApplyMarriageEnum(Marriage.UN_MARRIAGE);
        assertNotNull(singleResult);
        assertEquals(Marriage.UN_MARRIAGE.getApplyMarriageEnum(), singleResult);

        // 测试null值
        ApplyMarriageEnum nullResult = creditApplyMapping.convertApplyMarriageEnum(null);
        assertNull(nullResult);
    }

    /**
     * 测试用户基本信息对象转换
     */
    @Test
    public void testConvertUserBaseInfoBO() {
        // 准备测试数据
        UserBaseInfo userBaseInfo = new UserBaseInfo();
        userBaseInfo.setName(TEST_NAME);
        userBaseInfo.setMobile(TEST_MOBILE);
        userBaseInfo.setIdentificationNo(TEST_ID_NO);
        userBaseInfo.setWorkType(WorkType.WORK01);
        userBaseInfo.setResidenceType(ResidenceType.OWNED);
        userBaseInfo.setMonthlyIncome(MonthlyIncomeLever.MONTH_LEVEL_1);
        userBaseInfo.setGender(Gender.MALE);
        userBaseInfo.setEducation(Education.PRIMARY_SCHOOL);
        userBaseInfo.setMarriage(Marriage.MARRIAGE);

        // 执行转换
        UserBaseInfoBO result = creditApplyMapping.convertUserBaseInfoBO(userBaseInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals(TEST_NAME, result.getName());
        assertEquals(TEST_MOBILE, result.getMobile());
        assertEquals(TEST_ID_NO, result.getIdentificationNo());
        assertEquals(WorkType.WORK01.getDesc(), result.getWorkType());
        assertEquals(ResidenceType.OWNED.getDesc(), result.getResidenceType());
        assertEquals(MonthlyIncomeLever.MONTH_LEVEL_1.getDesc(), result.getMonthlyIncome());
        assertEquals(Gender.MALE.getDesc(), result.getSex());
        assertEquals(Education.PRIMARY_SCHOOL.getApplyEducationEnum(), result.getEducationEnum());
        assertEquals(Marriage.MARRIAGE.getApplyMarriageEnum(), result.getMarriageEnum());
    }

    /**
     * 测试身份证对象转换
     */
    @Test
    public void testConvertIdentificationInfoBO() {
        // 准备测试数据
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdentificationNo(TEST_ID_NO);
        identificationInfo.setIdentificationAddress("北京市朝阳区");
        identificationInfo.setNation("汉族");
        identificationInfo.setIssueGroup("朝阳分局");
        identificationInfo.setValidDate("20200101-20300101");

        // 执行转换
        IdentificationInfoBO result = creditApplyMapping.convertIdentificationInfoBO(identificationInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals(TEST_ID_NO, result.getIdentificationNo());
        assertEquals("北京市朝阳区", result.getIdentificationAddress());
        assertEquals("汉族", result.getNation());
        assertEquals("朝阳分局", result.getIssueGroup());
    }

    /**
     * 测试关系对象转换
     */
    @Test
    public void testConvertRelation() {
        // 测试有效值
        String result = creditApplyMapping.convertRelation(Relation.USER_RELATION_PARENT);
        assertNotNull(result);
        assertEquals(Relation.USER_RELATION_PARENT.name(), result);

        // 测试null值
        String nullResult = creditApplyMapping.convertRelation(null);
        assertNull(nullResult);
    }

    /**
     * 测试联系人对象转换
     */
    @Test
    public void testConvertContactInfoBO() {
        // 准备测试数据
        ContactInfo contactInfo = new ContactInfo();
        contactInfo.setCloseName("李四");
        contactInfo.setCloseMobile("13900139000");
        contactInfo.setContactRelFst(Relation.USER_RELATION_PARENT);
        contactInfo.setCommonName("王五");
        contactInfo.setCommonMobile("13700137000");
        contactInfo.setContactRelSec(Relation.USER_RELATION_FRIEND);

        // 执行转换
        ContactInfoBO result = creditApplyMapping.convertContactInfoBO(contactInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals("李四", result.getCloseName());
        assertEquals("13900139000", result.getCloseMobile());
        assertEquals(Relation.USER_RELATION_PARENT.name(), result.getContactRelFst());
        assertEquals("王五", result.getCommonName());
        assertEquals("13700137000", result.getCommonMobile());
        assertEquals(Relation.USER_RELATION_FRIEND.name(), result.getContactRelSec());
    }

    /**
     * 测试LBS对象转换
     */
    @Test
    public void testConvertLBSInfoBO() {
        // 准备测试数据
        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setProvince("北京市");
        lbsInfo.setCity("北京市");
        lbsInfo.setMeridian("116.40");
        lbsInfo.setParallel("39.90");

        // 执行转换
        LBSInfoBO result = creditApplyMapping.convertLBSInfoBO(lbsInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals("北京市", result.getProvince());
        assertEquals("北京市", result.getCity());
    }

    /**
     * 测试设备对象转换
     */
    @Test
    public void testConvertDeviceInfoBO() {
        // 准备测试数据
        DeviceInfo deviceInfo = new DeviceInfo();
        deviceInfo.setDeviceId("DEVICE123");
        deviceInfo.setClientIp("192.168.1.1");

        // 执行转换
        DeviceInfoBO result = creditApplyMapping.convertDeviceInfoBO(deviceInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals("DEVICE123", result.getDeviceId());
        assertEquals("192.168.1.1", result.getClientIp());
    }

    /**
     * 测试进件对象转换为ApplyInfoBO
     */
    @Test
    public void testConvertApplyInfoBO() {
        // 准备测试数据
        CreditApplyBO creditApplyBO = createFullCreditApplyBO();

        // 执行转换
        ApplyInfoBO result = creditApplyMapping.convertApplyInfoBO(creditApplyBO);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getUserBaseInfoBO());
        assertNotNull(result.getIdentificationInfoBO());
        assertNotNull(result.getContactInfoBO());
        assertNotNull(result.getLbsInfoBO());
        assertNotNull(result.getDeviceInfoBO());
    }

    /**
     * 测试进件请求对象转换为ApplyReq
     */
    @Test
    public void testToCreditApplyReq() {
        // 准备测试数据
        CreditApplyBO creditApplyBO = createFullCreditApplyBO();

        // 执行转换
        ApplyReq result = creditApplyMapping.toCreditApplyReq(creditApplyBO);

        // 验证结果
        assertNotNull(result);
        assertEquals(TEST_CHANNEL, result.getApplyChannel());
        assertEquals(TEST_CHANNEL, result.getApiChannel());
        assertEquals("api", result.getAppName());
        assertNotNull(result.getApplyInfoBO());
    }

    /**
     * 测试进件提交响应对象转换
     */
    @Test
    public void testConvertCreditApplySubmitBO() {
        // 准备测试数据
        ApplyResp applyResp = new ApplyResp();
        applyResp.setLawId("LAW123");

        // 执行转换
        CreditApplySubmitBO result = creditApplyMapping.convertCreditApplySubmitBO(applyResp);

        // 验证结果
        assertNotNull(result);
        assertEquals("LAW123", result.getLawId());
    }

    /**
     * 测试进件审核响应对象转换
     */
    @Test
    public void testConvertCreditApplyAuditBO() {
        // 准备测试数据
        ApplySubmitRecordResp applySubmitRecord = new ApplySubmitRecordResp();
        applySubmitRecord.setLawId("LAW123");

        // 执行转换
        CreditApplyAuditBO result = creditApplyMapping.convertCreditApplyAuditBO(applySubmitRecord);

        // 验证结果
        assertNotNull(result);
    }

    /**
     * 测试进件申请信息转化为用户补充信息
     */
    @Test
    public void testConvertCustomerReq() {
        // 准备测试数据
        CreditApplyBO creditApplyBO = createFullCreditApplyBO();
        ImageDataBO imageDataBO = new ImageDataBO();
        ImageInfo idCardFront = new ImageInfo();
        idCardFront.setBucketName("bucket1");
        idCardFront.setFileName("/path/front.jpg");
        imageDataBO.setIdCardFront(idCardFront);

        ImageInfo idCardBack = new ImageInfo();
        idCardBack.setBucketName("bucket1");
        idCardBack.setFileName("/path/back.jpg");
        imageDataBO.setIdCardBack(idCardBack);

        String supplier = "SUPPLIER_A";

        // 执行转换
        CustomerReq result = creditApplyMapping.convertCustomerReq(creditApplyBO, imageDataBO, supplier);

        // 验证结果
        assertNotNull(result);
        assertEquals(TEST_UID, result.getUid());
        assertEquals(TEST_CHANNEL, result.getChannel());
        assertEquals(SceneEnum.CHANNEL_SUPPLEMENT.name(), result.getScene());
        assertEquals(TEST_NAME, result.getName());
        assertEquals(supplier, result.getSupplier());
    }

    /**
     * 测试进件申请信息转化为用户补充信息 - CustomerSupplementReq
     */
    @Test
    public void testConvertCustomerSupplementReq() {
        // 准备测试数据
        CreditApplyBO creditApplyBO = createFullCreditApplyBO();
        ImageDataBO imageDataBO = new ImageDataBO();
        String supplier = "SUPPLIER_A";

        // 执行转换
        CustomerSupplementReq result = creditApplyMapping.convertCustomerSupplementReq(creditApplyBO, imageDataBO, supplier);

        // 验证结果
        assertNotNull(result);
        assertEquals(TEST_UID, result.getUid());
        assertEquals(TEST_CHANNEL, result.getChannel());
        assertEquals(SceneEnum.COMMON_SUPPLEMENT.name(), result.getScene());
    }

    /**
     * 测试api影像信息列表转换为AC影像信息列表
     */
    @Test
    public void testConvertImgStoreInfoBoList() {
        // 准备测试数据
        ImageInfo imageInfo = new ImageInfo();
        imageInfo.setBucketName("bucket1");
        imageInfo.setFileName("/path/to/file.jpg");

        // 执行转换
        List<ImgStoreInfoBo> result = creditApplyMapping.convertImgStoreInfoBoList(imageInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("bucket1", result.get(0).getBucketName());
    }

    /**
     * 测试api影像信息转换为AC影像信息
     */
    @Test
    public void testConvertImgStoreInfoBo() {
        // 准备测试数据
        ImageInfo imageInfo = new ImageInfo();
        imageInfo.setBucketName("bucket1");
        imageInfo.setFileName("/path/to/file.jpg");

        // 执行转换
        ImgStoreInfoBo result = creditApplyMapping.convertImgStoreInfoBo(imageInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals("bucket1", result.getBucketName());
        assertEquals("/path/to", result.getFilePath());
        assertEquals("file.jpg", result.getFileName());
    }

    /**
     * 测试api影像信息转换为AC影像信息 - 文件名无路径
     */
    @Test
    public void testConvertImgStoreInfoBo_FileNameWithoutPath() {
        // 准备测试数据
        ImageInfo imageInfo = new ImageInfo();
        imageInfo.setBucketName("bucket1");
        imageInfo.setFileName("file.jpg");

        // 执行转换
        ImgStoreInfoBo result = creditApplyMapping.convertImgStoreInfoBo(imageInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals("bucket1", result.getBucketName());
        assertNull(result.getFilePath());
        assertEquals("file.jpg", result.getFileName());
    }

    /**
     * 测试api影像信息转换为ImageInfoBO
     */
    @Test
    public void testConvertImageInfoBO() {
        // 准备测试数据
        ImageInfo imageInfo = new ImageInfo();
        imageInfo.setBucketName("bucket1");
        imageInfo.setFileName("/path/to/file.jpg");

        // 执行转换
        ImageInfoBO result = creditApplyMapping.convertImageInfoBO(imageInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals("/path/to", result.getFilePath());
        assertEquals("file.jpg", result.getFileName());
    }

    /**
     * 测试联系人信息转换为AC联系人信息
     */
    @Test
    public void testContactToCustomerContactDto() {
        // 准备测试数据
        ContactInfo contactInfo = new ContactInfo();
        contactInfo.setCloseName("李四");
        contactInfo.setCloseMobile("13900139000");
        contactInfo.setContactRelFst(Relation.USER_RELATION_PARENT);
        contactInfo.setCommonName("王五");
        contactInfo.setCommonMobile("13700137000");
        contactInfo.setContactRelSec(Relation.USER_RELATION_FRIEND);

        // 执行转换
        List<CustomerContactDto> result = creditApplyMapping.contactToCustomerContactDto(TEST_UID, TEST_CHANNEL, contactInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());

        // 验证亲密联系人
        CustomerContactDto closeContact = result.get(0);
        assertEquals(TEST_UID, closeContact.getUid());
        assertEquals(TEST_CHANNEL, closeContact.getChannel());
        assertEquals("亲密联系人", closeContact.getContactType());
        assertEquals("李四", closeContact.getContactName());
        assertEquals("13900139000", closeContact.getContactMobile());
        assertEquals(Relation.USER_RELATION_PARENT.getDesc(), closeContact.getContactRelation());

        // 验证一般联系人
        CustomerContactDto commonContact = result.get(1);
        assertEquals(TEST_UID, commonContact.getUid());
        assertEquals(TEST_CHANNEL, commonContact.getChannel());
        assertEquals("一般联系人", commonContact.getContactType());
        assertEquals("王五", commonContact.getContactName());
        assertEquals("13700137000", commonContact.getContactMobile());
        assertEquals(Relation.USER_RELATION_FRIEND.getDesc(), commonContact.getContactRelation());
    }

    /**
     * 测试联系人信息转换为AC联系人信息 - null场景
     */
    @Test
    public void testContactToCustomerContactDto_Null() {
        // 执行转换
        List<CustomerContactDto> result = creditApplyMapping.contactToCustomerContactDto(TEST_UID, TEST_CHANNEL, null);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试联系人信息转换为AC联系人信息 - 信息不完整场景
     */
    @Test
    public void testContactToCustomerContactDto_Incomplete() {
        // 准备测试数据 - 缺少部分信息
        ContactInfo contactInfo = new ContactInfo();
        contactInfo.setCloseName("李四");
        contactInfo.setCloseMobile("13900139000");
        // 缺少contactRelFst和contactRelSec

        // 执行转换
        List<CustomerContactDto> result = creditApplyMapping.contactToCustomerContactDto(TEST_UID, TEST_CHANNEL, contactInfo);

        // 验证结果 - 信息不完整时应该返回空列表
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试AC用户授信审核状态转换
     */
    @Test
    public void testConvertAuditStatusBO() {
        // 准备测试数据
        AuditStatusResp auditStatusResp = new AuditStatusResp();
        auditStatusResp.setAuditStatus("LAW123");

        // 执行转换
        AuditStatusBO result = creditApplyMapping.convertAuditStatusBO(auditStatusResp);

        // 验证结果
        assertNotNull(result);
        assertEquals("LAW123", result.getAuditStatus());
    }

    /**
     * 测试AC用户授信审核状态转换 - null场景
     */
    @Test
    public void testConvertAuditStatusBO_Null() {
        // 执行转换
        AuditStatusBO result = creditApplyMapping.convertAuditStatusBO(null);

        // 验证结果
        assertNull(result);
    }

    /**
     * 辅助方法：创建完整的CreditApplyBO对象
     */
    private CreditApplyBO createFullCreditApplyBO() {
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setChannel(TEST_CHANNEL);
        creditApplyBO.setApplySerial(TEST_APPLY_SERIAL);
        creditApplyBO.setUid(TEST_UID);
        creditApplyBO.setCuid(TEST_CUID);
        creditApplyBO.setLawId("LAW123");

        // 用户基本信息
        UserBaseInfo userBaseInfo = new UserBaseInfo();
        userBaseInfo.setName(TEST_NAME);
        userBaseInfo.setMobile(TEST_MOBILE);
        userBaseInfo.setIdentificationNo(TEST_ID_NO);
        userBaseInfo.setWorkType(WorkType.WORK01);
        userBaseInfo.setResidenceType(ResidenceType.OWNED);
        userBaseInfo.setMonthlyIncome(MonthlyIncomeLever.MONTH_LEVEL_1);
        userBaseInfo.setGender(Gender.MALE);
        userBaseInfo.setEducation(Education.PRIMARY_SCHOOL);
        userBaseInfo.setMarriage(Marriage.MARRIAGE);
        userBaseInfo.setCompanyName("测试公司");
        userBaseInfo.setEmail("test@example.com");
        userBaseInfo.setResidenceAddress("北京市朝阳区居住地址");
        creditApplyBO.setUserBaseInfo(userBaseInfo);

        // 身份证信息
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setName(TEST_NAME);
        identificationInfo.setIdentificationNo(TEST_ID_NO);
        identificationInfo.setIdentificationAddress("北京市朝阳区");
        identificationInfo.setNation("汉族");
        identificationInfo.setIssueGroup("朝阳分局");
        identificationInfo.setValidDate("20200101-20300101");
        creditApplyBO.setIdentificationInfo(identificationInfo);

        // 联系人信息
        ContactInfo contactInfo = new ContactInfo();
        contactInfo.setCloseName("李四");
        contactInfo.setCloseMobile("13900139000");
        contactInfo.setContactRelFst(Relation.USER_RELATION_PARENT);
        contactInfo.setCommonName("王五");
        contactInfo.setCommonMobile("13700137000");
        contactInfo.setContactRelSec(Relation.USER_RELATION_FRIEND);
        creditApplyBO.setContactInfo(contactInfo);

        // LBS信息
        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setProvince("北京市");
        lbsInfo.setCity("北京市");
        lbsInfo.setCountryTown("朝阳区");
        lbsInfo.setDetailAddress("北京市朝阳区xx路xx号");
        lbsInfo.setMeridian("116.40");
        lbsInfo.setParallel("39.90");
        creditApplyBO.setLbsInfo(lbsInfo);

        // 设备信息
        DeviceInfo deviceInfo = new DeviceInfo();
        deviceInfo.setDeviceId("DEVICE123");
        deviceInfo.setClientIp("192.168.1.1");
        creditApplyBO.setDeviceInfo(deviceInfo);

        return creditApplyBO;
    }
}
