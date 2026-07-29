package cn.caijiajia.fundcore.service.recon.reconV2;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.reconv2.ReconInitiatorDto;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import cn.caijiajia.fundrecon.enums.ReconForceScene;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class FundStandardFileRecordServiceTest extends BaseTest {

    @Autowired
    private FundStandardFileRecordService standardFileRecordService;

    @Test
    public void testRecon() throws InterruptedException {
        ReconInitiatorDto reconInitiatorDto = new ReconInitiatorDto();
        reconInitiatorDto.setBank(BankEnum.AIBANK.name());
        reconInitiatorDto.setReconType(ReconFileType.LEND);
        reconInitiatorDto.setForceScene(ReconForceScene.ALL);
        reconInitiatorDto.setThreadNum(1);
        reconInitiatorDto.setReconOrderDate("2023-12-14");
        DbKeyThreadlocalStore.setBankThreadLocal(reconInitiatorDto.getBank());
        standardFileRecordService.recon(reconInitiatorDto);
        Thread.sleep(10000000);
    }
}
