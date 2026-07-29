package cn.caijiajia.channelcore.components.service.file;

import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.domain.file.HBBuyBackFile;
import cn.caijiajia.channelcore.repository.entity.ReconFileConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * HBBuyBackFileHandleServiceImpl#processData 方法的单元测试
 */
@ExtendWith(MockitoExtension.class)
public class HBBuyBackFileHandleServiceImplTest {

    @InjectMocks
    private HBBuyBackFileHandleServiceImpl hbBuyBackFileHandleService;

    private List<String> lineList;
    private ReconFileConfig reconFileConfig;
    private List<FileInfo> dataInfos;

    @BeforeEach
    public void setUp() {
        // 初始化测试数据
        lineList = Arrays.asList(
                "LN123456",       // loanNo
                "1",              // marginStage
                "2025-04-05",     // repayDate
                "10000",          // marginAmount
                "8000",           // marginPrincipal
                "1500",           // marginInterest
                "500",            // marginPen
                "ICBC",           // assetBank
                "AS987654"        // assetId
        );
        reconFileConfig = new ReconFileConfig(); // 未使用，可传空
        dataInfos = new ArrayList<>();
    }

    /**
     * 测试正常情况：lineList 包含9个字段，dataInfos 正常
     */
    @Test
    public void testProcessData_NormalCase() {
        hbBuyBackFileHandleService.processData(lineList, reconFileConfig, dataInfos);

        assertEquals(1, dataInfos.size());
        FileInfo fileInfo = dataInfos.get(0);
        assertInstanceOf(HBBuyBackFile.class, fileInfo);

        HBBuyBackFile hbFile = (HBBuyBackFile) fileInfo;
        assertEquals("LN123456", hbFile.getLoanNo());
        assertEquals("1", hbFile.getMarginStage());
        assertEquals("2025-04-05", hbFile.getRepayDate());
        assertEquals("10000", hbFile.getMarginAmount());
        assertEquals("8000", hbFile.getMarginPrincipal());
        assertEquals("1500", hbFile.getMarginInterest());
        assertEquals("500", hbFile.getMarginPen());
        assertEquals("ICBC", hbFile.getAssetBank());
        assertEquals("AS987654", hbFile.getAssetId());
    }

    /**
     * 测试异常情况：lineList 为 null，应抛出 NullPointerException
     */
    @Test
    public void testProcessData_LineListIsNull() {
        assertThrows(NullPointerException.class, () -> {
            hbBuyBackFileHandleService.processData(null, reconFileConfig, dataInfos);
        });
    }

    /**
     * 测试异常情况：lineList.size() < 9，应抛出 IndexOutOfBoundsException
     */
    @Test
    public void testProcessData_LineListSizeLessThan9() {
        List<String> shortList = Arrays.asList("1", "2", "3"); // 少于9个字段
        assertThrows(IndexOutOfBoundsException.class, () -> {
            hbBuyBackFileHandleService.processData(shortList, reconFileConfig, dataInfos);
        });
    }

    /**
     * 测试异常情况：dataInfos 为 null，应抛出 NullPointerException
     */
    @Test
    public void testProcessData_DataInfosIsNull() {
        assertThrows(NullPointerException.class, () -> {
            hbBuyBackFileHandleService.processData(lineList, reconFileConfig, null);
        });
    }
}
