package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXTermLogDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.TermLogConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermLogPo;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ZHXCustomerTermLogSync 单元测试
 *
 * @author zfl
 * @date 2025-11-12
 */
public class ZHXCustomerTermLogSyncTest extends BaseTest {

    @InjectMocks
    private ZHXCustomerTermLogSync zhxCustomerTermLogSync;

    @Mock
    private ZHXTermLogDaoImpl zhxTermLogDao;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试新增分期日志场景
     */
    @Test
    public void testHandle_NewTermLog() {
        // 准备测试数据
        DataMigrateDetailDO dataMigrateDetail = buildDataMigrateDetail();
        ClsTermLogPo existingTermLog = null;

        // Mock DAO 查询返回 null，表示不存在
        when(zhxTermLogDao.findTermLogByTermIdAndLogUnionId(
                anyString(), anyString(), anyString()
        )).thenReturn(existingTermLog);

        // 执行测试
        zhxCustomerTermLogSync.handle(dataMigrateDetail);

        // 验证保存方法被调用一次
        verify(zhxTermLogDao, times(1)).save(any(ClsTermLogPo.class));
        verify(zhxTermLogDao, times(1)).findTermLogByTermIdAndLogUnionId(
                anyString(), anyString(), anyString()
        );
    }

    /**
     * 测试更新分期日志场景
     */
    @Test
    public void testHandle_UpdateTermLog() {
        // 准备测试数据
        DataMigrateDetailDO dataMigrateDetail = buildDataMigrateDetail();
        ClsTermLogPo existingTermLog = buildExistingTermLog();

        // Mock DAO 查询返回已存在的记录
        when(zhxTermLogDao.findTermLogByTermIdAndLogUnionId(
                anyString(), anyString(), anyString()
        )).thenReturn(existingTermLog);

        // 执行测试
        zhxCustomerTermLogSync.handle(dataMigrateDetail);

        // 验证保存方法被调用一次（更新场景）
        verify(zhxTermLogDao, times(1)).save(any(ClsTermLogPo.class));
        verify(zhxTermLogDao, times(1)).findTermLogByTermIdAndLogUnionId(
                anyString(), anyString(), anyString()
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
        when(zhxTermLogDao.findTermLogByTermIdAndLogUnionId(
                anyString(), isNull(), isNull()
        )).thenReturn(null);

        // 执行测试
        zhxCustomerTermLogSync.handle(dataMigrateDetail);

        // 验证保存方法被调用
        verify(zhxTermLogDao, times(1)).save(any(ClsTermLogPo.class));
    }

    /**
     * 测试termId为null的场景
     */
    @Test
    public void testHandle_NullTermId() {
        // 准备测试数据 - termId 为 null
        DataMigrateDetailDO dataMigrateDetail = new DataMigrateDetailDO();
        dataMigrateDetail.setUid("test_uid");

        Map<String, Object> dynamicFields = new HashMap<>();
        dynamicFields.put("uid", "test_uid");
        dynamicFields.put("billNo", "BILL_001");
        dynamicFields.put("adjustId", "ADJUST_001");
        // termId 未设置，为 null
        dataMigrateDetail.setDynamicFields(JSONObject.toJSONString(dynamicFields));

        // Mock DAO 查询返回 null（因为termId为null，查询会返回null）
        when(zhxTermLogDao.findTermLogByTermIdAndLogUnionId(
                anyString(), isNull(), anyString()
        )).thenReturn(null);

        // 执行测试
        zhxCustomerTermLogSync.handle(dataMigrateDetail);

        // 验证保存方法被调用
        verify(zhxTermLogDao, times(1)).save(any(ClsTermLogPo.class));
    }

    /**
     * 构建测试用的 DataMigrateDetailDO
     */
    private DataMigrateDetailDO buildDataMigrateDetail() {
        DataMigrateDetailDO detail = new DataMigrateDetailDO();
        detail.setUid("test_uid_123");

        Map<String, Object> dynamicFields = new HashMap<>();
        dynamicFields.put("uid", "test_uid_123");
        dynamicFields.put("termId", "TERM_001");
        dynamicFields.put("billNo", "BILL_001");
        dynamicFields.put("termNo", 1);
        dynamicFields.put("adjustId", "ADJUST_001");
        dynamicFields.put("adjustType", "REPAY");
        dynamicFields.put("logUnionId", "LOG_UNION_001");
        dynamicFields.put("preTermStatus", "UNPAID");
        dynamicFields.put("postTermStatus", "PAID");
        dynamicFields.put("preTermOutAccount", "N");
        dynamicFields.put("postTermOutAccount", "Y");
        dynamicFields.put("repayScene", "NORMAL");
        dynamicFields.put("pmtDueDate", new Date());
        dynamicFields.put("graceDate", new Date());
        dynamicFields.put("overdueDays", 0);
        dynamicFields.put("payChannel", "APP");
        dynamicFields.put("preOrigSchdPrin", 10000);
        dynamicFields.put("postOrigSchdPrin", 10000);
        dynamicFields.put("origSchdPrinAdjust", 0);
        dynamicFields.put("preOrigSchdInt", 1000);
        dynamicFields.put("postOrigSchdInt", 1000);
        dynamicFields.put("origSchdIntAdjust", 0);
        dynamicFields.put("prePaidPrin", 0);
        dynamicFields.put("postPaidPrin", 10000);
        dynamicFields.put("paidPrinAdjust", 10000);
        dynamicFields.put("prePaidInt", 0);
        dynamicFields.put("postPaidInt", 1000);
        dynamicFields.put("paidIntAdjust", 1000);
        dynamicFields.put("termRepayAmt", 11000);
        dynamicFields.put("transTime", new Date());
        dynamicFields.put("bizVersion", 1);
        dynamicFields.put("logId", "LOG_ID_001");

        detail.setDynamicFields(JSONObject.toJSONString(dynamicFields));
        return detail;
    }

    /**
     * 构建已存在的 ClsTermLogPo
     */
    private ClsTermLogPo buildExistingTermLog() {
        ClsTermLogPo termLog = new ClsTermLogPo();
        termLog.setId(1L);
        termLog.setUid("test_uid_123");
        termLog.setTermId("TERM_001");
        termLog.setBillNo("BILL_001");
        termLog.setTermNo(1);
        termLog.setAdjustId("ADJUST_001");
        termLog.setAdjustType("REPAY");
        termLog.setLogUnionId("LOG_UNION_001");
        termLog.setPreTermStatus("UNPAID");
        termLog.setPostTermStatus("UNPAID");
        termLog.setRepayScene("NORMAL");
        termLog.setOverdueDays(0);
        termLog.setPreOrigSchdPrin(10000);
        termLog.setPostOrigSchdPrin(10000);
        termLog.setPrePaidPrin(0);
        termLog.setPostPaidPrin(5000);
        termLog.setTermRepayAmt(5000);
        termLog.setBizVersion(1);
        termLog.setCreatedAt(new Date());
        termLog.setUpdatedAt(new Date());
        return termLog;
    }
}
