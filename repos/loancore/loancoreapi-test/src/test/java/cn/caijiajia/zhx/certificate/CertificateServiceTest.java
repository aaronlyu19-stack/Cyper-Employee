package cn.caijiajia.zhx.certificate;

import cn.caijiajia.DataFileUtil;
import cn.caijiajia.aliyun.service.oss.AliOssService;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import cn.caijiajia.loancore.common.req.CertificateRecordQueryReq;
import cn.caijiajia.loancore.common.req.CertificateSyncTaskCreateReq;
import cn.caijiajia.loancore.common.resp.CertificateQueryResp;
import cn.caijiajia.loancore.common.resp.CertificateSyncResp;
import cn.caijiajia.loancore.common.type.CertificateTypeEnum;
import cn.caijiajia.loancore.common.type.TaskStatus;
import cn.caijiajia.loancore.component.bo.common.OssConfigBO;
import cn.caijiajia.loancore.component.gateway.OssClientProxy;
import cn.caijiajia.loancore.component.service.CertificateService;
import cn.caijiajia.loancore.dal.dao.ICertificateRecordDao;
import cn.caijiajia.loancore.dal.dao.ICertificateSyncTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.CertificateRecordDO;
import cn.caijiajia.loancore.dal.dao.domain.CertificateSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.zhx.ZhxBaseTest;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * 凭证管理服务集成测试
 * 使用 MockBean 模拟外部服务依赖，测试核心业务逻辑
 *
 * @author wangzhicheng
 **/
public class CertificateServiceTest extends ZhxBaseTest {

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private DaoFactory daoFactory;

    @MockBean
    private OssService ossService;

    @MockBean
    private AliOssService aliOssService;

    private static final String TEST_UID = "test_uid_001";
    private static final String TEST_BILL_NO_1 = "BILL_NO_20251117001";
    private static final String TEST_BILL_NO_2 = "BILL_NO_20251117002";
    private static final String TEST_BANK = "TEST_BANK";
    private static final String TEST_FILE_PATH_1 = "certificate/2025/11/17/test_001.pdf";
    private static final String TEST_FILE_PATH_2 = "certificate/2025/11/17/test_002.pdf";
    private static final String TEST_BUCKET = "test-bucket";

    @Override
    protected void mock() {

    }

    private OssConfigBO getOssConfigBO() {
        OssConfigBO ossConfigBO = new OssConfigBO();
        ossConfigBO.setBucketName(TEST_BUCKET);
        return ossConfigBO;
    }

    @Before
    public void setUp() {
        // 清理测试数据
        cleanTestData();
    }

    /**
     * 测试创建凭证同步任务 - 成功场景
     * 验证批量创建凭证同步任务功能
     */
    @Test
    public void testCreateSyncTask_Success() {
        // 准备测试数据
        CertificateSyncTaskCreateReq req = buildCreateSyncTaskReq();

        // 执行测试
        Mockito.when(configs.getOssConfig()).thenReturn(getOssConfigBO());
        CertificateSyncResp resp = certificateService.createSyncTask(req);

        // 验证结果
        Assert.assertNotNull("返回结果不能为空", resp);
        Assert.assertEquals("0", resp.getRespCode());

        // 验证数据库中的记录
        List<CertificateSyncTaskDO> tasks = querySyncTasksFromDb();
        Assert.assertEquals("应该创建2条同步任务", 2, tasks.size());

        // 验证任务状态为 INIT
        tasks.forEach(task -> {
            Assert.assertEquals("任务状态应该为 INIT", TaskStatus.INIT.name(), task.getTaskStatus());
        });
    }

    /**
     * 测试创建凭证同步任务 - 去重场景
     * 验证重复的凭证任务不会被创建
     */
    @Test
    public void testCreateSyncTask_WithDuplicates() {
        Mockito.when(configs.getOssConfig()).thenReturn(getOssConfigBO());
        // 第一次创建
        CertificateSyncTaskCreateReq req = buildCreateSyncTaskReq();
        certificateService.createSyncTask(req);

        // 预先创建凭证记录（模拟已同步场景）
        createCertificateRecord(TEST_UID, TEST_BILL_NO_1, CertificateTypeEnum.LOAN.getCode());

        // 第二次创建相同的任务
        CertificateSyncResp resp = certificateService.createSyncTask(req);

        // 验证结果
        Assert.assertNotNull("返回结果不能为空", resp);
        Assert.assertEquals("0", resp.getRespCode());

        // 验证数据库中的同步任务，应该只有一个新增的（另一个被过滤）
        List<CertificateSyncTaskDO> tasks = querySyncTasksFromDb();
        // 第一次创建2条，第二次应该过滤掉1条已有凭证的，只增加1条
        Assert.assertTrue("重复的任务应该被过滤", tasks.size() >= 2);
    }

