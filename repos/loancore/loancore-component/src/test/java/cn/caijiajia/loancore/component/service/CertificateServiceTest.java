package cn.caijiajia.loancore.component.service;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.req.CertificateRecordQueryReq;
import cn.caijiajia.loancore.common.req.CertificateSyncTaskCreateReq;
import cn.caijiajia.loancore.common.resp.CertificateQueryResp;
import cn.caijiajia.loancore.common.resp.CertificateSyncResp;
import cn.caijiajia.loancore.common.type.TaskStatus;
import cn.caijiajia.loancore.component.bo.common.OssConfigBO;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.gateway.OssClientProxy;
import cn.caijiajia.loancore.dal.dao.domain.CertificateRecordDO;
import cn.caijiajia.loancore.dal.dao.domain.CertificateSyncTaskDO;
import cn.caijiajia.loancore.repository.CertificateRepositoryProxy;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 凭证管理服务单元测试
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
public class CertificateServiceTest extends BaseTestWithoutSpring {

    @InjectMocks
    private CertificateService certificateService;

    @Mock
    private Configs configs;

    @Mock
    private OssClientProxy ossClientProxy;

    @Mock
    private CertificateRepositoryProxy certificateRepositoryProxy;

    // ==================== createSyncTask 测试 ====================

    @Test
    public void testCreateSyncTask_success() {
        // 准备测试数据
        CertificateSyncTaskCreateReq req = buildSyncTaskCreateReq();

        // Mock - 无已存在的凭证记录
        when(certificateRepositoryProxy.findCertificateRecords(anyList(), anyList()))
                .thenReturn(Collections.emptyList());

        // 执行
        CertificateSyncResp resp = certificateService.createSyncTask(req);

        // 验证
        Assert.assertNotNull(resp);
        Assert.assertEquals("0", resp.getRespCode());

        // 验证批量保存被调用
        ArgumentCaptor<List<CertificateSyncTaskDO>> captor = ArgumentCaptor.forClass(List.class);
        verify(certificateRepositoryProxy).batchSaveCertificateSyncTasks(captor.capture());

        List<CertificateSyncTaskDO> savedTasks = captor.getValue();
        Assert.assertEquals(2, savedTasks.size());
    }

    @Test
    public void testCreateSyncTask_filterExistingCertificates() {
        // 准备测试数据
        CertificateSyncTaskCreateReq req = buildSyncTaskCreateReq();

        // Mock - 第一个凭证已存在
        CertificateRecordDO existRecord = new CertificateRecordDO()
                .setUid("uid001")
                .setBillNo("BILL001")
                .setCertificateType("LOAN");
        when(certificateRepositoryProxy.findCertificateRecords(anyList(), anyList()))
                .thenReturn(Lists.newArrayList(existRecord));

        // 执行
        CertificateSyncResp resp = certificateService.createSyncTask(req);

        // 验证
        Assert.assertNotNull(resp);

        // 验证只保存了未存在的凭证任务
        ArgumentCaptor<List<CertificateSyncTaskDO>> captor = ArgumentCaptor.forClass(List.class);
        verify(certificateRepositoryProxy).batchSaveCertificateSyncTasks(captor.capture());

        List<CertificateSyncTaskDO> savedTasks = captor.getValue();
        Assert.assertEquals(1, savedTasks.size());
        Assert.assertEquals("BILL002", savedTasks.get(0).getBillNo());
    }

