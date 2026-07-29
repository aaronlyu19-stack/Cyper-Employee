package cn.caijiajia.channelcoreapi.service.imagedata;

import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.credit.ImageDownloadType;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageScene;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import cn.caijiajia.channelcoreapi.domain.credit.FaceInfo;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.imagedata.IImageDataDelegator;
import cn.caijiajia.channelcoreapi.integration.oss.OssDelegator;
import cn.caijiajia.channelcoreapi.repository.FileRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.FileRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * ImageDataService单元测试类
 */
@ExtendWith(MockitoExtension.class)
class ImageDataServiceTest {

    @Spy
    @InjectMocks
    private ImageDataService imageDataService;

    private FileRecordRepository fileRecordRepository;

    private DelegatorFactory delegatorFactory;

    private IImageDataDelegator imageDataDelegator;

    @Mock
    private OssDelegator ossDelegator;
    @Mock
    private ChannelConfigService channelConfigService;

    @BeforeEach
    void setUp() {
        // 创建 mock 对象
        fileRecordRepository = mock(FileRecordRepository.class);
        delegatorFactory = mock(DelegatorFactory.class);
        imageDataDelegator = mock(IImageDataDelegator.class);

        // 使用 ReflectionTestUtils 注入私有字段
        ReflectionTestUtils.setField(imageDataService, "fileRecordRepository", fileRecordRepository);
        ReflectionTestUtils.setField(imageDataService, "delegatorFactory", delegatorFactory);

    }

    /**
     * 测试用例：存在人脸照片记录的情况
     * 预期：调用saveFaceImg方法
     */
    @Test
    void testUploadFaceImage_withFacePhotoRecord() {
        // 准备测试数据
        String channel = "testChannel";
        String requestSerial = "testSerial";
        String uid = "testUid";
        ImageScene imageScene = ImageScene.APPLY;

        // 构造包含人脸照片的文件记录列表
        List<FileRecord> fileRecordList = new ArrayList<>();
        FileRecord faceRecord = new FileRecord();
        faceRecord.setFileType(ImageType.FACE_PHOTO);
        fileRecordList.add(faceRecord);

        // 设置mock行为
        when(fileRecordRepository.findByChannelAndRequestSerial(channel, requestSerial)).thenReturn(fileRecordList);
        // 设置 getDelegator 返回 mock 对象
        when(delegatorFactory.getDelegator(IImageDataDelegator.class)).thenReturn(imageDataDelegator);

        // 执行测试
        imageDataService.uploadFaceImage(channel, requestSerial, uid, imageScene);

        // 验证交互
        verify(imageDataDelegator, times(1)).saveFaceImg(eq(channel), eq(uid), eq(imageScene), eq(requestSerial), any(ImageDataBO.class));
    }

    /**
     * 测试用例：不存在人脸照片记录的情况
     * 预期：不调用saveFaceImg方法
     */
    @Test
    void testUploadFaceImage_withoutFacePhotoRecord() {
        // 准备测试数据
        String channel = "testChannel";
        String requestSerial = "testSerial";
        String uid = "testUid";
        ImageScene imageScene = ImageScene.LOAN_SUPPLEMENT;

        // 构造不包含人脸照片的文件记录列表
        List<FileRecord> fileRecordList = new ArrayList<>();
        FileRecord idCardFrontRecord = new FileRecord();
        idCardFrontRecord.setFileType(ImageType.IDCARD_FRONT);
        fileRecordList.add(idCardFrontRecord);

        // 设置mock行为
        when(fileRecordRepository.findByChannelAndRequestSerial(channel, requestSerial)).thenReturn(fileRecordList);

        // 执行测试
        imageDataService.uploadFaceImage(channel, requestSerial, uid, imageScene);

        // 验证交互
        verify(imageDataDelegator, never()).saveFaceImg(anyString(), anyString(), any(ImageScene.class), anyString(), any(ImageDataBO.class));
    }

    /**
     * TC01: imageDownloadType != BASE64，不执行任何操作
     */
    @Test
    void testSaveCreditImageByBase64_notBase64() {
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        LendConfig lendConfig = new LendConfig();
        lendConfig.setImageDownloadType(ImageDownloadType.FILE_URL.name());

        imageDataService.saveCreditImageByBase64(lendSubmitBO, lendConfig);

        // 验证没有调用 saveFileRecord
        verify(imageDataService, never()).saveFileRecord(any(), any(), any(), any(), any(), any(), any(), any());
    }

