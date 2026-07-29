package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.bankgateway.common.msg.CreditChangeMsg;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.credit.CreditChangeDto;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.OperationLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;

import javax.annotation.Resource;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class LightAssetCreditServiceTest extends BaseMockTest {

    @InjectMocks
    private LightAssetCreditService lightAssetCreditService;

    @Mock
    private OperationLogService operationLogService;

    @Mock
    private CommonConfigs commonConfigs;

    @Mock
    private RiskAccountEngineService riskAccountEngineService;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private CjjRabbitTemplate rabbitTemplate;
    @Mock
    FundConfigService fundConfigService;
    @Test
    public void testSaveLogAndNotify() {
        NotifyCreditChangeDto dto = NotifyCreditChangeDto.builder()
                .uid("cbc4f835-7643-4f3c-8826-812bec161cae")
                .limit(11)
                .creditStatus(CreditStatusEnum.SUCCESS.name())
                .accountStatus(cn.caijiajia.fundcore.enums.AccountStatusEnum.NORMAL)
                .build();
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.WLSKFUND.name());

        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());

        CreditInfo creditInfo = new CreditInfo();
        when(creditInfoService.queryCreditInfoByUid(anyString())).thenReturn(creditInfo);

        OperationLogDto operationLogDto = new OperationLogDto();
        operationLogDto.setValue("10");
        when(operationLogService.getOperationLog(anyString(), anyString()))
                .thenReturn(operationLogDto)
                .thenReturn(null)
                .thenReturn(null)
                .thenReturn(null);

        when(operationLogService.saveLog(any())).thenReturn(1);

        when(riskAccountEngineService.convertAccountStatus(any())).thenReturn(AccountStatusEnum.ACTIVE);
        doNothing().when(riskAccountEngineService).notifyCreditChange(any());
        lightAssetCreditService.saveLogAndNotify(dto);

    }

    @Test
    public void testSaveChangeRateLog() {
        CreditChangeDto dto = CreditChangeDto.builder()
                .uid("cbc4f835-7643-4f3c-8826-812bec161cae")
                .value(11).build();
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.WLSKFUND.name());

        CreditInfo creditInfo = new CreditInfo();
        when(creditInfoService.queryCreditInfoByUid(anyString())).thenReturn(creditInfo);

        OperationLogDto operationLogDto = new OperationLogDto();
        operationLogDto.setValue("10");
        when(operationLogService.getOperationLog(anyString(), anyString()))
                .thenReturn(operationLogDto)
                .thenReturn(null)
                .thenReturn(null)
                .thenReturn(null);

        when(operationLogService.saveLog(any())).thenReturn(1);

        when(riskAccountEngineService.convertAccountStatus(any())).thenReturn(AccountStatusEnum.ACTIVE);

        doNothing().when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(CreditChangeMsg.class));
        when(fundConfigService.ifLightAsset(anyString())).thenReturn(true);
        lightAssetCreditService.saveChangeRateLog(dto);

    }

    @Test
    public void testGetLightAssetRate() {
        String uid = "11111111";
        String bank = BankEnum.WLSKFUND.name();
        when(operationLogService.getOperationLog(anyString(),anyString())).thenReturn(null);
        CreditInfo creditInfo = new CreditInfo();
        creditInfo.setFundInterestRate(new BigDecimal("0.13"));
        when(creditInfoService.queryCreditInfoByUid(anyString())).thenReturn(creditInfo);

        when(operationLogService.saveLog(any())).thenReturn(1);
        when(riskAccountEngineService.convertAccountStatus(any())).thenReturn(AccountStatusEnum.ACTIVE);
        doNothing().when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(CreditChangeMsg.class));
        lightAssetCreditService.getLightAssetRate(uid,bank);

    }

    @Test
    public void testGetLightAssetLimit() {
        String uid = "11111111";
        String bank = BankEnum.WLSKFUND.name();
        when(operationLogService.getOperationLog(anyString(),anyString())).thenReturn(null);
        CreditInfo creditInfo = new CreditInfo();
        creditInfo.setFundInterestRate(new BigDecimal("0.13"));
        when(creditInfoService.queryCreditInfoByUid(anyString())).thenReturn(creditInfo);

        when(operationLogService.saveLog(any())).thenReturn(1);
        when(riskAccountEngineService.convertAccountStatus(any())).thenReturn(AccountStatusEnum.ACTIVE);
        doNothing().when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(CreditChangeMsg.class));
        lightAssetCreditService.getLightAssetLimit(uid,bank);

    }
}