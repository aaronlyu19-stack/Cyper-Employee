package cn.caijiajia.fundcore.service.fundcore.contract;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.contract.FixContractDpBo;
import cn.caijiajia.fundcore.service.fundcore.contract.fix.FixContractByDpService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class FixContractByDpServiceTest extends BaseTest {

    @Autowired
    private FixContractByDpService fixContractByDpService;

    @Test
    public void testFixContract() {
        FixContractDpBo fixContractDpBo = new FixContractDpBo();
        fixContractDpBo.setOssBucket("lattebank-bankgateway-sit");
        fixContractDpBo.setOssPath("1000/20240423_2");
        fixContractDpBo.setFixType("FILE_GW_TRANSFER");
        fixContractByDpService.fixContract(fixContractDpBo);
    }

}