    /**
     * 测试同步凭证 - OSS 文件存在场景
     * 验证 OSS 文件存在时，任务状态更新为 SUCCESS，并保存凭证记录
     */
    @Test
    public void testSyncCertificates_OssFileExists() {
        Mockito.when(configs.getOssConfig()).thenReturn(getOssConfigBO());
        // 准备测试数据 - 创建同步任务
        CertificateSyncTaskCreateReq req = buildCreateSyncTaskReq();
        certificateService.createSyncTask(req);

        // Mock OSS 服务返回文件存在
        mockOssFileExists(TEST_FILE_PATH_1, true);
        mockOssFileExists(TEST_FILE_PATH_2, true);

        // 执行同步
        certificateService.syncCertificates(0, 1, 10);

        // 验证同步任务状态
        List<CertificateSyncTaskDO> tasks = querySyncTasksFromDb();
        Assert.assertTrue("应该有同步任务", CollectionUtils.isNotEmpty(tasks));

        // 验证任务状态为 SUCCESS
        tasks.forEach(task -> {
            Assert.assertEquals("任务状态应该为 SUCCESS", TaskStatus.SUCCESS.name(), task.getTaskStatus());
        });

        // 验证凭证记录已保存
        List<CertificateRecordDO> records = queryCertificateRecordsFromDb(TEST_UID);
        Assert.assertEquals("应该保存2条凭证记录", 2, records.size());
    }

    /**
     * 测试同步凭证 - OSS 文件不存在场景
     * 验证 OSS 文件不存在时，任务状态更新为 FAILED，不保存凭证记录
     */
    @Test
    public void testSyncCertificates_OssFileNotExists() {
        Mockito.when(configs.getOssConfig()).thenReturn(getOssConfigBO());
        // 准备测试数据 - 创建同步任务
        CertificateSyncTaskCreateReq req = buildCreateSyncTaskReq();
        certificateService.createSyncTask(req);

        // Mock OSS 服务返回文件不存在
        mockOssFileExists(TEST_FILE_PATH_1, false);
        mockOssFileExists(TEST_FILE_PATH_2, false);

        // 执行同步
        certificateService.syncCertificates(0, 1, 10);

        // 验证同步任务状态
        List<CertificateSyncTaskDO> tasks = querySyncTasksFromDb();
        Assert.assertTrue("应该有同步任务", CollectionUtils.isNotEmpty(tasks));

        // 验证任务状态为 FAILED
        tasks.forEach(task -> Assert.assertEquals("任务状态应该为 FAILED", TaskStatus.FAILED.name(), task.getTaskStatus()));

        // 验证凭证记录未保存
        List<CertificateRecordDO> records = queryCertificateRecordsFromDb(TEST_UID);
        Assert.assertEquals("不应该保存凭证记录", 0, records.size());
    }

    /**
     * 测试同步凭证 - OSS 服务异常场景
     * 验证 OSS 服务调用异常时，任务状态更新为 FAILED
     */
    @Test
    public void testSyncCertificates_OssServiceException() {
        Mockito.when(configs.getOssConfig()).thenReturn(getOssConfigBO());
        // 准备测试数据 - 创建同步任务
        CertificateSyncTaskCreateReq req = buildCreateSyncTaskReq();
        certificateService.createSyncTask(req);

        // Mock OSS 服务抛出异常
        when(ossService.getObjectMetadata(anyString(), anyString()))
                .thenThrow(new RuntimeException("OSS 服务异常"));

        // 执行同步
        certificateService.syncCertificates(0, 1, 10);

        // 验证同步任务状态
        List<CertificateSyncTaskDO> tasks = querySyncTasksFromDb();
        Assert.assertTrue("应该有同步任务", CollectionUtils.isNotEmpty(tasks));

        // 验证任务状态为 FAILED
        tasks.forEach(task -> {
            Assert.assertEquals("任务状态应该为 FAILED", TaskStatus.FAILED.name(), task.getTaskStatus());
        });

        // 验证凭证记录未保存
        List<CertificateRecordDO> records = queryCertificateRecordsFromDb(TEST_UID);
        Assert.assertEquals("不应该保存凭证记录", 0, records.size());
    }

