package cn.sunline.service.manager;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.StmtSetupConfig;
import cn.sunline.cls.base.facility.manager.ContractManager;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.common.service.structure.SystemStatus;
import cn.sunline.service.PowerMockBaseTest;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.text.SimpleDateFormat;
import java.util.Date;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2023/12/22.
 */
public class ContractManagerTest extends PowerMockBaseTest {

    @InjectMocks
    private ContractManager contractManager;
    @Mock
    private LoanCoreAppConfig loanCoreAppConfig;
    @Mock
    private SystemStatusService statusService;

    @Test
    public void getStmtDayPairTest() throws Exception {
        // 正常场景
        final StmtSetupConfig stmtSetupConfig = new StmtSetupConfig();
        stmtSetupConfig.setPmtDueDayRuleNew(true);
        stmtSetupConfig.setStmtDay(13);
        stmtSetupConfig.setProductGroupCd("DCP_GROUP");
        when(loanCoreAppConfig, "getStmtSetupConfigs").thenReturn(Lists.newArrayList(stmtSetupConfig));
        final SystemStatus systemStatus = new SystemStatus(new Date(), new Date(), new Date());
        when(statusService, "getSystemStatus").thenReturn(systemStatus);
        final ClsLoanAcct clsLoanAcct = new ClsLoanAcct();
        clsLoanAcct.setProductGroupCd("DCP_GROUP");
        contractManager.getStmtDayPair(clsLoanAcct, 1, 10);

        // 月末
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
        systemStatus.setBizDate(format.parse("20231229"));
        contractManager.getStmtDayPair(clsLoanAcct, 1, 10);
        // 灰度内
        StmtSetupConfig.MonthEndConfig monthEndConfig = new StmtSetupConfig.MonthEndConfig();
        monthEndConfig.setUidPrefix(Lists.newArrayList("0"));
        monthEndConfig.setPmtDueDay(7);
        clsLoanAcct.setUid("08dwadwadwadwa");
        stmtSetupConfig.setMonthEndConfigs(Lists.newArrayList(monthEndConfig));
        contractManager.getStmtDayPair(clsLoanAcct, 1, 10);

        // stmtDay配置异常
        stmtSetupConfig.setStmtDay(-1);
        contractManager.getStmtDayPair(clsLoanAcct, 1, 10);
        stmtSetupConfig.setStmtDay(16);
        contractManager.getStmtDayPair(clsLoanAcct, 1, 10);


    }
}
