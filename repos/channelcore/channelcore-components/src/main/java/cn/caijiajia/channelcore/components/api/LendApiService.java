package cn.caijiajia.channelcore.components.api;


import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.components.common.BizFlowCommonExeService;
import cn.caijiajia.channelcore.components.common.LockUtil;
import cn.caijiajia.channelcore.components.config.Configs;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.*;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.lend.LendCheckService;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.components.service.lend.LendIntegrationService;
import cn.caijiajia.channelcore.constants.channelfront.BizFact;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.ContractStatusEnum;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.constants.enums.ScenePeriod;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.req.GetLendResultRequest;
import cn.caijiajia.channelcore.resp.LendResultResponse;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.channelcore.vo.SubStageOrderVO;
import cn.hutool.core.util.EnumUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 借款组件服务
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Slf4j
@Service
@Setter
public class LendApiService {

    @Autowired
    private LendIntegrationService lendIntegrationService;

    @Resource
    private BizFlowCommonExeService bizFlowCommonExeService;
    @Autowired
    private LendCheckService lendCheckService;

    @Autowired
    private LendDbService lendDbService;

    @Resource
    private ConfigIntegrationService configIntegrationService;

    @Resource
    private Configs configs;

    /**
     * 借款申请
     *
     * @param lendApplyInfoBo 借款申请
     * @return 借款申请
     */
    public LendApplyInfoBo lendSubmit(LendApplyInfoBo lendApplyInfoBo) {
        String lockKey = LockUtil.getLockKey(BizSceneEnum.LEND, lendApplyInfoBo.getLendSerial());
        return LockUtil.lock(lockKey, () -> handleApplySubmit(lendApplyInfoBo));
    }

    private LendApplyInfoBo handleApplySubmit(LendApplyInfoBo lendApplyInfoBo) {
        // 业务校验（幂等）
        lendCheckService.checkApply(lendApplyInfoBo);
        // 执行业务流程处理，申请处理
        BizflowResp<LendContext> bizContextBizflowResp = runBizFlow(lendApplyInfoBo);
        // 结果处理（对象的转换、异常的转换、统一的code）
        return handleBizFlowRes(bizContextBizflowResp);
    }

    private BizflowResp<LendContext> runBizFlow(LendApplyInfoBo lendApplyInfoBo) {
        LendContext lendContext = new LendContext();
        lendContext.setOpenId(lendApplyInfoBo.getOpenId());
        lendContext.setUid(lendApplyInfoBo.getUid());
        lendContext.setChannel(lendApplyInfoBo.getChannel());
        lendContext.setLendApplyInfoBo(lendApplyInfoBo);
        Map<String, Object> facts = new HashMap<>();
        facts.put(BizFact.TRADE_MODE.getCode(), lendApplyInfoBo.getUserLendInfo().getTradeModel());
        return bizFlowCommonExeService.runBizFlowV5(BizSceneEnum.LEND, lendApplyInfoBo.getBizKey(), lendContext, facts);

    }

    private LendApplyInfoBo handleBizFlowRes(BizflowResp<LendContext> bizflowResp) {
        if (bizflowResp == null) {
            return null;
        }
        Checker.checkTrueThrowSeverException(BizFlowStatus.SUCCESS.equals(bizflowResp.getResult()),
                ChannelBusinessErrorEnum.SERVICE_ERROR, bizflowResp.getMessage());
        return bizflowResp.getRequestParam().getLendApplyInfoBo();

    }

    /**
     * 借款结果同步
     *
     * @param lendApplyInfoBo 借款结果同步
     * @return 借款结果同步
     */
    @Transactional(transactionManager = "transactionManager")
    public LendApplyInfoBo lendAuditSync(LendApplyInfoBo lendApplyInfoBo) {
        String lockKey = LockUtil.getLockKey(BizSceneEnum.LEND_AUDIT_RESULT_SYNC, lendApplyInfoBo.getLendSerial());
        return LockUtil.lock(lockKey, () -> handleSyncAuditResult(lendApplyInfoBo));
    }

