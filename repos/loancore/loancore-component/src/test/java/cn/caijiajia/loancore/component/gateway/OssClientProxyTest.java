package cn.caijiajia.loancore.component.gateway;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * OSS客户端代理类单元测试
 *
 * @author wangzhicheng
 * @date 2025-11-19
 */
public class OssClientProxyTest extends BaseTestWithoutSpring {

    @InjectMocks
    private OssClientProxy ossClientProxy;

    @Mock
    private OssService ossService;

    // ==================== isOssFileExists 测试 ====================

    /**
     * 测试场景：OSS文件存在且有效（内容长度大于0）
     * 预期结果：返回true
     */
    @Test
    public void testIsOssFileExists_fileExistsWithContent() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "path/to/file.pdf";

        // Mock - 文件存在且有内容
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(1024L);
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(metadata);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertTrue(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：OSS文件存在但为空（内容长度为0）
     * 预期结果：返回false
     */
    @Test
    public void testIsOssFileExists_fileExistsButEmpty() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "path/to/empty-file.pdf";

        // Mock - 文件存在但内容为空
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(0L);
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(metadata);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertFalse(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：OSS文件不存在（返回null）
     * 预期结果：返回false
     */
    @Test
    public void testIsOssFileExists_fileNotExists() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "path/to/nonexistent-file.pdf";

        // Mock - 文件不存在
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(null);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertFalse(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：OSS服务调用抛出异常
     * 预期结果：异常向上抛出
     */
    @Test(expected = RuntimeException.class)
    public void testIsOssFileExists_ossServiceThrowsException() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "path/to/file.pdf";

        // Mock - OSS服务抛出异常
        when(ossService.getObjectMetadata(bucketName, filePath))
                .thenThrow(new RuntimeException("OSS connection error"));

        // 执行 - 预期抛出异常
        ossClientProxy.isOssFileExists(bucketName, filePath);
    }

    /**
     * 测试场景：文件内容长度为负数（异常数据）
     * 预期结果：返回false
     */
    @Test
    public void testIsOssFileExists_negativeContentLength() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "path/to/file.pdf";

        // Mock - 异常情况：内容长度为负数
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(-1L);
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(metadata);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertFalse(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：大文件存在（内容长度很大）
     * 预期结果：返回true
     */
    @Test
    public void testIsOssFileExists_largeFile() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "path/to/large-file.pdf";

        // Mock - 大文件（10GB）
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(10L * 1024 * 1024 * 1024); // 10GB
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(metadata);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertTrue(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：小文件存在（内容长度为1字节）
     * 预期结果：返回true
     */
    @Test
    public void testIsOssFileExists_oneByteFile() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "path/to/tiny-file.txt";

        // Mock - 最小有效文件（1字节）
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(1L);
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(metadata);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertTrue(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：使用null作为bucket名称
     * 预期结果：调用OSS服务时使用null参数
     */
    @Test
    public void testIsOssFileExists_nullBucketName() {
        // 准备测试数据
        String filePath = "path/to/file.pdf";

        // Mock - bucket为null
        when(ossService.getObjectMetadata(null, filePath)).thenReturn(null);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(null, filePath);

        // 验证
        Assert.assertFalse(result);
        verify(ossService, times(1)).getObjectMetadata(null, filePath);
    }

    /**
     * 测试场景：使用null作为文件路径
     * 预期结果：调用OSS服务时使用null参数
     */
    @Test
    public void testIsOssFileExists_nullFilePath() {
        // 准备测试数据
        String bucketName = "test-bucket";

        // Mock - 文件路径为null
        when(ossService.getObjectMetadata(bucketName, null)).thenReturn(null);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, null);

        // 验证
        Assert.assertFalse(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, null);
    }

    /**
     * 测试场景：使用空字符串作为bucket名称
     * 预期结果：调用OSS服务时使用空字符串参数
     */
    @Test
    public void testIsOssFileExists_emptyBucketName() {
        // 准备测试数据
        String bucketName = "";
        String filePath = "path/to/file.pdf";

        // Mock - bucket为空字符串
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(null);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertFalse(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：使用空字符串作为文件路径
     * 预期结果：调用OSS服务时使用空字符串参数
     */
    @Test
    public void testIsOssFileExists_emptyFilePath() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "";

        // Mock - 文件路径为空字符串
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(null);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertFalse(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：不同文件类型的路径
     * 预期结果：正确处理各种文件路径格式
     */
    @Test
    public void testIsOssFileExists_differentFileTypes() {
        String bucketName = "test-bucket";

        // 测试PDF文件
        ObjectMetadata pdfMetadata = new ObjectMetadata();
        pdfMetadata.setContentLength(1024L);
        when(ossService.getObjectMetadata(bucketName, "documents/file.pdf"))
                .thenReturn(pdfMetadata);
        Assert.assertTrue(ossClientProxy.isOssFileExists(bucketName, "documents/file.pdf"));

        // 测试图片文件
        ObjectMetadata imageMetadata = new ObjectMetadata();
        imageMetadata.setContentLength(2048L);
        when(ossService.getObjectMetadata(bucketName, "images/photo.jpg"))
                .thenReturn(imageMetadata);
        Assert.assertTrue(ossClientProxy.isOssFileExists(bucketName, "images/photo.jpg"));

        // 测试文本文件
        ObjectMetadata textMetadata = new ObjectMetadata();
        textMetadata.setContentLength(512L);
        when(ossService.getObjectMetadata(bucketName, "logs/application.log"))
                .thenReturn(textMetadata);
        Assert.assertTrue(ossClientProxy.isOssFileExists(bucketName, "logs/application.log"));
    }

    /**
     * 测试场景：包含中文的文件路径
     * 预期结果：正确处理中文路径
     */
    @Test
    public void testIsOssFileExists_chineseFilePath() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "凭证/放款凭证.pdf";

        // Mock - 中文文件路径
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(1024L);
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(metadata);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertTrue(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：多级目录的文件路径
     * 预期结果：正确处理深层目录结构
     */
    @Test
    public void testIsOssFileExists_deepDirectoryPath() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "year/2025/month/11/day/19/certificates/loan-certificate.pdf";

        // Mock - 深层目录
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(2048L);
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(metadata);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertTrue(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：文件路径包含特殊字符
     * 预期结果：正确处理特殊字符
     */
    @Test
    public void testIsOssFileExists_specialCharactersInPath() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "files/loan_certificate@2025-11-19#001.pdf";

        // Mock - 特殊字符路径
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(1024L);
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(metadata);

        // 执行
        boolean result = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertTrue(result);
        verify(ossService, times(1)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：连续多次调用同一文件
     * 预期结果：每次调用都正确执行
     */
    @Test
    public void testIsOssFileExists_multipleCalls() {
        // 准备测试数据
        String bucketName = "test-bucket";
        String filePath = "path/to/file.pdf";

        // Mock - 文件存在
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(1024L);
        when(ossService.getObjectMetadata(bucketName, filePath)).thenReturn(metadata);

        // 执行多次调用
        boolean result1 = ossClientProxy.isOssFileExists(bucketName, filePath);
        boolean result2 = ossClientProxy.isOssFileExists(bucketName, filePath);
        boolean result3 = ossClientProxy.isOssFileExists(bucketName, filePath);

        // 验证
        Assert.assertTrue(result1);
        Assert.assertTrue(result2);
        Assert.assertTrue(result3);
        verify(ossService, times(3)).getObjectMetadata(bucketName, filePath);
    }

    /**
     * 测试场景：不同bucket下的同名文件
     * 预期结果：正确区分不同bucket
     */
    @Test
    public void testIsOssFileExists_sameFileNameDifferentBuckets() {
        // 准备测试数据
        String filePath = "file.pdf";
        String bucket1 = "bucket-1";
        String bucket2 = "bucket-2";

        // Mock - bucket1有文件，bucket2没有
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(1024L);
        when(ossService.getObjectMetadata(bucket1, filePath)).thenReturn(metadata);
        when(ossService.getObjectMetadata(bucket2, filePath)).thenReturn(null);

        // 执行
        boolean result1 = ossClientProxy.isOssFileExists(bucket1, filePath);
        boolean result2 = ossClientProxy.isOssFileExists(bucket2, filePath);

        // 验证
        Assert.assertTrue(result1);
        Assert.assertFalse(result2);
        verify(ossService, times(1)).getObjectMetadata(bucket1, filePath);
        verify(ossService, times(1)).getObjectMetadata(bucket2, filePath);
    }

    /**
     * 测试场景：批量检查多个文件
     * 预期结果：每个文件独立检查
     */
    @Test
    public void testIsOssFileExists_batchCheck() {
        String bucketName = "test-bucket";

        // Mock不同状态的文件
        ObjectMetadata existingMetadata = new ObjectMetadata();
        existingMetadata.setContentLength(1024L);

        when(ossService.getObjectMetadata(bucketName, "file1.pdf")).thenReturn(existingMetadata);
        when(ossService.getObjectMetadata(bucketName, "file2.pdf")).thenReturn(null);

        ObjectMetadata emptyMetadata = new ObjectMetadata();
        emptyMetadata.setContentLength(0L);
        when(ossService.getObjectMetadata(bucketName, "file3.pdf")).thenReturn(emptyMetadata);

        // 执行批量检查
        boolean result1 = ossClientProxy.isOssFileExists(bucketName, "file1.pdf");
        boolean result2 = ossClientProxy.isOssFileExists(bucketName, "file2.pdf");
        boolean result3 = ossClientProxy.isOssFileExists(bucketName, "file3.pdf");

        // 验证
        Assert.assertTrue(result1);
        Assert.assertFalse(result2);
        Assert.assertFalse(result3);
        verify(ossService, times(1)).getObjectMetadata(bucketName, "file1.pdf");
        verify(ossService, times(1)).getObjectMetadata(bucketName, "file2.pdf");
        verify(ossService, times(1)).getObjectMetadata(bucketName, "file3.pdf");
    }
}
