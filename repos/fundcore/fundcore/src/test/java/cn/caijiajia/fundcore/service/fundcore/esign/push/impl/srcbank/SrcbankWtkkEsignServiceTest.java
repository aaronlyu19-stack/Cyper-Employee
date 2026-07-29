package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.srcbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class SrcbankWtkkEsignServiceTest extends BaseMockTest {

    @InjectMocks
    private SrcbankWtkkEsignService service;

    @Mock
    private ObtainUserInfoService obtainUserInfoService;

    @Mock
    private ValidationLogService validationLogService;

    @Test
    public void test() {

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SRCBANK.name());

        when(obtainUserInfoService.getUserInfo(any())).thenReturn(new UserApplyInfoResp());
        when(validationLogService.querySuccessValidationLog(any())).thenReturn(new ValidationLog());
        LendTransBo lendTransBo = JSON.toJavaObject(JSON.parseObject("{\"bank\":\"SRCBANK\",\"bizSupport\":\"CONFIRM_BIND_CARD\",\"eSignInterfaceIds\":[\"srcbank.wktt.contract\"],\"fixEsignFlag\":false,\"insideReject\":false,\"lendForm\":{\"bank\":\"SRCBANK\",\"debitCardNo\":\"6217***15\",\"stageOrderNo\":\"6217***15_466245\",\"uid\":\"1849e87f-6917-42e8-a847-5bec09130893\"},\"rawContent\":\"6217***15_466245\",\"rechargeDt\":1635313193126,\"stageOrderNo\":\"6217***15_466245\",\"uid\":\"1849e87f-6917-42e8-a847-5bec09130893\",\"warnTime\":2}"), LendTransBo.class);
        LendForm lendForm = new LendForm();
        lendForm.setDebitCardNo("11111");
        lendForm.setUid("111111");
        lendTransBo.setLendForm(lendForm);
        service.param(null, lendTransBo
                , new HashMap<>());
    }

}