    /**
     * 同步授信申请
     *
     * @param lendApplyInfoBo creditApplyInfoBo
     * @return CreditApplyInfoBo
     */
    public LendApplyInfoBo handleSyncAuditResult(LendApplyInfoBo lendApplyInfoBo) {
        LendSyncAuditResultBO syncAuditResultBO = lendApplyInfoBo.getLendSyncAuditResultBO();
        BizSceneEnum bizSceneEnum = syncAuditResultBO.getBizSceneEnum();
        BizflowResp<LendContext> lendContextBizflowResp = null;
        if (bizSceneEnum == BizSceneEnum.LEND_AUDIT_RESULT_SYNC) {
            lendContextBizflowResp = lenAuditResultSync(lendApplyInfoBo, syncAuditResultBO);
            handleBizFlowRes(lendContextBizflowResp);
        } else if (bizSceneEnum == BizSceneEnum.LEND_CONTRACT_SYNC || bizSceneEnum == BizSceneEnum.LEND_FAIL_RESULT_CONTRACT_SYNC) {
            lendContextBizflowResp = lendContractSync(lendApplyInfoBo, syncAuditResultBO);
            handleBizFlowRes(lendContextBizflowResp);
        }
        // 组装结果
        return lendIntegrationService.getLendResult(lendApplyInfoBo);

    }

    private BizflowResp<LendContext> lendContractSync(LendApplyInfoBo lendApplyInfoBo, LendSyncAuditResultBO syncAuditResultBO) {
        BizSceneEnum bizSceneEnum = syncAuditResultBO.getBizSceneEnum();
        Checker.checkFalseThrowClientException(CollectionUtils.isEmpty(syncAuditResultBO.getContractSnapshots()), ChannelBusinessErrorEnum.PARAM_ERROR, "协议非空");
        // 2.检查记录是否存在
        if (bizSceneEnum == BizSceneEnum.LEND_CONTRACT_SYNC) {
            return handleSuccessResult(syncAuditResultBO, lendApplyInfoBo);
        } else if (bizSceneEnum == BizSceneEnum.LEND_FAIL_RESULT_CONTRACT_SYNC) {
            return handleFailResult(syncAuditResultBO, lendApplyInfoBo);
        }
        return null;
    }


    private BizflowResp<LendContext> handleFailResult(LendSyncAuditResultBO syncAuditResultBO, LendApplyInfoBo lendApplyInfoBo) {
        LendOrderExt lendOrder = lendDbService.findLendOrderExtOneBySerial(syncAuditResultBO.getLendSerial(), lendApplyInfoBo.getChannel());
        Checker.checkTrueThrowSeverException(lendOrder != null, ChannelBusinessErrorEnum.ORDER_NOT_EXIST);
        Checker.checkTrueThrowSeverException(StringUtils.isNotBlank(lendOrder.getOrderNo()), ChannelBusinessErrorEnum.ORDER_NOT_EXIST);
        checkCurrentLendStatus(lendOrder);
        ContractStatusEnum contractStatusEnum = EnumUtil.fromString(ContractStatusEnum.class, lendOrder.getContractStatus(), ContractStatusEnum.NOT_SUBMIT);
        if (contractStatusEnum != ContractStatusEnum.SYNC_SUCCESS) {
            // 协议同步处理
            ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(lendApplyInfoBo.getChannel());
            enhanceLendApplyInfo(lendApplyInfoBo, lendOrder);
            lendIntegrationService.syncContract(lendApplyInfoBo, syncAuditResultBO, channelConfigBo);
        }
        return null;

    }

    private static void enhanceLendApplyInfo(LendApplyInfoBo lendApplyInfoBo, LendOrderExt lendOrder) {
        lendApplyInfoBo.setSceneCode(Constants.LOAN_STEP);
        lendApplyInfoBo.setScenePeriod(ScenePeriod.LEND_BANK_AF.name());
        lendApplyInfoBo.setUid(lendOrder.getUid());
        lendApplyInfoBo.setOrderNo(lendOrder.getOrderNo());
        String productCd = Optional.ofNullable(lendOrder.getRequestInfo()).map(e -> JSON.parseObject(e, LendApplyInfoBo.class)).map(LendApplyInfoBo::getUserLendInfo).map(UserLendInfoBO::getProductCd).orElse(null);
        UserLendInfoBO userLendInfoBO = new UserLendInfoBO();
        userLendInfoBO.setProductCd(productCd);
        lendApplyInfoBo.setUserLendInfo(userLendInfoBO);
    }