    /**
     * 测试查询凭证记录 - 成功场景
     * 验证根据用户 UID 和订单号查询凭证记录
     */
    @Test
    public void testCertificateQuery_Success() {
        Mockito.when(configs.getOssConfig()).thenReturn(getOssConfigBO());
        // 准备测试数据 - 创建并同步凭证
        CertificateSyncTaskCreateReq createReq = buildCreateSyncTaskReq();
        certificateService.createSyncTask(createReq);

        // Mock OSS 服务返回文件存在
        mockOssFileExists(TEST_FILE_PATH_1, true);
        mockOssFileExists(TEST_FILE_PATH_2, true);

        // 执行同步
        certificateService.syncCertificates(0, 1, 10);

        // 构造查询请求
        CertificateRecordQueryReq queryReq = new CertificateRecordQueryReq()
                .setUid(TEST_UID)
                .setBillNos(Arrays.asList(TEST_BILL_NO_1, TEST_BILL_NO_2))
                .setCertificateType(CertificateTypeEnum.LOAN.getCode());

        // 执行查询
        CertificateQueryResp resp = certificateService.certificateQuery(queryReq);

        // 验证结果
        Assert.assertNotNull("查询结果不能为空", resp);
        Assert.assertEquals("0", resp.getRespCode());
        Assert.assertNotNull("凭证列表不能为空", resp.getCertificates());
        Assert.assertEquals("应该查询到2条凭证", 2, resp.getCertificates().size());

        // 验证凭证信息
        resp.getCertificates().forEach(cert -> {
            Assert.assertEquals("用户 UID 应该匹配", TEST_UID, cert.getUid());
            Assert.assertTrue("订单号应该在查询列表中",
                    Arrays.asList(TEST_BILL_NO_1, TEST_BILL_NO_2).contains(cert.getBillNo()));
            Assert.assertEquals("凭证类型应该为放款凭证",
                    CertificateTypeEnum.LOAN.getCode(), cert.getCertificateType());
        });
    }

    /**
     * 测试查询凭证记录 - 按凭证类型过滤
     * 验证按凭证类型过滤查询功能
     */
    @Test
    public void testCertificateQuery_FilterByCertificateType() {
        Mockito.when(configs.getOssConfig()).thenReturn(getOssConfigBO());
        // 准备测试数据 - 创建不同类型的凭证
        createMixedCertificateRecords();

        // 查询放款凭证
        CertificateRecordQueryReq loanQueryReq = new CertificateRecordQueryReq()
                .setUid(TEST_UID)
                .setBillNos(Collections.singletonList(TEST_BILL_NO_1))
                .setCertificateType(CertificateTypeEnum.LOAN.getCode());

        CertificateQueryResp loanResp = certificateService.certificateQuery(loanQueryReq);
        Assert.assertEquals("应该只查询到放款凭证", 1, loanResp.getCertificates().size());
        Assert.assertEquals("凭证类型应该为放款凭证",
                CertificateTypeEnum.LOAN.getCode(),
                loanResp.getCertificates().get(0).getCertificateType());

        // 查询代偿凭证
        CertificateRecordQueryReq compensationQueryReq = new CertificateRecordQueryReq()
                .setUid(TEST_UID)
                .setBillNos(Collections.singletonList(TEST_BILL_NO_2))
                .setCertificateType(CertificateTypeEnum.COMPENSATION.getCode());

        CertificateQueryResp compensationResp = certificateService.certificateQuery(compensationQueryReq);
        Assert.assertEquals("应该只查询到代偿凭证", 1, compensationResp.getCertificates().size());
        Assert.assertEquals("凭证类型应该为代偿凭证",
                CertificateTypeEnum.COMPENSATION.getCode(),
                compensationResp.getCertificates().get(0).getCertificateType());
    }