    /**
     * TC02: imageDownloadType == BASE64，但 identificationInfo 为 null
     */
    @Test
    void testSaveCreditImageByBase64_identificationInfoIsNull() {
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        LendConfig lendConfig = new LendConfig();
        lendConfig.setImageDownloadType(ImageDownloadType.BASE64.name());

        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setSupplier("testSupplier");
        when(channelConfigService.getCreditConfig(any())).thenReturn(creditConfig);

        imageDataService.saveCreditImageByBase64(lendSubmitBO, lendConfig);

        // 验证没有调用 saveFileRecord
        verify(imageDataService, never()).saveFileRecord(any(), any(), any(), any(), any(), any(), any(), any());
    }

    /**
     * TC03: imageDownloadType == BASE64，identificationInfo 存在，idCardFrontBase64 为空
     */
    @Test
    void testSaveCreditImageByBase64_idCardFrontBase64IsNull() {
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        IdentificationInfo identificationInfo = new IdentificationInfo();
        // 空值
        identificationInfo.setIdCardFrontBase64(null);
        lendSubmitBO.setIdentificationInfo(identificationInfo);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setImageDownloadType(ImageDownloadType.BASE64.name());

        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setSupplier("testSupplier");
        when(channelConfigService.getCreditConfig(any())).thenReturn(creditConfig);

        imageDataService.saveCreditImageByBase64(lendSubmitBO, lendConfig);

        // 验证没有调用 saveFileRecord
        verify(imageDataService, never()).saveFileRecord(any(), any(), any(), any(), any(), any(), any(), any());
    }

    /**
     * TC04: imageDownloadType == BASE64，identificationInfo 存在，idCardFrontBase64 有效
     */
    @Test
    void testSaveCreditImageByBase64_idCardFrontBase64Valid() {
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdCardFrontBase64("validBase64");
        lendSubmitBO.setIdentificationInfo(identificationInfo);
        lendSubmitBO.setChannel("testChannel");
        lendSubmitBO.setChannelLendSerial("testSerial");
        lendSubmitBO.setCuid("testCuid");
        lendSubmitBO.setUid("testUid");

        LendConfig lendConfig = new LendConfig();
        lendConfig.setImageDownloadType(ImageDownloadType.BASE64.name());

        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setSupplier("testSupplier");
        when(channelConfigService.getCreditConfig(any())).thenReturn(creditConfig);

        // 设置 getDelegator 返回 mock 对象
        when(delegatorFactory.getDelegator(IImageDataDelegator.class)).thenReturn(imageDataDelegator);

        imageDataService.saveCreditImageByBase64(lendSubmitBO, lendConfig);

        // 验证调用了一次 saveFileRecord
        verify(imageDataService, times(1))
                .saveFileRecord("testChannel", "testSerial", "testCuid", "testUid",
                        "testSupplier", ImageScene.LOAN_SUPPLEMENT, ImageType.IDCARD_FRONT, "validBase64");
        verify(imageDataDelegator, times(1)).checkPhotoValid(anyString());
        verify(ossDelegator, times(1)).uploadFile(eq((String) null), anyString(), anyString(), anyString());
        verify(fileRecordRepository, times(1)).save(any(FileRecord.class));

        // 验证字段被清空
        assert identificationInfo.getIdCardFrontBase64() == null;
    }

    /**
     * TC05: imageDownloadType == BASE64，identificationInfo 存在，idCardBackBase64 有效
     */
    @Test
    void testSaveCreditImageByBase64_idCardBackBase64Valid() {
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdCardBackBase64("validBase64");
        lendSubmitBO.setIdentificationInfo(identificationInfo);
        lendSubmitBO.setChannel("testChannel");
        lendSubmitBO.setChannelLendSerial("testSerial");
        lendSubmitBO.setCuid("testCuid");
        lendSubmitBO.setUid("testUid");

        LendConfig lendConfig = new LendConfig();
        lendConfig.setImageDownloadType(ImageDownloadType.BASE64.name());

        when(delegatorFactory.getDelegator(IImageDataDelegator.class)).thenReturn(imageDataDelegator);

        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setSupplier("testSupplier");
        when(channelConfigService.getCreditConfig(any())).thenReturn(creditConfig);

        imageDataService.saveCreditImageByBase64(lendSubmitBO, lendConfig);

        // 验证调用了一次 saveFileRecord
        verify(imageDataService, times(1))
                .saveFileRecord("testChannel", "testSerial", "testCuid", "testUid",
                        "testSupplier", ImageScene.LOAN_SUPPLEMENT, ImageType.IDCARD_BACK, "validBase64");
        verify(imageDataDelegator, times(1)).checkPhotoValid(anyString());
        verify(ossDelegator, times(1)).uploadFile(eq((String) null), anyString(), anyString(), anyString());
        verify(fileRecordRepository, times(1)).save(any(FileRecord.class));

        // 验证字段被清空
        assert identificationInfo.getIdCardBackBase64() == null;
    }

