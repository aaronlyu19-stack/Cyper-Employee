package cn.caijiajia.fundcore.service.repair.contract;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class SpdBankLendContractRepairServiceTest extends BaseTest {

    @Autowired
    private SpdBankLendContractRepairService spdBankLendContractRepairService;


    @Test
    public void testRepair() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SPDBANK.name());
        spdBankLendContractRepairService.repair("CH202304061000056,CH202304061000055");

    }
}