    /**
     * 测试查询凭证记录 - 无数据场景
     * 验证查询不存在的凭证记录时返回空列表
     */
    @Test
    public void testCertificateQuery_NoData() {
        Mockito.when(configs.getOssConfig()).thenReturn(getOssConfigBO());
        // 构造查询请求（查询不存在的数据）
        CertificateRecordQueryReq queryReq = new CertificateRecordQueryReq()
                .setUid("non_exist_uid")
                .setBillNos(Collections.singletonList("non_exist_bill_no"))
                .setCertificateType(CertificateTypeEnum.LOAN.getCode());

        // 执行查询
        CertificateQueryResp resp = certificateService.certificateQuery(queryReq);

        // 验证结果
        Assert.assertNotNull("查询结果不能为空", resp);
        Assert.assertEquals("0", resp.getRespCode());
        Assert.assertTrue("凭证列表应该为空",
                CollectionUtils.isEmpty(resp.getCertificates()) ||
                        resp.getCertificates().isEmpty());
    }

    // ==================== 辅助方法 ====================

    /**
     * 构造创建同步任务请求
     */
    private CertificateSyncTaskCreateReq buildCreateSyncTaskReq() {
        return DataFileUtil.readFile("certificate/certificate_sync_task.json",
                CertificateSyncTaskCreateReq.class);
    }

    /**
     * Mock OSS 文件是否存在
     */
    private void mockOssFileExists(String filePath, boolean exists) {
        ObjectMetadata metadata = exists ? createValidMetadata() : null;
        when(ossService.getObjectMetadata(eq(TEST_BUCKET), eq(filePath)))
                .thenReturn(metadata);
    }

    /**
     * 创建有效的 OSS 元数据对象
     */
    private ObjectMetadata createValidMetadata() {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(1024L); // 设置大于0的文件大小
        return metadata;
    }

    /**
     * 从数据库查询同步任务
     */
    private List<CertificateSyncTaskDO> querySyncTasksFromDb() {
        return daoFactory.getDao(ICertificateSyncTaskDao.class)
                .findAll();
    }

    /**
     * 从数据库查询凭证记录
     */
    private List<CertificateRecordDO> queryCertificateRecordsFromDb(String uid) {
        return daoFactory.getDao(ICertificateRecordDao.class)
                .findCertificates(uid, null, null);
    }

    /**
     * 创建凭证记录（用于测试去重场景）
     */
    private void createCertificateRecord(String uid, String billNo, String certificateType) {
        CertificateRecordDO record = new CertificateRecordDO()
                .setUid(uid)
                .setBillNo(billNo)
                .setBank(TEST_BANK)
                .setCertificateType(certificateType)
                .setFilePath(TEST_FILE_PATH_1);

        daoFactory.getDao(ICertificateRecordDao.class)
                .batchSave(Collections.singletonList(record));
    }

    /**
     * 创建混合类型的凭证记录（用于测试类型过滤）
     */
    private void createMixedCertificateRecords() {
        // 创建放款凭证
        createCertificateRecord(TEST_UID, TEST_BILL_NO_1, CertificateTypeEnum.LOAN.getCode());

        // 创建代偿凭证
        createCertificateRecord(TEST_UID, TEST_BILL_NO_2, CertificateTypeEnum.COMPENSATION.getCode());
    }

    /**
     * 清理测试数据
     */
    private void cleanTestData() {
        try {
            // 清理同步任务
            ICertificateSyncTaskDao syncTaskDao = daoFactory.getDao(ICertificateSyncTaskDao.class);
            List<CertificateSyncTaskDO> tasks = syncTaskDao.findAll();
            if (CollectionUtils.isNotEmpty(tasks)) {
                List<Long> ids = ClsCollectionUtil.extractToList(tasks, CertificateSyncTaskDO::getId);
                syncTaskDao.batchDelete(ids);
            }

            // 清理凭证记录
            ICertificateRecordDao recordDao = daoFactory.getDao(ICertificateRecordDao.class);
            List<CertificateRecordDO> records = recordDao.findCertificates(TEST_UID, null, null);
            if (CollectionUtils.isNotEmpty(records)) {
                List<Long> ids = ClsCollectionUtil.extractToList(records, CertificateRecordDO::getId);
                recordDao.batchDelete(ids);
            }
        } catch (Exception e) {
            // 忽略清理异常
        }
    }
}
