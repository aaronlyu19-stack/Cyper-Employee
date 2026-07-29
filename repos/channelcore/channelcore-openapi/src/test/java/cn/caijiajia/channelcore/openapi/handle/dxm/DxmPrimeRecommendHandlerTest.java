package cn.caijiajia.channelcore.openapi.handle.dxm;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRightRecommendRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRightRecommendResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * DxmPrimeRecommendHandler 单元测试类
 */
class DxmPrimeRecommendHandlerTest {

    private DxmPrimeRecommendHandler handler;

    @BeforeEach
    void setUp() {
        handler = new DxmPrimeRecommendHandler();
    }

    /**
     * 测试用例：applyNo 为非空字符串，期望 recommendPrime 为 "1"
     */
    @Test
    void testHandle_WithNotBlankApplyNo() throws Exception {
        // Arrange
        DxmRightRecommendRequest request = new DxmRightRecommendRequest();
        request.setApplyNo("AP123456");

        // Act
        DxmRightRecommendResponse response = handler.handle(request);

        // Assert
        assertEquals("1", response.getRecommendPrime());
    }

    /**
     * 测试用例：applyNo 为 null，期望 recommendPrime 为 "0"
     */
    @Test
    void testHandle_WithNullApplyNo() throws Exception {
        // Arrange
        DxmRightRecommendRequest request = new DxmRightRecommendRequest();
        request.setApplyNo(null);

        // Act
        DxmRightRecommendResponse response = handler.handle(request);

        // Assert
        assertEquals("0", response.getRecommendPrime());
    }

    /**
     * 测试用例：applyNo 为空字符串，期望 recommendPrime 为 "0"
     */
    @Test
    void testHandle_WithEmptyApplyNo() throws Exception {
        // Arrange
        DxmRightRecommendRequest request = new DxmRightRecommendRequest();
        request.setApplyNo("");

        // Act
        DxmRightRecommendResponse response = handler.handle(request);

        // Assert
        assertEquals("0", response.getRecommendPrime());
    }

    /**
     * 测试用例：applyNo 为纯空格字符串，期望 recommendPrime 为 "0"
     */
    @Test
    void testHandle_WithBlankApplyNo() throws Exception {
        // Arrange
        DxmRightRecommendRequest request = new DxmRightRecommendRequest();
        request.setApplyNo("   ");

        // Act
        DxmRightRecommendResponse response = handler.handle(request);

        // Assert
        assertEquals("0", response.getRecommendPrime());
    }
}