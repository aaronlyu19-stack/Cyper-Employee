package cn.caijiajia.accountingoperation;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.domain.OverFlowPaymentExample;
import cn.caijiajia.accountingoperation.job.GetBankFlowToChargeUpJob;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import cn.caijiajia.accountingoperation.service.ReconciliationService;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.accountregulation.AccountRegulation;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Map;

@Ignore
public class ReconciliationTest extends BaseTest {

    @Autowired
    private ReconciliationService reconciliationService;
    @Autowired
    private Configs configs;
    @Autowired
    private GetBankFlowToChargeUpJob getBankFlowToChargeUpJob;

    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;

    @Ignore
    @Test
    public void test2() throws IOException {

        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria()
                .andIdEqualTo(499)
                .andStatusEqualTo(ChargeUpStatusEnum.CHARGING_UP.name());
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGE_UP_DOING.name());
        int num = overFlowPaymentMapper.updateByExampleSelective(overFlowPayment, example);
        getBankFlowToChargeUpJob.execute(null);
        Map<String, AccountRegulation> accountRegulationMap = configs.getAccountRegulationMap();
        //reconciliationService.chargeOffReconciliation();
        System.out.println("");
    }

    @Ignore
    @Test
    public void test1() throws IOException {
        FileInputStream fileInputStream = new FileInputStream(new File("/Users/maxinyu/Desktop/挂销账-0505.xlsx"));
        MultipartFile multipartFile = new MockMultipartFile("挂销账-0505.xlsx","挂销账-0505.xlsx","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", fileInputStream);

        reconciliationService.uploadOnlineBankStatements(multipartFile,"759771a7-868c-4448-a7d7-f69b57588bf7");

    }

}
