package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.bankgateway.common.constant.boc.AssetType;
import cn.caijiajia.bankgateway.common.req.ApplyCreditReq;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.impl.CommonCreditAccountService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author huanghonggui
 */

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("local")
@RunWith(SpringRunner.class)
@Slf4j
@Ignore
public class CommonCreditAccountServiceTest {

    @Autowired
    private CommonCreditAccountService commonCreditAccountService;

    @Test
    public void testApplyCredit() {
        ParameterThreadLocal.setUid("a9e1c1a4-502d-4fe5-86f8-4c405a524e21");
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YXHFUND.name());
        ApplyCreditReq applyCreditReq = ApplyCreditReq.builder().bankEnum(BankEnum.YXHFUND).uid("a9e1c1a4-502d-4fe5-86f8-4c405a524e21").assetId(AssetType.YXHFUND).build();
        commonCreditAccountService.applyCredit(applyCreditReq);
    }
}
