package cn.caijiajia.fundcore.job.fix.contract;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.job.ContractReUploadFileGwBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.fix.ContractReUploadFileGwHandler;
import cn.caijiajia.fundcore.service.fundcore.esign.transfer.ESignTransferCompositeService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.core.task.TaskExecutor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ContractReUploadFileGwJobTest extends BaseMockTest {

    @InjectMocks
    private ContractReUploadFileGwJob contractReUploadFileGwJob;
    @InjectMocks
    private ContractReUploadFileGwHandler contractReUploadFileGwHandler;

    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private ContractLogService contractLogService;
    @Mock
    private ESignConfigs eSignConfigs;
    @Mock
    private Configs configs;
    @Mock
    private RedisSerivce redisSerivce;
    @Mock
    private StageOrderService stageOrderService;
    @Mock
    private ESignTransferCompositeService eSignTransferCompositeService;
    @Mock
    protected TaskExecutor taskExecutor;

    @Before
    public void before() {
        Map<String, EsignConfig.BankEsignInfo> bankEsignInfoHashMap = new HashMap<>();
        EsignConfig.BankEsignInfo esignInfo = new EsignConfig.BankEsignInfo();
        esignInfo.setTemplateCode("contract");
        bankEsignInfoHashMap.put("SRCBANK", esignInfo);
        when(eSignConfigs.getESignInfos()).thenReturn(bankEsignInfoHashMap);
        when(configs.getContractUploadBsKey()).thenReturn(new HashMap<>());
    }

    @Test
    public void test() {
        Mockito.doNothing().when(taskExecutor).execute(any());
        contractReUploadFileGwJob.execute("{\"bank\":\"SRCBANK\",\"contractNames\":[\"shnsyh_grzxsqs\",\"shnsyh_grxxcxjsqs\"],\"createdAt\":\"20220117\",\"ifCache\":1,\"limit\":10,\"startId\":0,\"count\":10}");
    }


    @Test
    public void asyncHandleDataByDate() {
        ContractLog contractLog = new ContractLog();
        contractLog.setContractName("contract");
        contractLog.setContractSerial("BT11111");
        contractLog.setId(1);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo(contractLog.getContractSerial());
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        when(contractLogService.countSuccessContractLog(anyList(), any(), any())).thenReturn(1);
        when(contractLogService.querySuccessContractLog(anyList(), anyInt(), any(),anyInt(),anyInt())).thenReturn(Arrays.asList(contractLog));
        FileTransferNode transferNode = new FileTransferNode();
        when(eSignTransferCompositeService.transfer(any())).thenReturn(transferNode);

        doNothing().when(bizFlowFactory).createBizFlow(any(), any(), any(), any());
        ContractReUploadFileGwBo contractReUploadFileGwBo = new ContractReUploadFileGwBo();
        contractReUploadFileGwBo.setBank(BankEnum.SRCBANK.name());
        contractReUploadFileGwBo.setContractNames(Arrays.asList(contractLog.getContractName()));

        contractReUploadFileGwHandler.asyncHandleData(JSON.toJSONString(contractReUploadFileGwBo));


    }

    @Test
    public void asyncHandleDataBySerial() {
        ContractLog contractLog = new ContractLog();
        contractLog.setContractName("contract");
        contractLog.setContractSerial("BT11111");
        contractLog.setId(1);
        when(contractLogService.selectByOrderNoAndTemplateCodes(any(), anyList())).thenReturn(Arrays.asList(contractLog));
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo(contractLog.getContractSerial());
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        FileTransferNode transferNode = new FileTransferNode();
        when(eSignTransferCompositeService.transfer(any())).thenReturn(transferNode);

        doNothing().when(bizFlowFactory).createBizFlow(any(), any(), any(), any());

        when(contractLogService.selectByOrderNoAndTemplateCodes(any(), anyList())).thenReturn(Arrays.asList(contractLog));
        ContractReUploadFileGwBo serialBo = new ContractReUploadFileGwBo();
        serialBo.setBank(BankEnum.SRCBANK.name());
        serialBo.setContractNames(Arrays.asList(contractLog.getContractName()));
        serialBo.setContractSerialList(Arrays.asList(contractLog.getContractSerial()));
        contractReUploadFileGwHandler.asyncHandleData(JSON.toJSONString(serialBo));

    }
}