    @Test
    public void testCreateSyncTask_allCertificatesExist() {
        // 准备测试数据
        CertificateSyncTaskCreateReq req = buildSyncTaskCreateReq();

        // Mock - 所有凭证都已存在
        List<CertificateRecordDO> existRecords = Lists.newArrayList(
                new CertificateRecordDO().setUid("uid001").setBillNo("BILL001").setCertificateType("LOAN"),
                new CertificateRecordDO().setUid("uid002").setBillNo("BILL002").setCertificateType("COMPENSATION")
        );
        when(certificateRepositoryProxy.findCertificateRecords(anyList(), anyList()))
                .thenReturn(existRecords);

        // 执行
        CertificateSyncResp resp = certificateService.createSyncTask(req);

        // 验证
        Assert.assertNotNull(resp);

        // 验证保存空列表
        ArgumentCaptor<List<CertificateSyncTaskDO>> captor = ArgumentCaptor.forClass(List.class);
        verify(certificateRepositoryProxy).batchSaveCertificateSyncTasks(captor.capture());

        List<CertificateSyncTaskDO> savedTasks = captor.getValue();
        Assert.assertTrue(savedTasks.isEmpty());
    }

    // ==================== syncCertificates 测试 ====================

    @Test
    public void testSyncCertificates_success() {
        // 准备测试数据
        List<CertificateSyncTaskDO> tasks = buildSyncTasks();

        // Mock
        when(certificateRepositoryProxy.findCertificateSyncTasks(anyInt(), anyInt(), anyInt()))
                .thenReturn(tasks);

        OssConfigBO ossConfig = new OssConfigBO();
        ossConfig.setBucketName("test-bucket");
        when(configs.getOssConfig()).thenReturn(ossConfig);

        // OSS文件都存在
        when(ossClientProxy.isOssFileExists(anyString(), anyString())).thenReturn(true);

        // 执行
        certificateService.syncCertificates(0, 1, 100);

        // 验证任务状态更新
        ArgumentCaptor<List<CertificateSyncTaskDO>> captor = ArgumentCaptor.forClass(List.class);
        verify(certificateRepositoryProxy).saveCertificateRecord(captor.capture());

        List<CertificateSyncTaskDO> savedTasks = captor.getValue();
        Assert.assertEquals(2, savedTasks.size());
        savedTasks.forEach(task ->
                Assert.assertEquals(TaskStatus.SUCCESS.name(), task.getTaskStatus()));
    }

    @Test
    public void testSyncCertificates_fileNotExists() {
        // 准备测试数据
        List<CertificateSyncTaskDO> tasks = buildSyncTasks();

        // Mock
        when(certificateRepositoryProxy.findCertificateSyncTasks(anyInt(), anyInt(), anyInt()))
                .thenReturn(tasks);

        OssConfigBO ossConfig = new OssConfigBO();
        ossConfig.setBucketName("test-bucket");
        when(configs.getOssConfig()).thenReturn(ossConfig);

        // 第一个文件存在，第二个不存在
        when(ossClientProxy.isOssFileExists(eq("test-bucket"), eq("path/to/file1.pdf")))
                .thenReturn(true);
        when(ossClientProxy.isOssFileExists(eq("test-bucket"), eq("path/to/file2.pdf")))
                .thenReturn(false);

        // 执行
        certificateService.syncCertificates(0, 1, 100);

        // 验证任务状态
        ArgumentCaptor<List<CertificateSyncTaskDO>> captor = ArgumentCaptor.forClass(List.class);
        verify(certificateRepositoryProxy).saveCertificateRecord(captor.capture());

        List<CertificateSyncTaskDO> savedTasks = captor.getValue();
        Assert.assertEquals(TaskStatus.SUCCESS.name(), savedTasks.get(0).getTaskStatus());
        Assert.assertEquals(TaskStatus.FAILED.name(), savedTasks.get(1).getTaskStatus());
    }

