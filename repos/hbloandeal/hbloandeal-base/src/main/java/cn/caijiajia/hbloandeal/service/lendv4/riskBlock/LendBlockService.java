package cn.caijiajia.hbloandeal.service.lendv4.riskBlock;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.RiskForceBlockAlertV2Info;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.common.constants.SupplementLoanConstants;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementCommonBo;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementLoanLogBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockDealService;
import cn.caijiajia.hbloandeal.service.lendv4.supplement.LoanSupplementManage;
import cn.caijiajia.hbloandeal.util.LendSupplementGrayUtils;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.ExecutionItemTypeV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.service.LendPrepositionRecordService.PRE_LEND_RECORD_ALL;
import static cn.caijiajia.hbloandeal.service.LendPrepositionRecordService.TRY_LEND_RECORD_ALL;
import static cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants.RISK_BLOCK_FORCE_TEXT;

/**
 * 借款4.0 处理风险阻断
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class LendBlockService {

    @Autowired
    private Configs configs;

    @Autowired
    private LendSupplementGrayUtils lendSupplementGrayUtils;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Autowired
    private ForceBlockSupportService forceBlockSupportService;

    @Autowired
    private SupplementLoanService supplementLoanService;

    @Autowired
    private RiskBlockDealService riskBlockDealService;

    @Autowired
    private RiskBlockSupportService riskBlockSupportService;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Autowired
    private LoanSupplementManage loanSupplementManage;


    /**
     * 借款4.0 - 处理强制阻断
     *
     * @param uid               用户id
     * @param lendRiskBlockResp 风险返回贷中补件信息
     * @return TryLendV2Resp
     */
    public TryLendV2Resp dealForceBlock(String uid, LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp) {
        long start = System.currentTimeMillis();
        //构建强制阻断对客信息
        TryLendV2Resp lendV2Resp = hbloandealLoanMapService.heavyRiskQuit(() -> buildForceBlockInfo(uid, lendRiskBlockResp));

        //构建前置流水表信息
        buildPreRecordForBlock(TRY_LEND_RECORD_ALL, null, RISK_BLOCK_FORCE_TEXT, lendRiskBlockResp.getRiskRespCode(), lendRiskBlockResp.getRbDeregulationDate());
        log.debug("trylend处理强制阻断逻辑,耗时：{}", System.currentTimeMillis() - start);
        return lendV2Resp;

    }

    /**
     * 借款4.0 - 处理风险补件阻断
     *
     * @param req               借款第一步参数
     * @param lendRiskBlockResp 风险返回贷中补件信息
     * @return TryLendV2Resp
     */


    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_TRYLEND_SUPPLEMENT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public TryLendV2Resp dealRiskBlock(@FlowNodeBizData(type = ContextBizDataType.PROXY) TryLendV2Req req, LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp) {
        //获取参数
        String loanLifeToken = req.getLoanLifeToken();
        String uid = req.getUid();
        String bizType = req.getBizType();

        //初始化贷中补件表
        SupplementLoanLogBo supplementLoanLogBo = new SupplementLoanLogBo();
        supplementLoanService.buildSupplementLoanLogBo(supplementLoanLogBo);
        supplementLoanLogBo.setLoanSupplementUniqueId(UUID.randomUUID().toString());
        supplementLoanLogBo.setLoanLifeToken(loanLifeToken);
        supplementLoanLogBo.setSuppScene(SupplementLoanConstants.SUPPLEMENT_IN_LOAN_SCENE);
        supplementLoanLogBo.setSupplementLendStep("tryLend");
        supplementLoanLogBo.setAccountType(lendV2CacheService.getAccountType(loanLifeToken));

        //获取补件列表
        List<ExecutionItemV2> executionItemV2List = lendRiskBlockResp.getExecutionItemV2List();

        //加工风险补件
        SupplementBlockInfo supplementBlockInfo = new SupplementBlockInfo();
        supplementBlockInfo.setBizType(bizType);
        if (Boolean.TRUE.equals(req.getIsOptionalSupplement())) {
            supplementBlockInfo.setIsOptionalSupplement(true);
        }
        //特殊补件处理
        riskBlockSupportService.buildPreRiskBlockSupplement(loanLifeToken, executionItemV2List, supplementBlockInfo);
        log.info("前置补件-特殊补件处理:{}", JSON.toJSONString(supplementBlockInfo));

        //处理风险阻断
        SupplementCommonBo supplementCommonBo;
        Integer supplementUpgradeGrayConfig = configs.getSupplementUpgradeGrayConfig();
        if (1 == supplementUpgradeGrayConfig) {
            supplementCommonBo = loanSupplementManage.dealLoanSupplement(uid, supplementLoanLogBo, supplementBlockInfo);
        } else {
            supplementCommonBo = riskBlockDealService.dealRiskBlock(supplementBlockInfo, uid, supplementLoanLogBo);
        }
        log.info("前置补件-组装补件信息:{}", JSON.toJSONString(supplementCommonBo));
        if (null == supplementCommonBo) {
            return null;
        }
        //获取前置流水表
        LendPrepositionRecord record = recordService.queryRecord();

        //处理补件后续的阻断类型
        return riskBlockSupportService.dealLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, record);
    }

    /**
     * 构建强制阻断对客信息
     *
     * @param uid               用户id
     * @param lendRiskBlockResp 风险返回贷中补件信息
     * @return TryLendV2Resp
     */
    public TryLendV2Resp buildForceBlockInfo(String uid, LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp) {
        String riskRespCode = lendRiskBlockResp.getRiskRespCode();

        //获取对客映射配置
        Map<String, RiskForceBlockAlertV2Info> blockAlertInfo = configs.getRiskBizForceBlockAlertV2InfoMap().get(riskRespCode);
        log.info("对客映射配置:{}", JSON.toJSONString(blockAlertInfo));
        if (MapUtils.isEmpty(blockAlertInfo)) {
            return forceBlockSupportService.defaultNoCode();
        }
        //获取用户的订单状态
        String statusKey = forceBlockSupportService.queryOrderStatusKey(uid, blockAlertInfo);
        log.info("用户的订单状态:{}", statusKey);
        RiskForceBlockAlertV2Info message = blockAlertInfo.get(statusKey);
        //处理有禁申期的
        TryLendV2Resp notApplyResp = forceBlockSupportService.haveNotApply(message, lendRiskBlockResp);
        if (null != notApplyResp) {
            notApplyResp.setReasonCode(riskRespCode);
            notApplyResp.setReasonDesc(notApplyResp.getConfirmInfo().getMessage());
            return notApplyResp;
        }
        //处理确认框
        TryLendV2Resp confirmTipResp = forceBlockSupportService.confirmTip(message);
        if (null != confirmTipResp) {
            confirmTipResp.setReasonCode(riskRespCode);
            confirmTipResp.setReasonDesc(confirmTipResp.getConfirmInfo().getMessage());
            return confirmTipResp;
        }
        //处理提示框
        TryLendV2Resp alertResp = forceBlockSupportService.alertTip(message);
        alertResp.setReasonCode(riskRespCode);
        alertResp.setReasonDesc(alertResp.getAlertInfo().getMessage());
        return alertResp;
    }

    /**
     * 借款4.0 - 过滤获取非产品补件项
     *
     * @param executionItemV2List 补件列表
     * @return List<ExecutionItemV2>
     */
    public List<ExecutionItemV2> filterGetRiskItems(List<ExecutionItemV2> executionItemV2List) {
        if (CollectionUtils.isEmpty(executionItemV2List)) {
            return Collections.emptyList();
        }
        return executionItemV2List.stream().filter(x -> !ExecutionItemTypeV2.BUSINESS.name().equals(x.getType())).collect(Collectors.toList());
    }


    /**
     * 是否仅支持通讯录（最终阶段风险第一步只会返回补通讯录，H5第一步也支持补通讯录）
     *
     * @param executionItemV2List 风险返回的补件列表
     * @return boolean
     */
    public boolean isSupportContact(List<ExecutionItemV2> executionItemV2List) {
        //此时补件列表为null 直接进行下一步
        if (CollectionUtils.isEmpty(executionItemV2List)) {
            return true;
        }
        // 进入默认认为只支持补通讯录
        if (1 == lendSupplementGrayUtils.getPreRiskContactSupplement()) {
            boolean isSupportContact = executionItemV2List.stream().anyMatch(x -> BlockSupplementInfoType.CONTACT_INFO.name().equals(x.getCode()));
            if (!isSupportContact) {
                return false;
            }
            if (executionItemV2List.size() > 1) {
                return false;
            }
            return true;
        }
        return true;
    }

    /**
     * 是否支持补件后阻断
     *
     * @param executionItemV2List 风险返回的补件列表
     * @return boolean
     */
    public boolean isSupportRiskAndBlock(List<ExecutionItemV2> executionItemV2List, String riskBlockType) {
        if (0 == lendSupplementGrayUtils.getSupportRiskAndBlockSupplement()) {
            //有补件+BLOCK
            if (CollectionUtils.isNotEmpty(executionItemV2List) && LendRiskBlockType.BLOCK.name().equals(riskBlockType)) {
                log.info("现阶段不支持补件后阻断，风险策略返回异常:uid-{}", ParameterThreadLocal.getUid());
                return false;
            }
        }
        return true;
    }

    /**
     * 构建前置流水表信息（强制阻断）
     *
     * @param reasonDesc 拦截原因
     * @return TryLendV2Resp
     */
    public void buildPreRecordForBlock(String lendStep, String loanLifeToken, String reasonDesc, String code, String rbDays) {
        //获取前置流水表
        LendPrepositionRecord record = new LendPrepositionRecord();
        if (TRY_LEND_RECORD_ALL.equals(lendStep)) {
            record = recordService.queryRecord();
        }
        if (PRE_LEND_RECORD_ALL.equals(lendStep)) {
            record = recordService.queryAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken);
        }
        record.setUid(ParameterThreadLocal.getUid());
        record.setReasonDesc(reasonDesc);
        record.setReasonCode(code);
        if (StringUtil.isNotEmpty(rbDays)) {
            record.setRBDeregulationDate(rbDays);
        }
        recordService.sendMetricsLogger(record);
    }

    /**
     * 借款4.0 - 处理后置强制阻断
     *
     * @param uid               用户id
     * @param lendRiskBlockResp 风险返回贷中补件信息
     * @return PreLendV2Resp
     */
    public PreLendV2Resp dealPostForceBlock(String uid, LendSubmitResp.LendRiskBlockRespForLendSubmit lendRiskBlockResp, String loanLifeToken) {
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockRespForLendMatch = JSON.parseObject(JSON.toJSONString(lendRiskBlockResp), LendMatchV2Resp.LendRiskBlockRespForLendMatch.class);
        //构建强制阻断对客信息
        TryLendV2Resp lendV2Resp = buildForceBlockInfo(uid, lendRiskBlockRespForLendMatch);
        if (null == lendV2Resp) {
            return null;
        }
        PreLendV2Resp resp = PreLendV2Resp.builder().build();
        //处理确认框
        if (TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP.equals(lendV2Resp.getNextStep())) {
            resp.setLendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_BLOCK_CONFIRM_TOOLTIP);
            resp.setBlockConfirmInfo(lendV2Resp.getConfirmInfo());
        }
        //处理提示框
        if (TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP.equals(lendV2Resp.getNextStep())) {
            resp.setLendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_BLOCK_ALERT_TOOLTIP);
            resp.setBlockAlertInfo(lendV2Resp.getAlertInfo());
        }
        //构建前置流水表信息
        buildPreRecordForBlock(PRE_LEND_RECORD_ALL, loanLifeToken, RISK_BLOCK_FORCE_TEXT, lendRiskBlockResp.getRiskRespCode(), null);
        return resp;
    }

    /**
     * 借款4.0 - 处理后置风险补件阻断
     *
     * @param preLendV2Req      借款第三步参数
     * @param lendRiskBlockResp 风险返回贷中补件信息
     * @return PreLendV2Resp
     */

    public PreLendV2Resp dealPostRiskBlock(PreLendV2Req preLendV2Req, LendSubmitResp.LendRiskBlockRespForLendSubmit lendRiskBlockResp, LendSubmitResp lendSubmitResp, String lendType) {
        //获取参数
        String loanLifeToken = preLendV2Req.getLoanLifeToken();
        String uid = preLendV2Req.getUid();
        String bizType = lendV2CacheService.getBizType(loanLifeToken);

        //初始化贷中补件表
        SupplementLoanLogBo supplementLoanLogBo = new SupplementLoanLogBo();
        supplementLoanService.buildSupplementLoanLogBo(supplementLoanLogBo);
        supplementLoanLogBo.setLoanSupplementUniqueId(UUID.randomUUID().toString());
        supplementLoanLogBo.setLoanLifeToken(preLendV2Req.getLoanLifeToken());
        supplementLoanLogBo.setSuppScene(LendTypeEnum.isHeavyPreLoan(lendType) ? SupplementLoanConstants.SUPPLEMENT_IN_PRE_LOAN_SCENE : SupplementLoanConstants.SUPPLEMENT_IN_LOAN_POST_SCENE);
        supplementLoanLogBo.setSupplementLendStep("preLend");
        supplementLoanLogBo.setAccountType(lendV2CacheService.getAccountType(loanLifeToken));

        //获取需要的补件列表
        List<ExecutionItemV2> executionItemV2List = lendRiskBlockResp.getExecutionItemV2List();
        List<ExecutionItem> needSupplementItems = riskBlockSupportService.conversionToOldItem(executionItemV2List);
        log.info("借款4.0后置补件需要补件的列表:{}", JSON.toJSONString(needSupplementItems));

        //贷中补件参数
        SupplementBlockInfo needSupplementBlockInfo = riskBlockSupportService.buildPostSupplementBlock(preLendV2Req, bizType, loanLifeToken, needSupplementItems, supplementLoanLogBo);
        log.info("后置补件-贷中补件参数:{}", JSON.toJSONString(needSupplementBlockInfo));

        // 用户实际补件为空
        if (null == needSupplementBlockInfo) {
            // 借款5.0处理，阻断的场景下需要处理
            if (BooleanUtils.isTrue(preLendV2Req.getLendV5Flag())) {
                return dealSupplementNull(lendRiskBlockResp, preLendV2Req);
            }
            return null;
        }

        //当H5借款需要后置补件时，放入标识
        lendV2CacheService.cacheH5LendBlockPostSign(preLendV2Req.getLoanLifeToken());
        //开始构建风险阻断返回
        SupplementCommonBo supplementCommonBo;
        Integer supplementUpgradeGrayConfig = configs.getSupplementUpgradeGrayConfig();
        if (1 == supplementUpgradeGrayConfig) {
            supplementCommonBo = loanSupplementManage.dealLoanSupplement(uid, supplementLoanLogBo, needSupplementBlockInfo);
        } else {
            supplementCommonBo = riskBlockDealService.dealRiskBlock(needSupplementBlockInfo, uid, supplementLoanLogBo);
        }
        log.info("后置补件-构建补件处理:{}", JSON.toJSONString(supplementCommonBo));
        //弱补+阻断的场景下，达到补件上限次数此时返回空
        PreLendV2Resp weakResp = dealWeakSupplementBlock(supplementCommonBo, lendRiskBlockResp, preLendV2Req);
        if (null != weakResp) {
            return weakResp;
        }
        //是否需要补件
        if (null == supplementCommonBo) {
            // 借款5.0处理，阻断的场景下需要处理
            if (BooleanUtils.isTrue(preLendV2Req.getLendV5Flag())) {
                return dealSupplementNull(lendRiskBlockResp, preLendV2Req);
            }
            return null;
        }
        //处理补件后续的阻断类型
        return riskBlockSupportService.dealPostLendRiskBlockType(uid, lendRiskBlockResp, loanLifeToken, supplementCommonBo, lendSubmitResp, preLendV2Req);
    }

    //弱补+阻断的场景下，达到补件上限次数
    public PreLendV2Resp dealWeakSupplementBlock(SupplementCommonBo supplementCommonBo, LendSubmitResp.LendRiskBlockRespForLendSubmit lendRiskBlockResp, PreLendV2Req preLendV2Req) {
        if (null == supplementCommonBo && LendRiskBlockType.BLOCK.name().equals(lendRiskBlockResp.getRiskBlockType())) {
            if (0 == lendSupplementGrayUtils.getLendV4SupportPostBlock()) {
                return null;
            }
            return dealPostForceBlock(preLendV2Req.getUid(), lendRiskBlockResp, preLendV2Req.getLoanLifeToken());
        }
        return null;
    }


    /**
     * 处理补充资料为空的情况。
     * 根据风险块类型决定是否返回空或者进行后续强制阻断逻辑。
     *
     * @param lendRiskBlockResp 风险块响应对象，包含风险判断类型。
     * @param req               借款预处理请求对象，包含用户ID和贷款令牌等信息。
     * @return 如果风险块类型为PASS，则返回空；如果为BLOCK且补充资料灰度支持后端阻断，则进行后续强制阻断逻辑处理，否则返回空。
     */
    private PreLendV2Resp dealSupplementNull(LendSubmitResp.LendRiskBlockRespForLendSubmit lendRiskBlockResp, PreLendV2Req req) {
        // 如果风险块类型为PASS，则不需处理，直接返回空
        if (LendRiskBlockType.PASS.name().equals(lendRiskBlockResp.getRiskBlockType())) {
            return null;
        }
        // 如果风险块类型为BLOCK
        // 强制阻断
        if (LendRiskBlockType.BLOCK.name().equals(lendRiskBlockResp.getRiskBlockType())) {
            // 检查是否支持后端阻断，如果不支持，则返回空
            if (0 == lendSupplementGrayUtils.getLendV4SupportPostBlock()) {
                return null;
            }
            // 进行后续强制阻断逻辑处理
            return dealPostForceBlock(req.getUid(), lendRiskBlockResp, req.getLoanLifeToken());
        }
        // 默认返回空
        return null;
    }


}
