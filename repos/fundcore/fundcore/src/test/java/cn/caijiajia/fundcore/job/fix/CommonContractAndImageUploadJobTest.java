package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.fundcorebo.CommonContractAndImageBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class CommonContractAndImageUploadJobTest extends BaseTest {

    @Autowired
    private CommonContractAndImageUploadJob commonContractAndImageUploadJob;

    @Test
    public void testExecute() {
        CommonContractAndImageBo commonContractAndImageBo = new CommonContractAndImageBo();
        commonContractAndImageBo.setBank(BankEnum.BQDBANK.name());
        commonContractAndImageBo.setOssPath("fix/bqdfix");
        commonContractAndImageUploadJob.execute(JSONObject.toJSONString(commonContractAndImageBo));

    }
}
