package cn.caijiajia.channelcore.service.file;

import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OssFileServiceTest {

    @Mock
    private OssService ossService;

    @InjectMocks
    private OssFileService ossFileService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试当文件目录为空时，getOssFileData 方法的行为
     */
    @Test
    void getOssFileData_EmptyDirectory() {
        String channel = "testChannel";
        String fileType = "testFileType";
        String fileOssBuketName = "testBucket";
        String ossAddress = "testAddress";

        ObjectListing listing = mock(ObjectListing.class);
        when(listing.getObjectSummaries()).thenReturn(new ArrayList<>());
        when(ossService.listObjects(fileOssBuketName, ossAddress)).thenReturn(listing);

        List<OSSObjectSummary> result = ossFileService.getOssFileData(channel, fileType, fileOssBuketName, ossAddress);

        assertTrue(result.isEmpty());
        verify(ossService, times(1)).listObjects(fileOssBuketName, ossAddress);
    }

    /**
     * 测试当文件目录中有对象时，getOssFileData 方法的行为
     */
    @Test
    void getOssFileData_WithObjects() {
        String channel = "testChannel";
        String fileType = "testFileType";
        String fileOssBuketName = "testBucket";
        String ossAddress = "testAddress";

        List<OSSObjectSummary> summaries = new ArrayList<>();
        OSSObjectSummary summary1 = mock(OSSObjectSummary.class);
        when(summary1.getKey()).thenReturn("testAddress/object1");
        summaries.add(summary1);

        ObjectListing listing = mock(ObjectListing.class);
        when(listing.getObjectSummaries()).thenReturn(summaries);
        when(ossService.listObjects(fileOssBuketName, ossAddress)).thenReturn(listing);

        List<OSSObjectSummary> result = ossFileService.getOssFileData(channel, fileType, fileOssBuketName, ossAddress);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(ossService, times(1)).listObjects(fileOssBuketName, ossAddress);
    }

    /**
     * 测试当传入 null 参数时，downloadFile 方法是否抛出 IllegalArgumentException
     */
    @Test
    void downloadFile_NullArguments() {
        TradeBatchDetailFile tradeBatchDetailFile = null;
        String localTempFilePath = null;

        assertThrows(IllegalArgumentException.class, () -> ossFileService.downloadFile(tradeBatchDetailFile, localTempFilePath,","));
    }

    /**
     * 测试当 context 格式无效时，downloadFile 方法是否抛出 IllegalArgumentException。
     */
    @Test
    void downloadFile_InvalidContextFormat() {
        TradeBatchDetailFile tradeBatchDetailFile = new TradeBatchDetailFile();
        tradeBatchDetailFile.setContext("invalidContext");
        String localTempFilePath = "testPath";

        assertThrows(IllegalArgumentException.class, () -> ossFileService.downloadFile(tradeBatchDetailFile, localTempFilePath,","));
    }

    /**
     * 测试 downloadFile 方法在正常情况下是否能成功执行
     */
    @Test
    void downloadFile_Success() {
        TradeBatchDetailFile tradeBatchDetailFile = new TradeBatchDetailFile();
        tradeBatchDetailFile.setContext("testBucket:testAddress");
        String localTempFilePath = "testPath";

        String csvData = "col1,col2\nval1,val2";
        InputStream inputStream = new ByteArrayInputStream(csvData.getBytes(StandardCharsets.UTF_8));
        when(ossService.downloadFile("testBucket", "testAddress")).thenReturn(inputStream);

        assertDoesNotThrow(() -> {
            ossFileService.downloadFile(tradeBatchDetailFile, localTempFilePath,",");
        });

        verify(ossService, times(1)).downloadFile("testBucket", "testAddress");
    }
}