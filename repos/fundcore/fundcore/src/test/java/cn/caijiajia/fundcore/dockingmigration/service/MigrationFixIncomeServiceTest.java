package cn.caijiajia.fundcore.dockingmigration.service;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.dockingmigration.bo.MigrationFixIncomeContext;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Ignore
public class MigrationFixIncomeServiceTest extends BaseTest {

    @Autowired
    private MigrationFixIncomeService migrationFixIncomeService;

    @Test
    public void testFixIncome() {
        MigrationFixIncomeContext migrationFixIncomeContext = new MigrationFixIncomeContext();
        migrationFixIncomeContext.setBank(BankEnum.NJCB.name());
        Map<String, List<String>> order2StageNoList = new HashMap<>();
        order2StageNoList.put("CH202206281000094", null);
        migrationFixIncomeContext.setOrder2StageNoList(order2StageNoList);
        DbKeyThreadlocalStore.setBankThreadLocal(migrationFixIncomeContext.getBank());
        migrationFixIncomeService.fixIncome(migrationFixIncomeContext);
        DbKeyThreadlocalStore.clearBankThreadLocal();
    }
}
