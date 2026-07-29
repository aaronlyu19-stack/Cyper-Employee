package cn.caijiajia.fundcore.service.fundcore.esign.push;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.config.groovy.GroovyScriptContentConfigs;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.context.ApplicationContext;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ESignMsgSendCompositeServiceTest extends BaseMockTest {

    @InjectMocks
    private ESignMsgSendCompositeService eSignMsgSendCompositeService;
    @Mock
    private Map<String, IESignMsgSendService> services;
    @Mock
    private ESignProducer eSignProducer;
    @Mock
    private ESignConfigs eSignConfigs;
    @Mock
    private ContractLogService contractLogServices;
    @Mock
    private ApplicationContext applicationContext;
    @Mock
    private GroovyScriptContentConfigs groovyScriptContentConfigs;

    @Before
    public void init() {


    }

    @Test
    public void testPushESignMsg() {
        Map<String, EsignConfig.BankEsignInfo> eSignInfos = new HashMap<>();
        EsignConfig.BankEsignInfo esignInfo = new EsignConfig.BankEsignInfo();
        esignInfo.setAssembleClassName("tmpClass");
        eSignInfos.put("contract_tmp_id", esignInfo);
        when(eSignConfigs.getESignInfos()).thenReturn(eSignInfos);

        when(services.get(any())).thenReturn(new IESignMsgSendService() {
            @Override
            public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
                return new EsignMsg();
            }
        });

        Map<String, List<String>> scriptOpenedBankMap = new HashMap<>();
        when(groovyScriptContentConfigs.getGroovyScriptOpenedBankMap()).thenReturn(scriptOpenedBankMap);

        doNothing().when(contractLogServices).batchInsert(anyList());
        doNothing().when(eSignProducer).sendESignMessage(anyList());
        doNothing().when(applicationContext).publishEvent(any());

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YILLION.name());
        LendForm lendForm = LendForm.builder()
                .stageOrderNo("BT202007021000014")
                .build();
        lendForm.setUid("6cab2695-a72a-4d47-9eff-6f927666bd90");
        eSignMsgSendCompositeService.pushESignMsg(Arrays.asList("contract_tmp_id"), LendTransBo.builder()
                .lendForm(lendForm)
                .build());
    }

    @Test
    public void testPushESignMsgWithoutDb() {

        Map<String, EsignConfig.BankEsignInfo> eSignInfos = new HashMap<>();
        EsignConfig.BankEsignInfo esignInfo = new EsignConfig.BankEsignInfo();
        esignInfo.setAssembleClassName("tmpClass");
        eSignInfos.put("contract_tmp_id", esignInfo);
        when(eSignConfigs.getESignInfos()).thenReturn(eSignInfos);

        when(services.get(any())).thenReturn(new IESignMsgSendService() {
            @Override
            public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
                return new EsignMsg();
            }
        });

        Map<String, List<String>> scriptOpenedBankMap = new HashMap<>();
        when(groovyScriptContentConfigs.getGroovyScriptOpenedBankMap()).thenReturn(scriptOpenedBankMap);

        doNothing().when(applicationContext).publishEvent(any());

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YILLION.name());
        LendForm lendForm = LendForm.builder()
                .stageOrderNo("BT202007021000014")
                .build();
        lendForm.setUid("6cab2695-a72a-4d47-9eff-6f927666bd90");
        eSignMsgSendCompositeService.pushESignMsgWithoutDb(Arrays.asList("contract_tmp_id"), LendTransBo.builder()
                .lendForm(lendForm)
                .build());
    }


    @Test
    public void testTestPushESignMsgWithoutDb() {

        Map<String, EsignConfig.BankEsignInfo> eSignInfos = new HashMap<>();
        EsignConfig.BankEsignInfo esignInfo = new EsignConfig.BankEsignInfo();
        esignInfo.setAssembleClassName("tmpClass");
        eSignInfos.put("contract_tmp_id", esignInfo);
        when(eSignConfigs.getESignInfos()).thenReturn(eSignInfos);

        when(services.get(any())).thenReturn(new IESignMsgSendService() {
            @Override
            public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
                return new EsignMsg();
            }
        });

        Map<String, List<String>> scriptOpenedBankMap = new HashMap<>();
        scriptOpenedBankMap.put(BankEnum.YILLION.name(), Arrays.asList("esignMsg"));
        when(groovyScriptContentConfigs.getGroovyScriptOpenedBankMap()).thenReturn(scriptOpenedBankMap);

        doNothing().when(eSignProducer).sendESignMessage(anyList());

        doNothing().when(applicationContext).publishEvent(any());

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YILLION.name());
        LendForm lendForm = LendForm.builder()
                .stageOrderNo("BT202007021000014")
                .build();
        lendForm.setUid("6cab2695-a72a-4d47-9eff-6f927666bd90");

        ContractLog contractLog = new ContractLog();
        contractLog.setContractName("contract_tmp_id");
        eSignMsgSendCompositeService.pushESignMsgWithoutDb(Arrays.asList("contract_tmp_id"), LendTransBo.builder()
                .lendForm(lendForm)
                .build(),Arrays.asList(contractLog));
    }
}