    @Test
    public void testSyncCertificates_ossException() {
        // 准备测试数据
        List<CertificateSyncTaskDO> tasks = buildSyncTasks();

        // Mock
        when(certificateRepositoryProxy.findCertificateSyncTasks(anyInt(), anyInt(), anyInt()))
                .thenReturn(tasks);

        OssConfigBO ossConfig = new OssConfigBO();
        ossConfig.setBucketName("test-bucket");
        when(configs.getOssConfig()).thenReturn(ossConfig);

        // 第一个正常，第二个抛异常
        when(ossClientProxy.isOssFileExists(eq("test-bucket"), eq("path/to/file1.pdf")))
                .thenReturn(true);
        when(ossClientProxy.isOssFileExists(eq("test-bucket"), eq("path/to/file2.pdf")))
                .thenThrow(new RuntimeException("OSS connection error"));

        // 执行
        certificateService.syncCertificates(0, 1, 100);

        // 验证任务状态
        ArgumentCaptor<List<CertificateSyncTaskDO>> captor = ArgumentCaptor.forClass(List.class);
        verify(certificateRepositoryProxy).saveCertificateRecord(captor.capture());

        List<CertificateSyncTaskDO> savedTasks = captor.getValue();
        Assert.assertEquals(TaskStatus.SUCCESS.name(), savedTasks.get(0).getTaskStatus());
        Assert.assertEquals(TaskStatus.FAILED.name(), savedTasks.get(1).getTaskStatus());
    }

    @Test
    public void testSyncCertificates_emptyTasks() {
        // Mock - 无待处理任务
        when(certificateRepositoryProxy.findCertificateSyncTasks(anyInt(), anyInt(), anyInt()))
                .thenReturn(Collections.emptyList());

        // 执行
        certificateService.syncCertificates(0, 1, 100);

        // 验证不调用保存方法
        verify(certificateRepositoryProxy, never()).saveCertificateRecord(anyList());
    }

    @Test
    public void testSyncCertificates_nullTasks() {
        // Mock - 返回null
        when(certificateRepositoryProxy.findCertificateSyncTasks(anyInt(), anyInt(), anyInt()))
                .thenReturn(null);

        // 执行
        certificateService.syncCertificates(0, 1, 100);

        // 验证不调用保存方法
        verify(certificateRepositoryProxy, never()).saveCertificateRecord(anyList());
    }

    // ==================== certificateQuery 测试 ====================

    @Test
    public void testCertificateQuery_success() {
        // 准备测试数据
        CertificateRecordQueryReq req = new CertificateRecordQueryReq()
                .setUid("uid001")
                .setBillNos(Lists.newArrayList("BILL001", "BILL002"))
                .setCertificateType("LOAN");

        // Mock
        List<CertificateRecordDO> records = Lists.newArrayList(
                new CertificateRecordDO()
                        .setUid("uid001")
                        .setBillNo("BILL001")
                        .setBank("BANK001")
                        .setCertificateType("LOAN")
                        .setFilePath("path/to/file1.pdf"),
                new CertificateRecordDO()
                        .setUid("uid001")
                        .setBillNo("BILL002")
                        .setBank("BANK001")
                        .setCertificateType("LOAN")
                        .setFilePath("path/to/file2.pdf")
        );
        when(certificateRepositoryProxy.findCertificateRecords(anyString(), anyList(), anyString()))
                .thenReturn(records);

        // 执行
        CertificateQueryResp resp = certificateService.certificateQuery(req);

        // 验证
        Assert.assertNotNull(resp);
        Assert.assertEquals("0", resp.getRespCode());
        Assert.assertEquals(2, resp.getCertificates().size());

        CertificateQueryResp.Certificate cert1 = resp.getCertificates().get(0);
        Assert.assertEquals("uid001", cert1.getUid());
        Assert.assertEquals("BILL001", cert1.getBillNo());
        Assert.assertEquals("LOAN", cert1.getCertificateType());
    }

    @Test
    public void testCertificateQuery_emptyResult() {
        // 准备测试数据
        CertificateRecordQueryReq req = new CertificateRecordQueryReq()
                .setUid("uid001")
                .setBillNos(Lists.newArrayList("BILL001"))
                .setCertificateType("LOAN");

        // Mock - 无记录
        when(certificateRepositoryProxy.findCertificateRecords(anyString(), anyList(), anyString()))
                .thenReturn(Collections.emptyList());

        // 执行
        CertificateQueryResp resp = certificateService.certificateQuery(req);

        // 验证
        Assert.assertNotNull(resp);
        Assert.assertEquals("0", resp.getRespCode());
        Assert.assertTrue(resp.getCertificates().isEmpty());
    }

