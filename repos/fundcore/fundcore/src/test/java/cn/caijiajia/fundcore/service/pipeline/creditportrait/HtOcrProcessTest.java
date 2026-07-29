package cn.caijiajia.fundcore.service.pipeline.creditportrait;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class HtOcrProcessTest extends BaseTest {

    @Autowired
    private HtOcrProcess htOcrProcess;

    @Test
    public void testGetFileTransferProcess() throws Exception {
        LendForm build = LendForm.builder().build();
        build.setUid("8033f0e7-7e48-4aad-bc5e-78f0773509ec");
        htOcrProcess.getFileTransferProcess(LendTransBo.builder().bank(BankEnum.HTBANK.name()).lendForm(build).build());
    }
}