    /**
     * TC06: imageDownloadType == BASE64，faceInfo 存在，facePhotoBase64 有效
     */
    @Test
    void testSaveCreditImageByBase64_facePhotoBase64Valid() {
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        FaceInfo faceInfo = new FaceInfo();
        faceInfo.setFacePhotoBase64("validFaceBase64");
        lendSubmitBO.setFaceInfo(faceInfo);
        lendSubmitBO.setChannel("testChannel");
        lendSubmitBO.setChannelLendSerial("testSerial");
        lendSubmitBO.setCuid("testCuid");
        lendSubmitBO.setUid("testUid");

        LendConfig lendConfig = new LendConfig();
        lendConfig.setImageDownloadType(ImageDownloadType.BASE64.name());
        when(delegatorFactory.getDelegator(IImageDataDelegator.class)).thenReturn(imageDataDelegator);

        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setSupplier("testSupplier");
        when(channelConfigService.getCreditConfig(any())).thenReturn(creditConfig);

        imageDataService.saveCreditImageByBase64(lendSubmitBO, lendConfig);

        // 验证调用了一次 saveFileRecord
        verify(imageDataService, times(1))
                .saveFileRecord("testChannel", "testSerial", "testCuid", "testUid",
                        "testSupplier", ImageScene.LOAN_SUPPLEMENT, ImageType.FACE_PHOTO, "validFaceBase64");

        verify(imageDataDelegator, times(1)).checkPhotoValid(anyString());
        verify(ossDelegator, times(1)).uploadFile(eq((String) null), anyString(), anyString(), anyString());
        verify(fileRecordRepository, times(1)).save(any(FileRecord.class));

        // 验证字段被清空
        assert faceInfo.getFacePhotoBase64() == null;
    }

    /**
     * TC07: imageDownloadType == BASE64，所有图片字段都存在
     */
    @Test
    void testSaveCreditImageByBase64_allFieldsValid() {
        LendSubmitBO lendSubmitBO = new LendSubmitBO();

        // 设置 identificationInfo
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdCardFrontBase64("frontBase64");
        identificationInfo.setIdCardBackBase64("backBase64");
        lendSubmitBO.setIdentificationInfo(identificationInfo);

        // 设置 faceInfo
        FaceInfo faceInfo = new FaceInfo();
        faceInfo.setFacePhotoBase64("faceBase64");
        lendSubmitBO.setFaceInfo(faceInfo);

        // 设置基本信息
        lendSubmitBO.setChannel("testChannel");
        lendSubmitBO.setChannelLendSerial("testSerial");
        lendSubmitBO.setCuid("testCuid");
        lendSubmitBO.setUid("testUid");

        LendConfig lendConfig = new LendConfig();
        lendConfig.setImageDownloadType(ImageDownloadType.BASE64.name());

        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setSupplier("testSupplier");
        when(channelConfigService.getCreditConfig(any())).thenReturn(creditConfig);

        when(delegatorFactory.getDelegator(IImageDataDelegator.class)).thenReturn(imageDataDelegator);

        imageDataService.saveCreditImageByBase64(lendSubmitBO, lendConfig);

        // 验证调用了三次 saveFileRecord
        verify(imageDataService, times(1))
                .saveFileRecord("testChannel", "testSerial", "testCuid", "testUid",
                        "testSupplier", ImageScene.LOAN_SUPPLEMENT, ImageType.IDCARD_FRONT, "frontBase64");

        verify(imageDataService, times(1))
                .saveFileRecord("testChannel", "testSerial", "testCuid", "testUid",
                        "testSupplier", ImageScene.LOAN_SUPPLEMENT, ImageType.IDCARD_BACK, "backBase64");

        verify(imageDataService, times(1))
                .saveFileRecord("testChannel", "testSerial", "testCuid", "testUid",
                        "testSupplier", ImageScene.LOAN_SUPPLEMENT, ImageType.FACE_PHOTO, "faceBase64");


        verify(imageDataDelegator, times(3)).checkPhotoValid(anyString());
        verify(ossDelegator, times(3)).uploadFile(eq((String) null), anyString(), anyString(), anyString());
        verify(fileRecordRepository, times(3)).save(any(FileRecord.class));

        // 验证字段被清空
        assert identificationInfo.getIdCardFrontBase64() == null;
        assert identificationInfo.getIdCardBackBase64() == null;
        assert faceInfo.getFacePhotoBase64() == null;
    }
}
