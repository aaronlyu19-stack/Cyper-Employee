package cn.caijiajia.channelcore.components.bizflow.lend.submit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendContext;
import cn.caijiajia.channelcore.components.domain.lend.LendSyncAuditResultBO;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.components.service.lend.LendIntegrationService;
import cn.caijiajia.channelcore.constants.channelfront.BizFact;
import cn.caijiajia.channelcore.constants.enums.ContractStatusEnum;
import cn.caijiajia.channelcore.utils.FactsUtils;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 功能描述：借款协议处理
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class HandleContractProcess extends BaseProcess<LendContext> {

    @Autowired
    private LendIntegrationService lendIntegrationService;

    @Autowired
    private LendDbService lendDbService;
    @Override
    public String getName() {
        return "借款协议处理";
    }

    /**
     * 借款协议处理
     * @param processContext 流程上下文
     * @param context   提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<LendContext> processContext, LendContext context) {
        try {
            log.info("开始处理借款协议");
            LendApplyInfoBo lendApplyInfoBo = context.getLendApplyInfoBo();
            // 获取订单协议回灌状态
            ContractStatusEnum contractStatusEnum = lendDbService.getContractStatusEnum(lendApplyInfoBo.getChannel(), lendApplyInfoBo.getLendSerial());
            // 协议同步处理
            LendSyncAuditResultBO syncAuditResultBO = getLendSyncAuditResultBO(lendApplyInfoBo, processContext);
            return handleContractStatus(contractStatusEnum, lendApplyInfoBo, syncAuditResultBO, context.getConfigBo());
        } catch (Exception e) {
            return createCallbackProcessResult("等待同步借款协议回调失败：" + e.getMessage());
        }

    }


    private ProcessResult handleContractStatus(ContractStatusEnum contractStatusEnum, LendApplyInfoBo lendApplyInfoBo, LendSyncAuditResultBO syncAuditResultBO, ChannelConfigBo configBo) {
        if (contractStatusEnum == ContractStatusEnum.NOT_SUBMIT) {
            return createCallbackProcessResult("等待同步借款协议回调");
        }
        lendIntegrationService.syncContract(lendApplyInfoBo, syncAuditResultBO, configBo);
        return createSuccessProcessResult();
    }

    private LendSyncAuditResultBO getLendSyncAuditResultBO(LendApplyInfoBo lendApplyInfoBo, ProcessContext<LendContext> processContext) {
        LendSyncAuditResultBO syncAuditResultBO = lendApplyInfoBo.getLendSyncAuditResultBO();
        if (syncAuditResultBO == null) {
            syncAuditResultBO = FactsUtils.getFactsObj(processContext.getFacts(), BizFact.SYNC_RESULT_REQUEST.getCode(), new TypeToken<LendSyncAuditResultBO>() {
            });
            lendApplyInfoBo.setLendSyncAuditResultBO(syncAuditResultBO);
        }
        return syncAuditResultBO;
    }


}
