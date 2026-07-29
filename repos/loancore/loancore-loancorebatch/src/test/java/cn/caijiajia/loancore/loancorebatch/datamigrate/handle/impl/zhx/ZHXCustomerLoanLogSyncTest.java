package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXLoanLogDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanLogPo;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ZHXCustomerLoanLogSync 单元测试
 *
 * @author zfl
 * @date 2025-11-12
 */
public class ZHXCustomerLoanLogSyncTest extends BaseTest {

    @InjectMocks
    private ZHXCustomerLoanLogSync zhxCustomerLoanLogSync;

    @Mock
    private ZHXLoanLogDaoImpl zhxLoanLogDao;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试新增借据日志场景
     */
    @Test
    public void testHandle_NewLoanLog() {
        // 准备测试数据
        DataMigrateDetailDO dataMigrateDetail = buildDataMigrateDetail();
        ClsLoanLogPo existingLoanLog = null;

        // Mock DAO 查询返回 null，表示不存在
        when(zhxLoanLogDao.findLoanLogByLogUnionId(
                anyString(), anyString()
        )).thenReturn(existingLoanLog);

        // 执行测试
        zhxCustomerLoanLogSync.handle(dataMigrateDetail);

        // 验证保存方法被调用一次
        verify(zhxLoanLogDao, times(1)).save(any(ClsLoanLogPo.class));
        verify(zhxLoanLogDao, times(1)).findLoanLogByLogUnionId(
                anyString(), anyString()
        );
    }

    /**
     * 测试更新借据日志场景
     */
    @Test
    public void testHandle_UpdateLoanLog() {
        // 准备测试数据
        DataMigrateDetailDO dataMigrateDetail = buildDataMigrateDetail();
        ClsLoanLogPo existingLoanLog = buildExistingLoanLog();

        // Mock DAO 查询返回已存在的记录
        when(zhxLoanLogDao.findLoanLogByLogUnionId(
                anyString(), anyString()
        )).thenReturn(existingLoanLog);

        // 执行测试
        zhxCustomerLoanLogSync.handle(dataMigrateDetail);

        // 验证保存方法被调用一次（更新场景）
        verify(zhxLoanLogDao, times(1)).save(any(ClsLoanLogPo.class));
        verify(zhxLoanLogDao, times(1)).findLoanLogByLogUnionId(
                anyString(), anyString()
        );
    }

    /**
     * 测试空数据场景
     */
    @Test
    public void testHandle_EmptyDynamicFields() {
        // 准备测试数据 - 空的动态字段
        DataMigrateDetailDO dataMigrateDetail = new DataMigrateDetailDO();
        dataMigrateDetail.setUid("test_uid");
        dataMigrateDetail.setDynamicFields("{}");

        // Mock DAO 查询返回 null
        when(zhxLoanLogDao.findLoanLogByLogUnionId(
                anyString(), isNull()
        )).thenReturn(null);

        // 执行测试
        zhxCustomerLoanLogSync.handle(dataMigrateDetail);

        // 验证保存方法被调用
        verify(zhxLoanLogDao, times(1)).save(any(ClsLoanLogPo.class));
    }

    /**
     * 构建测试用的 DataMigrateDetailDO
     */
    private DataMigrateDetailDO buildDataMigrateDetail() {
        DataMigrateDetailDO detail = new DataMigrateDetailDO();
        detail.setUid("test_uid_123");

        Map<String, Object> dynamicFields = new HashMap<>();
        dynamicFields.put("uid", "test_uid_123");
        dynamicFields.put("billNo", "BILL_001");
        dynamicFields.put("eventId", "EVENT_001");
        dynamicFields.put("logUnionId", "LOG_UNION_001");
        dynamicFields.put("adjustId", "ADJUST_001");
        dynamicFields.put("adjustType", "REPAY");
        dynamicFields.put("adjustStatus", "SUCCESS");
        dynamicFields.put("preLoanStatus", "ACTIVE");
        dynamicFields.put("postLoanStatus", "PAID_OUT");
        dynamicFields.put("bank", "ABC");
        dynamicFields.put("assetId", "ASSET_001");
        dynamicFields.put("channel", "APP");
        dynamicFields.put("repayAmount", 100000);
        dynamicFields.put("depositBal", 0);
        dynamicFields.put("overdueDays", 0);
        dynamicFields.put("transDate", new Date());
        dynamicFields.put("intRate", new BigDecimal("0.12"));
        dynamicFields.put("fundCostIntRate", new BigDecimal("0.08"));
        dynamicFields.put("loanTerm", 12);
        dynamicFields.put("loanPrin", 100000);
        dynamicFields.put("productCd", "PROD_001");
        dynamicFields.put("withdrawDate", new Date());

        detail.setDynamicFields(JSONObject.toJSONString(dynamicFields));
        return detail;
    }

    /**
     * 构建已存在的 ClsLoanLogPo
     */
    private ClsLoanLogPo buildExistingLoanLog() {
        ClsLoanLogPo loanLog = new ClsLoanLogPo();
        loanLog.setId(1L);
        loanLog.setUid("test_uid_123");
        loanLog.setBillNo("BILL_001");
        loanLog.setEventId("EVENT_001");
        loanLog.setLogUnionId("LOG_UNION_001");
        loanLog.setAdjustId("ADJUST_001");
        loanLog.setAdjustType("REPAY");
        loanLog.setPreLoanStatus("ACTIVE");
        loanLog.setPostLoanStatus("ACTIVE");
        loanLog.setBank("ABC");
        loanLog.setRepayAmount(50000);
        loanLog.setCreatedAt(new Date());
        loanLog.setUpdatedAt(new Date());
        return loanLog;
    }
}
