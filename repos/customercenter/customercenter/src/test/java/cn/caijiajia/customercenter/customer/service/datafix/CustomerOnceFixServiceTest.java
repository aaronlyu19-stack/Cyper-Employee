
package cn.caijiajia.customercenter.customer.service.datafix;


import cn.caijiajia.customercenter.common.dataphin.service.DPDataImportService;
import cn.caijiajia.customercenter.common.oss.S3FileTransferService;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionFixRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.redis.client.RedisClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.SetOperations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class CustomerOnceFixServiceTest {

    @Mock
    private CustomerContactCollectionFixRepo customerContactCollectionFixRepo;

    @Mock
    private RedisClient redisClient;

    @Mock
    private S3FileTransferService s3FileTransferService;

    @Mock
    private DPDataImportService dpDataImportService;

    @InjectMocks
    private CustomerOnceFixService customerOnceFixService;

    @Mock
    private RedisOperations<String, String> redisOps;

    @Mock
    private SetOperations<String, String> stringStringSetOperations;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void importContactCollectionFix_NoFilesToImport_LogsWarning() {
        // 模拟有DPTable注解的情况
//        Class<AdsAppWienerCustomerContactCollectionFix> dataCls = AdsAppWienerCustomerContactCollectionFix.class;
//        DPTable dpTable = mock(DPTable.class);
//        when(dataCls.getAnnotation(DPTable.class)).thenReturn(dpTable);
//        when(dpTable.table()).thenReturn("ads_app_wiener_customer_collection_fix");

        // 模拟没有待导入文件的情况
        when(s3FileTransferService.getFileListByPredicate(anyString(), any())).thenReturn(Collections.emptyList());

        // 模拟Redis操作
        when(redisClient.getRedisOps()).thenReturn(redisOps);
        when(redisOps.opsForSet()).thenReturn(stringStringSetOperations);
        when(stringStringSetOperations.members(anyString())).thenReturn(Collections.emptySet());

        customerOnceFixService.importContactCollectionFix();

        verify(s3FileTransferService, times(1)).getFileListByPredicate(anyString(), any());
        verify(stringStringSetOperations, times(1)).members(anyString());
        verifyNoMoreInteractions(customerContactCollectionFixRepo, dpDataImportService);
    }

    @Test
    public void importContactCollectionFix_NoDataExported_LogsWarning() {
        // 模拟有DPTable注解的情况
        Class<AdsAppWienerCustomerContactCollectionFix> dataCls = AdsAppWienerCustomerContactCollectionFix.class;
//        DPTable dpTable = mock(DPTable.class);
//        when(dataCls.getAnnotation(DPTable.class)).thenReturn(dpTable);
//        when(dpTable.table()).thenReturn("ads_app_wiener_customer_collection_fix");

        // 模拟待导入文件列表
        when(s3FileTransferService.getFileListByPredicate(anyString(), any())).thenReturn(Collections.singletonList("file1.csv"));

        // 模拟Redis操作
        when(redisClient.getRedisOps()).thenReturn(redisOps);
        when(redisOps.opsForSet()).thenReturn(stringStringSetOperations);
        when(stringStringSetOperations.members(anyString())).thenReturn(Collections.emptySet());

        // 模拟没有数据被导出的情况
        when(dpDataImportService.export(eq(dataCls), eq("file1.csv"))).thenReturn(Collections.emptyList());

        customerOnceFixService.importContactCollectionFix();

        verify(s3FileTransferService, times(1)).getFileListByPredicate(anyString(), any());
        verify(dpDataImportService, times(1)).export(eq(dataCls), eq("file1.csv"));
        verifyNoMoreInteractions(customerContactCollectionFixRepo);
    }

    @Test
    public void importContactCollectionFix_DataImported_Success() {
        // 模拟有DPTable注解的情况
        Class<AdsAppWienerCustomerContactCollectionFix> dataCls = AdsAppWienerCustomerContactCollectionFix.class;
//        DPTable dpTable = mock(DPTable.class);
//        when(dataCls.getAnnotation(DPTable.class)).thenReturn(dpTable);
//        when(dpTable.table()).thenReturn("ads_app_wiener_customer_collection_fix");

        // 模拟待导入文件列表
        when(s3FileTransferService.getFileListByPredicate(anyString(), any())).thenReturn(Collections.singletonList("file1.csv"));

        // 模拟Redis操作
        when(redisClient.getRedisOps()).thenReturn(redisOps);
        when(redisOps.opsForSet()).thenReturn(stringStringSetOperations);
        when(stringStringSetOperations.members(anyString())).thenReturn(Collections.emptySet());

        // 模拟数据被导出的情况
        List<AdsAppWienerCustomerContactCollectionFix> exportData = new ArrayList<>();
        AdsAppWienerCustomerContactCollectionFix fix = new AdsAppWienerCustomerContactCollectionFix();
        fix.setUid("123");
        fix.setPhoneType("mobile");
        exportData.add(fix);
        when(dpDataImportService.export(eq(dataCls), eq("file1.csv"))).thenReturn(exportData);

        customerOnceFixService.importContactCollectionFix();

        verify(s3FileTransferService, times(1)).getFileListByPredicate(anyString(), any());
        verify(dpDataImportService, times(1)).export(eq(dataCls), eq("file1.csv"));
        verify(customerContactCollectionFixRepo, times(1)).saveAllByHints(anyList(), any(Hints.class));
        verify(redisClient.getRedisOps().opsForSet(), times(1)).add(eq("ads_app_wiener_customer_collection_fix"), eq("file1.csv"));
    }
}