    @Test
    public void testCertificateQuery_noBillNos() {
        // 准备测试数据 - 不传billNos
        CertificateRecordQueryReq req = new CertificateRecordQueryReq()
                .setUid("uid001")
                .setCertificateType("LOAN");

        // Mock
        when(certificateRepositoryProxy.findCertificateRecords(anyString(), any(), anyString()))
                .thenReturn(Collections.emptyList());

        // 执行
        CertificateQueryResp resp = certificateService.certificateQuery(req);

        // 验证
        Assert.assertNotNull(resp);
        verify(certificateRepositoryProxy).findCertificateRecords(eq("uid001"), isNull(), eq("LOAN"));
    }

    @Test
    public void testCertificateQuery_noCertificateType() {
        // 准备测试数据 - 不传凭证类型
        CertificateRecordQueryReq req = new CertificateRecordQueryReq()
                .setUid("uid001")
                .setBillNos(Lists.newArrayList("BILL001"));

        // Mock
        when(certificateRepositoryProxy.findCertificateRecords(anyString(), anyList(), any()))
                .thenReturn(Collections.emptyList());

        // 执行
        CertificateQueryResp resp = certificateService.certificateQuery(req);

        // 验证
        Assert.assertNotNull(resp);
        verify(certificateRepositoryProxy).findCertificateRecords(eq("uid001"), anyList(), isNull());
    }

    // ==================== 辅助方法 ====================

    /**
     * 构建凭证同步任务创建请求
     */
    private CertificateSyncTaskCreateReq buildSyncTaskCreateReq() {
        CertificateSyncTaskCreateReq req = new CertificateSyncTaskCreateReq();

        List<CertificateSyncTaskCreateReq.CertificateSyncTaskItem> tasks = new ArrayList<>();

        CertificateSyncTaskCreateReq.CertificateSyncTaskItem item1 =
                new CertificateSyncTaskCreateReq.CertificateSyncTaskItem()
                        .setUid("uid001")
                        .setBillNo("BILL001")
                        .setBank("BANK001")
                        .setCertificateType("LOAN")
                        .setFilePath("path/to/file1.pdf");

        CertificateSyncTaskCreateReq.CertificateSyncTaskItem item2 =
                new CertificateSyncTaskCreateReq.CertificateSyncTaskItem()
                        .setUid("uid002")
                        .setBillNo("BILL002")
                        .setBank("BANK002")
                        .setCertificateType("COMPENSATION")
                        .setFilePath("path/to/file2.pdf");

        tasks.add(item1);
        tasks.add(item2);
        req.setTasks(tasks);

        return req;
    }

    /**
     * 构建凭证同步任务列表
     */
    private List<CertificateSyncTaskDO> buildSyncTasks() {
        List<CertificateSyncTaskDO> tasks = new ArrayList<>();

        CertificateSyncTaskDO task1 = new CertificateSyncTaskDO()
                .setUid("uid001")
                .setBillNo("BILL001")
                .setBank("BANK001")
                .setCertificateType("LOAN")
                .setFilePath("path/to/file1.pdf")
                .setTaskStatus(TaskStatus.INIT.name());

        CertificateSyncTaskDO task2 = new CertificateSyncTaskDO()
                .setUid("uid002")
                .setBillNo("BILL002")
                .setBank("BANK002")
                .setCertificateType("COMPENSATION")
                .setFilePath("path/to/file2.pdf")
                .setTaskStatus(TaskStatus.INIT.name());

        tasks.add(task1);
        tasks.add(task2);

        return tasks;
    }
}