    private BizflowResp<LendContext> handleSuccessResult(LendSyncAuditResultBO syncAuditResultBO, LendApplyInfoBo lendApplyInfoBo) {
        LendOrderExt lendOrder = lendDbService.findLendOrderExtOneBySerial(syncAuditResultBO.getLendSerial(), lendApplyInfoBo.getChannel());
        Checker.checkTrueThrowSeverException(lendOrder != null, ChannelBusinessErrorEnum.ORDER_NOT_EXIST);
        boolean isPaused = bizFlowCommonExeService.checkPausedStatus(lendOrder.getInnerSerial());
        if (!isPaused) {
            return null;
        }
        LendSubmitStatusEnum lendSubmitStatusEnum = EnumUtil.fromString(LendSubmitStatusEnum.class, lendOrder.getStatus());
        Checker.checkTrueThrowSeverException(lendSubmitStatusEnum == LendSubmitStatusEnum.LEND_SUCCESS, ChannelBusinessErrorEnum.LEND_CONTRACT_SYNC_FORBID);
        ContractStatusEnum contractStatusEnum = EnumUtil.fromString(ContractStatusEnum.class, lendOrder.getContractStatus(), ContractStatusEnum.NOT_SUBMIT);
        if (contractStatusEnum != ContractStatusEnum.SYNC_SUCCESS) {
            // 修改订单协议同步状态
            lendDbService.updateContractStatus(syncAuditResultBO.getLendSerial(), lendApplyInfoBo.getChannel(), null, ContractStatusEnum.PROCESSING);
            // 拉起bizflow继续执行
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.SYNC_RESULT_REQUEST.getCode(), syncAuditResultBO);
            return bizFlowCommonExeService.callBackBizFlowV2(lendOrder.getInnerSerial(), facts);

        }
        return null;
    }

    private static void checkCurrentLendStatus(LendOrderExt lendOrder) {
        LendSubmitStatusEnum lendSubmitStatusEnum = EnumUtil.fromString(LendSubmitStatusEnum.class, lendOrder.getStatus());
        Checker.checkTrueThrowSeverException(lendSubmitStatusEnum != null, ChannelBusinessErrorEnum.LEND_CONTRACT_SYNC_FORBID, "借款状态异常");
        Checker.checkTrueThrowSeverException(LendSubmitStatusEnum.lendFailStatus().contains(lendSubmitStatusEnum), ChannelBusinessErrorEnum.LEND_CONTRACT_SYNC_FORBID);
    }

    private BizflowResp lenAuditResultSync(LendApplyInfoBo lendApplyInfoBo, LendSyncAuditResultBO syncAuditResultBO) {
        // 检查同步信息是否包含放款利率
        checkSyncAuditInfo(syncAuditResultBO);
        // 2.检查记录是否存在
        LendOrderExt lendOrder = lendDbService.findLendOrderExtOneBySerial(syncAuditResultBO.getLendSerial(), lendApplyInfoBo.getChannel());
        Checker.checkTrueThrowSeverException(lendOrder != null, ChannelBusinessErrorEnum.ORDER_NOT_EXIST);
        boolean isPaused = bizFlowCommonExeService.checkPausedStatus(lendOrder.getInnerSerial());
        if (!isPaused) {
            return null;
        }
        // 3.校验当前订单状态是否是审核中
        LendSubmitStatusEnum lendSubmitStatusEnum = EnumUtil.fromString(LendSubmitStatusEnum.class, lendOrder.getStatus());
        boolean canAudit = !LendSubmitStatusEnum.beforeAuditingStatus().contains(lendSubmitStatusEnum);
        Checker.checkTrueThrowSeverException(canAudit, ChannelBusinessErrorEnum.LEND_SUBMIT_HANDLE);
        if (LendSubmitStatusEnum.auditingStatus().contains(lendSubmitStatusEnum)) {
            // 拉起bizflow继续执行
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.SYNC_RESULT_REQUEST.getCode(), syncAuditResultBO);
            // 修改授信状态
            lendDbService.updateLendOrderInfoStatus(syncAuditResultBO.getLendSerial(), lendApplyInfoBo.getChannel(), lendSubmitStatusEnum, syncAuditResultBO.getLendStatus(), syncAuditResultBO.getResMsg(), syncAuditResultBO.getResCode());
            lendDbService.updateContractStatus(syncAuditResultBO.getLendSerial(), lendApplyInfoBo.getChannel(), null, ContractStatusEnum.PROCESSING);
            // 拉起bizflow继续执行
            BizflowResp bizflowResp = bizFlowCommonExeService.callBackBizFlowV2(lendOrder.getInnerSerial(), facts);
            if (bizflowResp == null || BizFlowStatus.ERROR.equals(bizflowResp.getResult())) {
                lendDbService.updateLendOrderInfoStatus(syncAuditResultBO.getLendSerial(), lendApplyInfoBo.getChannel(), syncAuditResultBO.getLendStatus(), lendSubmitStatusEnum, ChannelBusinessErrorEnum.LEND_AUTH_NOT_PASS.getMsg(), ChannelBusinessErrorEnum.LEND_AUTH_NOT_PASS.getCode());
            }
            return bizflowResp;
        }
        return null;
    }

    private void checkSyncAuditInfo(LendSyncAuditResultBO syncAuditResultBO) {
        // 1. check请求是否合法，请求是否是终态
        boolean isFinalStatus = LendSubmitStatusEnum.isAuditingFinalStatus(syncAuditResultBO.getLendStatus());
        Checker.checkTrueThrowSeverException(isFinalStatus, ChannelBusinessErrorEnum.CREDIT_SYNC_NOT_FINAL_STATUS);
        Checker.checkFalseThrowClientException(Objects.isNull(syncAuditResultBO.getLendFeeRate()), ChannelBusinessErrorEnum.PARAM_ERROR, "借款利率非空");

    }

    /**
     * 借款结果查询
     *
     * @param lendResultRequest 借款结果查询
     * @return 借款结果查询
     */
    public LendResultResponse lendResult(GetLendResultRequest lendResultRequest) {
        return null;
    }

    /**
     * 借款结果查询
     *
     * @param lendApplyInfoBo lendApplyInfoBo
     * @return LendApplyInfoBo
     */
    public LendApplyInfoBo queryLendResult(LendApplyInfoBo lendApplyInfoBo) {
        // 获取用户申请记录
        LendApplyInfoBo result = lendIntegrationService.queryLendResult(lendApplyInfoBo);
        //只有成功才会查询分期计划
        if(result != null && result.getSubmitStatus() == LendSubmitStatusEnum.LEND_SUCCESS){
            final UserLendInfoBO userLendInfo = result.getUserLendInfo();
            // 小贷无担保订单不需要查还款计划列表
            if (isUnsecuredLoan(userLendInfo)) {
                log.info("小贷无担保订单跳过还款计划查询, orderNo={}, assetId={}",
                         result.getOrderNo(), userLendInfo.getAssetId());
                return result;
            }
            LendPlanInfoBo planInfoBo = queryLendPlan(new LendPlanInfoBo().setOrderNo(result.getOrderNo()));
            if(planInfoBo.getStageOrder().getSubStageOrderVOList() != null){
                List<SubStageOrderVO> subStageOrderVOList = planInfoBo.getStageOrder().getSubStageOrderVOList();
                result.setStageOrderInfoList(subStageOrderVOList.stream().map(SubStageOrderVO::getSubStageOrderInfo).collect(Collectors.toList()));
            }
        }
        return result;
    }

    /**
     * 判断是否为小贷无担保订单
     *
     * @param userLendInfo 用户借款信息
     * @return true:小贷无担保订单, false:其他订单
     */
    private boolean isUnsecuredLoan(UserLendInfoBO userLendInfo) {
        return userLendInfo != null
            && userLendInfo.getAssetId() != null
            && configs.getUnsecuredAssetList().contains(userLendInfo.getAssetId());
    }

    /**
     * 借款结果查询
     *
     * @param lendPlanInfoBo lendPlanInfoBo
     * @return lendPlanInfoBo
     */
    public LendPlanInfoBo queryLendPlan(LendPlanInfoBo lendPlanInfoBo) {
        // 获取用户申请记录
        return lendIntegrationService.queryLendPlan(lendPlanInfoBo);
    }

    /**
     * 借款试算
     *
     * @param lendTrialBo
     * @return
     */
    public LendTrialBo lendTrial(LendTrialBo lendTrialBo) {
        // 业务校验 uid是否存在
        lendCheckService.checkUserApplyByUid(lendTrialBo.getChannel(), lendTrialBo.getUid());
        return lendIntegrationService.lendTrial(lendTrialBo);
    }


}
