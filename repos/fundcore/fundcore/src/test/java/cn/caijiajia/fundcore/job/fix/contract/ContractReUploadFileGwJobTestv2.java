package cn.caijiajia.fundcore.job.fix.contract;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.job.ContractReUploadFileGwBo;
import cn.caijiajia.fundcore.service.fundcore.esign.fix.ContractReUploadFileGwHandler;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import junit.framework.TestCase;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;

@Ignore
public class ContractReUploadFileGwJobTestv2 extends BaseTest {


    @Autowired
    private ContractReUploadFileGwHandler contractReUploadFileGwHandler;

    @Test
    public void testAsyncHandleData() {
        ContractReUploadFileGwBo contractReUploadFileGwBo = new ContractReUploadFileGwBo();
        contractReUploadFileGwBo.setBank(BankEnum.HTBANK.name());
        contractReUploadFileGwBo.setContractNames(Arrays.asList("htyh_wtdbhtzsph", "htyh_grwtdbht", "htyh_cns"));
        contractReUploadFileGwBo.setContractSerialList(Arrays.asList("AS202305291000021",
                "AS202210041183873",
                "AS202210041184192",
                "CH202210051179692",
                "CH202210061198429",
                "CH202210081208115",
                "CH202210081208351",
                "CH202210081207908",
                "CH202210081208214",
                "AS202210081208547",
                "AS202302201234345",
                "CH202302201234351"));
        contractReUploadFileGwHandler.asyncHandleData(JSONObject.toJSONString(contractReUploadFileGwBo));
    }
}
