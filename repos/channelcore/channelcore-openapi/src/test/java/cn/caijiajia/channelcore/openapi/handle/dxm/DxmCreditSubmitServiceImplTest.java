package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmCreditSubmitServiceImpl;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * DxmCreditSubmitServiceImpl 单元测试类
 */
public class DxmCreditSubmitServiceImplTest {

    @InjectMocks
    private DxmCreditSubmitServiceImpl dxmCreditSubmitService;

    @Mock
    private CreditCoreService creditCoreService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试正常流程：传入有效的图片信息，验证是否正确调用OCR处理并返回结果
     */
    @Test
    public void testHandleOcrIdentificationInfo_Success() throws Exception {
        // 准备测试数据
        CreditApplyRequest applyRequest = new CreditApplyRequest();
        applyRequest.setCuid("testCuid");
        applyRequest.setApplyNo("testApplyNo");
        applyRequest.setUid("testUid");

        ImageInfoReq idCardFrontImg = new ImageInfoReq();
        idCardFrontImg.setImgBase64("frontBase64Data");

        ImageInfoReq idCardBackImg = new ImageInfoReq();
        idCardBackImg.setImgBase64("backBase64Data");

        // 模拟creditCoreService的行为
        doNothing().when(creditCoreService).handleOcrIdentificationInfo(any());

        // 使用反射调用私有方法
        Method method = DxmCreditSubmitServiceImpl.class.getDeclaredMethod("handleOcrIdentificationInfo",
                CreditApplyRequest.class, ImageInfoReq.class, ImageInfoReq.class);
        method.setAccessible(true);

        IdentificationInfo result = (IdentificationInfo) method.invoke(dxmCreditSubmitService,
                applyRequest, idCardFrontImg, idCardBackImg);

        // 验证结果
        assertNotNull(result);
        verify(creditCoreService, times(1)).handleOcrIdentificationInfo(any());
    }

    /**
     * 测试异常流程：模拟handleOcrIdentificationInfo抛出异常，验证是否捕获并抛出ServiceException
     */
    @Test
    public void testHandleOcrIdentificationInfo_Exception() throws Exception {
        // 准备测试数据
        CreditApplyRequest applyRequest = new CreditApplyRequest();
        applyRequest.setCuid("testCuid");
        applyRequest.setApplyNo("testApplyNo");
        applyRequest.setUid("testUid");

        ImageInfoReq idCardFrontImg = new ImageInfoReq();
        idCardFrontImg.setImgBase64("frontBase64Data");

        ImageInfoReq idCardBackImg = new ImageInfoReq();
        idCardBackImg.setImgBase64("backBase64Data");

        // 模拟creditCoreService抛出异常
        doThrow(new RuntimeException("OCR处理异常")).when(creditCoreService).handleOcrIdentificationInfo(any());

        // 使用反射调用私有方法
        Method method = DxmCreditSubmitServiceImpl.class.getDeclaredMethod("handleOcrIdentificationInfo",
                CreditApplyRequest.class, ImageInfoReq.class, ImageInfoReq.class);
        method.setAccessible(true);

        try {
            method.invoke(dxmCreditSubmitService, applyRequest, idCardFrontImg, idCardBackImg);
            fail("应该抛出 ServiceException");
        } catch (Exception e) {
            assertTrue(e.getCause() instanceof ServiceException);
            ServiceException serviceException = (ServiceException) e.getCause();
        }
    }

    /**
     * 测试空值处理：传入空的base64数据，验证是否返回null
     */
    @Test
    public void testHandleOcrIdentificationInfo_EmptyBase64() throws Exception {
        // 准备测试数据
        CreditApplyRequest applyRequest = new CreditApplyRequest();
        applyRequest.setCuid("testCuid");
        applyRequest.setApplyNo("testApplyNo");
        applyRequest.setUid("testUid");

        ImageInfoReq idCardFrontImg = new ImageInfoReq();
        idCardFrontImg.setImgBase64(""); // 空的base64数据

        ImageInfoReq idCardBackImg = new ImageInfoReq();
        idCardBackImg.setImgBase64("backBase64Data");

        // 使用反射调用私有方法
        Method method = DxmCreditSubmitServiceImpl.class.getDeclaredMethod("handleOcrIdentificationInfo",
                CreditApplyRequest.class, ImageInfoReq.class, ImageInfoReq.class);
        method.setAccessible(true);

        IdentificationInfo result = (IdentificationInfo) method.invoke(dxmCreditSubmitService,
                applyRequest, idCardFrontImg, idCardBackImg);

        // 验证结果
        assertNull(result);
    }
}
