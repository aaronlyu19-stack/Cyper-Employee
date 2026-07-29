package cn.caijiajia.channelcore.components.service.file;

import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.domain.file.SubHBBuyBackFile;
import cn.caijiajia.channelcore.repository.entity.ReconFileConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SubHBBuyBackFileHandleServiceImpl#processData 方法的单元测试
 */
class SubHBBuyBackFileHandleServiceImplTest {

    @InjectMocks
    private SubHBBuyBackFileHandleServiceImpl fileHandleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * TC001: 正常输入11个字段，验证对象正确填充并添加到 dataInfos
     */
    @Test
    void processData_NormalInput_SuccessfullyAdded() {
        // 准备数据
        List<String> lineList = Arrays.asList(
                "loanNo123", "subOrderNo456", "stage1", "2023-01-01",
                "1000", "500", "300", "200", "bankA", "assetId789", "subAssetId101"
        );
        ReconFileConfig config = new ReconFileConfig();
        List<FileInfo> dataInfos = new ArrayList<>();

        // 执行方法
        fileHandleService.processData(lineList, config, dataInfos);

        // 验证结果
        assertEquals(1, dataInfos.size());
        SubHBBuyBackFile result = (SubHBBuyBackFile) dataInfos.get(0);
        assertEquals("loanNo123", result.getLoanNo());
        assertEquals("subOrderNo456", result.getSubOrderNo());
        assertEquals("stage1", result.getMarginStage());
        assertEquals("2023-01-01", result.getRepayDate());
        assertEquals("1000", result.getMarginAmount());
        assertEquals("500", result.getMarginPrincipal());
        assertEquals("300", result.getMarginInterest());
        assertEquals("200", result.getMarginPen());
        assertEquals("bankA", result.getAssetBank());
        assertEquals("assetId789", result.getAssetId());
        assertEquals("subAssetId101", result.getSubAssetId());
    }

    /**
     * TC002: 输入字段不足，应抛出 IndexOutOfBoundsException
     */
    @Test
    void processData_InsufficientFields_ThrowsIndexOutOfBoundsException() {
        List<String> lineList = Arrays.asList("loanNo123", "subOrderNo456");
        ReconFileConfig config = new ReconFileConfig();
        List<FileInfo> dataInfos = new ArrayList<>();

        assertThrows(IndexOutOfBoundsException.class, () -> {
            fileHandleService.processData(lineList, config, dataInfos);
        });
    }

    /**
     * TC003: 输入字段为 null，验证字段赋值为 null
     */
    @Test
    void processData_NullFields_AssignsNull() {
        List<String> lineList = Arrays.asList(
                null, null, null, null, null, null, null, null, null, null, null
        );
        ReconFileConfig config = new ReconFileConfig();
        List<FileInfo> dataInfos = new ArrayList<>();

        fileHandleService.processData(lineList, config, dataInfos);

        assertEquals(1, dataInfos.size());
        SubHBBuyBackFile result = (SubHBBuyBackFile) dataInfos.get(0);
        assertNull(result.getLoanNo());
        assertNull(result.getSubOrderNo());
        assertNull(result.getMarginStage());
        assertNull(result.getRepayDate());
        assertNull(result.getMarginAmount());
        assertNull(result.getMarginPrincipal());
        assertNull(result.getMarginInterest());
        assertNull(result.getMarginPen());
        assertNull(result.getAssetBank());
        assertNull(result.getAssetId());
        assertNull(result.getSubAssetId());
    }

    /**
     * TC004: dataInfos 为 null，应抛出 NullPointerException
     */
    @Test
    void processData_DataInfosIsNull_ThrowsNullPointerException() {
        List<String> lineList = Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k");
        ReconFileConfig config = new ReconFileConfig();
        List<FileInfo> dataInfos = null;

        assertThrows(NullPointerException.class, () -> {
            fileHandleService.processData(lineList, config, dataInfos);
        });
    }
}
