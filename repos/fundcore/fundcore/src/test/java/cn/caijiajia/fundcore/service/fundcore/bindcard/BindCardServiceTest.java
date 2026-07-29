package cn.caijiajia.fundcore.service.fundcore.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.bo.common.TryBindCardResult;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class BindCardServiceTest extends BaseMockTest {

    @InjectMocks
    BindCardService service;
    @Mock
    private CommonConfigs commonConfigs;
    @Mock
    private ValidationLogService validationLogService;


    @Test
    public void alreadyBindCard() {
        TryBindCardReq tryBindCardReq = new TryBindCardReq();
        tryBindCardReq.setUid("1111");
        tryBindCardReq.setBank("SRCBANK");
        tryBindCardReq.setCardNo("1111");
        when(validationLogService.queryValidationLog(anyString(),anyString())).thenReturn(null);
        service.alreadyBindCard(tryBindCardReq);
    }

    @Test
    public void testAlreadyBindCard() {
        ConfirmBindCardReq req = new ConfirmBindCardReq();
        req.setUid("1111");
        req.setBank("SRCBANK");
        req.setCardNo("1111");
        when(validationLogService.queryValidationLog(anyString(),anyString())).thenReturn(null);
        service.alreadyBindCard(req);
    }

    @Test
    public void buildTryBindCardResp() {
        String bizSerial = "1111";
        TryBindCardReq tryBindCardReq = new TryBindCardReq();
        tryBindCardReq.setUid("1111");
        tryBindCardReq.setBank("SRCBANK");
        tryBindCardReq.setCardNo("1111");
        TryBindCardResult tryBindCardResult = new TryBindCardResult();
        tryBindCardResult.setStatus(StatusEnum.SUCCESS);
        tryBindCardResult.setFundSend(true);

        when(configs.getPreLendBindCardCheck()).thenReturn(Arrays.asList(BankEnum.SRCBANK.name()));

        doNothing().when(validationLogService).insertOrUpdateValidationLog(any(), any());
        service.buildTryBindCardResp(bizSerial, tryBindCardReq, tryBindCardResult);
    }

    @Test
    public void buildTryBindCardResp2() {
        String bizSerial = "1111";
        TryBindCardReq tryBindCardReq = new TryBindCardReq();
        tryBindCardReq.setUid("1111");
        tryBindCardReq.setBank("SRCBANK1");
        tryBindCardReq.setCardNo("1111");
        TryBindCardResult tryBindCardResult = new TryBindCardResult();
        tryBindCardResult.setStatus(StatusEnum.FAIL);
        tryBindCardResult.setFundSend(true);

        when(configs.getPreLendBindCardCheck()).thenReturn(Arrays.asList(BankEnum.SRCBANK.name()));

        doNothing().when(validationLogService).insertOrUpdateValidationLog(any(), any());
        doNothing().when(transLogService).insertTransLog(any());
        service.buildTryBindCardResp(bizSerial, tryBindCardReq, tryBindCardResult);
    }

    @Test
    public void buildConfirmBindCardResp() {
        String bizSerial = "CH111";
        ConfirmBindCardResult result = new ConfirmBindCardResult();
        result.setStatus(StatusEnum.SUCCESS);
        ValidationLog vLog = new ValidationLog();
        when(commonConfigs.getConfirmCardNotFillMsgBanks()).thenReturn(Arrays.asList(DbKeyThreadlocalStore.getBankThreadLocal()));
        doNothing().when(validationLogService).updateValidationLogStatusSuccess(any(), any());
        service.buildConfirmBindCardResp(bizSerial, result, vLog);
    }


    @Test
    public void buildConfirmBindCardResp2() {
        String bizSerial = "CH111";
        ConfirmBindCardResult result = new ConfirmBindCardResult();
        result.setStatus(StatusEnum.FAIL);
        doNothing().when(transLogService).insertTransLog(any());
        ValidationLog vLog = new ValidationLog();
        service.buildConfirmBindCardResp(bizSerial, result, vLog);
    }

    @Test
    public void buildRepayNeedSendSms() {
        TryBindCardResult tryBindCardResult = new TryBindCardResult();
        tryBindCardResult.setStatus(StatusEnum.FAIL);
        tryBindCardResult.setFundSend(true);
        service.buildRepayNeedSendSms(tryBindCardResult);
    }
}