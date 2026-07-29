package cn.caijiajia.channelcore.components.service.lend;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.channelcore.components.common.BizFlowCommonExeService;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.*;
import cn.caijiajia.channelcore.components.integration.contract.ContractProxy;
import cn.caijiajia.channelcore.components.integration.tradeengine.TradeEngineProxy;
import cn.caijiajia.channelcore.components.service.file.FileIntegrationService;
import cn.caijiajia.channelcore.constants.channelfront.BizFact;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.ContractStatusEnum;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.channelcore.vo.TrialStageOrderVO;
import cn.hutool.core.util.EnumUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.swing.text.html.Option;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createCallbackProcessResult;
import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createPausedProcessResult;
import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;

/**
 * @Author: Xia Yu
 * @Description: 授信通用服务
 * @Date:Create: in 2024/8/26 09:54
 */
@Service
@Slf4j
@Setter
public class LendIntegrationService {
    @Resource
    private BizFlowCommonExeService bizFlowCommonExeService;

    @Autowired
    private FileIntegrationService fileIntegrationService;

    @Autowired
    private TradeEngineProxy tradeEngineProxy;

    @Autowired
    private LendConverter lendConverter;

    @Autowired
    private LendDbService lendDbService;

    @Autowired
    private ContractProxy contractProxy;
    @Autowired
    private LendParamEnhanceService lendParamEnhanceService;





    public LendApplyInfoBo getLendResult(LendApplyInfoBo lendApplyInfoBo) {
        return queryLendResult(lendApplyInfoBo);
    }


    /**
     * 获取授信申请结果
     * @param lendApplyInfoBo
     * @return 授信申请状态
     */
    public LendApplyResp getApplyResultStatus(LendApplyInfoBo lendApplyInfoBo) {
        // 查询结果
        return tradeEngineProxy.queryLendApplyResult(lendApplyInfoBo);
    }


    
    

    public ProcessResult handleLendResult(LendApplyInfoBo lendApplyInfoBo) {
        LendSubmitStatusEnum submitStatus = lendApplyInfoBo.getSubmitStatus();
        if (!LendSubmitStatusEnum.isLendFinalStatus(submitStatus)) {
            return createPausedProcessResult(ChannelBusinessErrorEnum.LEND_SUBMIT_HANDLE.getMsg());
        }
        // 更新结果
        lendDbService.updateLendOrderInfoStatus(lendApplyInfoBo.getOrderNo(), lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getChannel(), null, submitStatus, null, null);
        return createSuccessProcessResult();
    }

    /**
     * 查询授信申请结果
     * @param lendApplyInfoBo lendApplyInfoBo
     * @return LendApplyInfoBo
     */
    public LendApplyInfoBo queryLendResult(LendApplyInfoBo lendApplyInfoBo) {
        LendOrderExt lendOrderExt = lendDbService.findLendOrderExtOneBySerial(lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getChannel());
        LendOrder lendOrder = lendDbService.findOneBySerial(lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getChannel());
        Checker.checkTrueThrowSeverException(lendOrder != null, ChannelBusinessErrorEnum.ORDER_NOT_EXIST);
        // 转换结果
        return lendConverter.convertQueryCreditResponse(lendApplyInfoBo, lendOrderExt, lendOrder);
    }


    /**
     * 借款同步协议
     * @param lendApplyInfoBo lendApplyInfoBo
     * @param syncAuditResultBO syncAuditResultBO
     * @param configBo configBo
     */
    @Transactional(transactionManager = "transactionManager")
    public void syncContract(LendApplyInfoBo lendApplyInfoBo, LendSyncAuditResultBO syncAuditResultBO, ChannelConfigBo configBo) {
        // 获取下载的文件
        List<FileInfoBo> fileList = fileIntegrationService.getContractInfoList(lendApplyInfoBo.getChannel(), syncAuditResultBO.getContractSnapshots());
        // 文件转存
        fileIntegrationService.sftpToOss(lendApplyInfoBo.getChannel(), lendApplyInfoBo.getUid(), lendApplyInfoBo.getOpenId(), lendApplyInfoBo.getLendSerial(), fileList, configBo);
        lendApplyInfoBo.setFileInfoBoList(fileList);
        if (CollectionUtils.isNotEmpty(fileList)) {
            // 协议同步
            contractProxy.syncContract(lendApplyInfoBo);
        }
        // 更新订单协议状态
        lendDbService.updateContractStatus(lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getChannel(), null, ContractStatusEnum.SYNC_SUCCESS);
    }

    public LendPlanInfoBo queryLendPlan(LendPlanInfoBo lendPlanInfoBo) {
        // 获取订单
        Checker.checkFalseThrowClientException(StringUtils.isAllBlank(lendPlanInfoBo.getLendSerial(), lendPlanInfoBo.getOrderNo()), ChannelBusinessErrorEnum.PARAM_ERROR, "订单号和流水号至少有一个非空");
        LendOrder lendOrder = lendDbService.findOneBySerial(lendPlanInfoBo.getLendSerial(), lendPlanInfoBo.getChannel(), lendPlanInfoBo.getUid(), lendPlanInfoBo.getOrderNo());
        Checker.checkTrueThrowSeverException(lendOrder != null, ChannelBusinessErrorEnum.ORDER_NOT_EXIST);
        lendPlanInfoBo.setUid(lendOrder.getUid());
        lendPlanInfoBo.setOrderNo(lendOrder.getOrderNo());
        lendPlanInfoBo.setLendSerial(lendOrder.getSerial());
        // 查询还款计划
        StageOrderBO stageOrder = tradeEngineProxy.queryLendPlan(lendPlanInfoBo);
        lendPlanInfoBo.setStageOrder(stageOrder);
        return lendPlanInfoBo;

    }

    /**
     * 试算服务
     * @param lendTrialBo
     * @return
     */
    public LendTrialBo lendTrial(LendTrialBo lendTrialBo){
        //bank和asset加强
        lendParamEnhanceService.enhanceBankAndAssetId(lendTrialBo.getJointLoan(), lendTrialBo.getChannel(), lendTrialBo.getAssetBank(), lendTrialBo.getAssetId(),
                (bank, asset) -> {
                    lendTrialBo.setAssetBank(bank);
                    lendTrialBo.setAssetId(asset);
                });
        //调用下游试算
        TrialStageOrderVO trialStageOrderVO = tradeEngineProxy.lendTrial(lendTrialBo);
        lendTrialBo.setTrialStageOrderVO(trialStageOrderVO);
        return lendTrialBo;
    }


}
