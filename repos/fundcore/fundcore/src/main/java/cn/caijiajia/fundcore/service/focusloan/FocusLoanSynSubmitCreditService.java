package cn.caijiajia.fundcore.service.focusloan;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditForm;
import cn.caijiajia.bankgateway.common.resp.focusloan.CreditResp;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.focusloanxd.FocusLoanXDSyncSubmitCreditBO;
import cn.caijiajia.fundcore.bo.fundcorebo.CreditPortraitRespBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundgw.CreditLimitAdjustReq;
import cn.caijiajia.fundcore.bo.riskbizcore.RiskLoanAuditResp;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.contract.ContractSystemService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.creditportrait.CommonCreditPortraitService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.riskbizcore.RiskBizCoreSystemService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.fundcore.constant.CommonConstant.KEY_JOIN;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.PORTRAIT_APPLY_NO;

/**
 * 小贷同步提交授信申请服务类
 *
 * @author huchen
 * @date 2025/02/06
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FocusLoanSynSubmitCreditService {

    private final StandardGrayChecker standardGrayChecker;
    private final RiskBizCoreSystemService riskBizCoreSystemService;
    private final CreditPortraitService creditPortraitService;
    private final CreditInfoService creditInfoService;
    private final ObtainUserInfoService obtainUserInfoService;
    private final ObtainCardService obtainCardService;
    private final StageOrderService stageOrderService;
    private final CommonCreditPortraitService commonCreditPortraitService;
    private final BizFlowFactory bizFlowFactory;
    private final BankInfoConfigs bankInfoConfigs;
    private final ContractSystemService contractSystemService;
    private final Configs configs;
    private final RedisSerivce redisSerivce;
    private final SequenceUtil sequenceUtil;
    private final TransLogService transLogService;
    private final FundGatewayAdaptor fundGatewayAdaptor;
    private static final String ESIGN_NOT_EXIST_MESSAGE = "【%s】%s主体%s协议不存在！";
    public static final String SYN_CREDIT_INDEX = "credit:%s:%s:%s";
    private static final String RH = "RH";
    private static final String CREDIT = "CREDIT";
    private static final String CREDIT_APPLY_NO = "creditApplyNo";


    /**
     * 贷前同步授信申请
     * 1、统一的校验 （幂等校验 + 协议校验）
     * 2、相同流水 + 不同场景 直接走同步流程 / 相同流水 + 空场景 直接返回上游成功 结束流程
     * 3、重复授信/第一次授信 同步走授信流程 异步走文件上传流程
     *
     * @param creditForm 请求参数
     * @return {@link CreditResp }
     */
    public CreditResp loanFrontSynSubmitCredit(CreditForm creditForm) {
        // 通用校验 （相同记录+协议）
        CreditResp creditResp = generalVerification(creditForm);
        if (creditResp != null) {
            return creditResp;
        }
        // 构建贷前同步流程参数
        FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO = buildLoanFrontSubmitCreditBO(creditForm);
        Tuple<Boolean, CreditPortraitWithBLOBs> creditPortraitTuple = syncSubmitCreditBO.getCreditPortraitTuple();
        // 存在相同流水号 不同场景的记录时 只推送资料上传 不走授信 不推额度
        if (creditPortraitTuple.getLeft()) {
            // 执行贷前第二次 只同步文件流程
            return doLoanFrontSecondSyncFlow(syncSubmitCreditBO);
        }
        // 不存在记录 走授信流程
        return doLoanFrontFirstSyncFlow(syncSubmitCreditBO);
    }


    /**
     * 贷中同步授信申请
     * 1、统一的校验 （幂等校验 + 协议校验）
     * 2、根据订单号查到记录直接返回上游 结束流程
     * 3、相同流水 + 不同场景 直接走同步流程 / 相同流水 + 空场景 直接返回上游成功 结束流程
     * 4、有授信记录 直接走假小贷放款 并同步文件
     * 5、没有授信记录 同步走授信 并异步上传文件
     *
     * @param creditForm 请求参数
     * @return {@link CreditResp }
     */
    public CreditResp loanCenterSynSubmitCredit(CreditForm creditForm) {
        // 通用校验 （相同记录+协议）
        CreditResp creditResp = generalVerification(creditForm);
        if (creditResp != null) {
            return creditResp;
        }
        // 金额期次产品从风控获取
        RiskLoanAuditResp riskLoanAuditResp = queryLoanAuditBo(creditForm.getBizSerial());
        // 如果返回为空。返回失败
        if (riskLoanAuditResp == null) {
            return buildFailedResp("获取风控订单信息异常");
        }
        // 组装贷中同步流程参数
        FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO = buildLoanCenterSubmitCreditBO(creditForm, riskLoanAuditResp);
        // 校验贷中是否是第二次进来 第二次直接走同步上传文件流程
        Tuple<Boolean, CreditPortraitWithBLOBs> creditPortraitTuple = syncSubmitCreditBO.getCreditPortraitTuple();
        if (creditPortraitTuple.getLeft()) {
            return doLoanCenterSecondSyncFlow(syncSubmitCreditBO);
        }
        // 订单已存在直接返回成功
        if (hasOrderExist(creditForm.getBizSerial())) {
            return CreditResp.builder().creditStatus(StatusEnum.SUCCESS.name()).build();
        }
        CreditInfo creditInfo = syncSubmitCreditBO.getCreditInfo();
        CreditPortraitWithBLOBs creditPortrait = syncSubmitCreditBO.getCreditPortrait();
        // 贷中 有授信记录  无需走授信流程 直接走假小贷放款
        if (creditPortrait != null || creditInfo != null) {
            return doLoanCenterSyncLoanFlow(syncSubmitCreditBO);
        }
        // 表里没有授信 第一次进来走授信 + 假小贷放款
        return doLoanCenterFirstSyncFlow(syncSubmitCreditBO);
    }

    /**
     * 调额同步授信申请
     * 1、统一的校验 （幂等校验 + 协议校验）
     * 2、相同流水 + 不同场景 直接走同步流程 / 相同流水 + 空场景 直接返回上游成功 结束流程
     * 3、有授信记录 直接走异步调额通知
     * 5、没有授信记录 同步走授信 并异步走调额通知
     *
     * @param creditForm 请求参数
     * @return {@link CreditResp }
     */
    public CreditResp adjustLimitSynSubmitCredit(CreditForm creditForm) {
        // 通用校验 （相同记录+协议）
        CreditResp creditResp = generalVerification(creditForm);
        if (creditResp != null) {
            return creditResp;
        }
        // 组装贷中同步流程参数
        FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO = buildAdjustLimitSubmitCreditBO(creditForm);

        // 存在相同流水号 不同场景的记录时 只推送资料上传 不走授信
        Tuple<Boolean, CreditPortraitWithBLOBs> creditPortraitTuple = syncSubmitCreditBO.getCreditPortraitTuple();
        if (Boolean.TRUE.equals(creditPortraitTuple.getLeft())) {
            return doAdjustLimitSecondSyncFlow(syncSubmitCreditBO);
        }
        // 判断是否有授信记录 有授信记录直接走调额通知
        CreditInfo creditInfo = syncSubmitCreditBO.getCreditInfo();
        CreditPortraitWithBLOBs creditPortrait = syncSubmitCreditBO.getCreditPortrait();
        if (creditInfo != null) {
            return doAdjustLimitNotifyFlow(syncSubmitCreditBO);
        }
        // 表中没有记录 走授信 并且通知额度
        return doAdjustLimitFirstSyncFlow(syncSubmitCreditBO);
    }


    /**
     * 执行贷款第一次同步流程
     *
     * @param syncSubmitCreditBO 同步提交信用bo
     * @return {@link CreditResp }
     */
    private CreditResp doLoanFrontFirstSyncFlow(FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO) {
        CreditForm creditForm = syncSubmitCreditBO.getCreditForm();
        LendTransBo lendTransBo = syncSubmitCreditBO.getLendTransBo();
        Map<String, Object> facts = syncSubmitCreditBO.getFacts();
        String synKey = getRedisKey(creditForm);
        // 执行授信流程
        CreditResp creditResp = doSubmitCredit(creditForm);
        // 授信成功 保存授信记录
        if (StatusEnum.SUCCESS.name().equals(creditResp.getCreditStatus()) && StringUtils.isNotBlank(creditResp.getFundCreditNo())) {
            lendTransBo.getDataJson().put(CREDIT_APPLY_NO, creditResp.getApplyNo());
            // 设置审核ID
            setLawIdToDataJson(creditResp.getLawId(), lendTransBo.getDataJson());

            lendTransBo.getLendProcess().setPortraitApplyNo(creditResp.getApplyNo());
            creditPortraitService.saveCreditPortraitNew(lendTransBo, creditResp.getFundCreditNo(), creditResp.getApplyNo(),
                    creditForm.getCreditType(), creditForm.getCreditScene());
            createBizFlow(lendTransBo, facts, creditForm);
            // 授信完成删除redis
            redisSerivce.delete(new String[]{synKey});
        }
        return creditResp;
    }

    /**
     * 执行贷款前第二次同步流程
     *
     * @param syncSubmitCreditBO 同步提交信用bo
     * @return {@link CreditResp }
     */
    private CreditResp doLoanFrontSecondSyncFlow(FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO) {
        CreditForm creditForm = syncSubmitCreditBO.getCreditForm();
        LendTransBo lendTransBo = syncSubmitCreditBO.getLendTransBo();
        Map<String, Object> facts = syncSubmitCreditBO.getFacts();
        Tuple<Boolean, CreditPortraitWithBLOBs> creditPortraitTuple = syncSubmitCreditBO.getCreditPortraitTuple();
        CreditPortraitWithBLOBs creditPortrait = creditPortraitTuple.getRight();
        // 灰度流程 过程中 一笔走了异步流程 后续走同步流程 直接返回成功 无需处理
        if (creditPortrait.getCreditType() == null) {
            return buildSuccessResp(creditPortrait);
        }
        lendTransBo.getLendProcess().setPortraitApplyNo(creditPortrait.getApplyNo());
        lendTransBo.getDataJson().put(CREDIT_APPLY_NO, creditPortrait.getApplyNo());
        CreditPortraitRespBo creditPortraitRespBo = creditPortraitService.parseRespInfoToBo(creditPortrait.getRespInfo());
        // 设置审核ID
        setLawIdToDataJson(creditPortraitRespBo.getLawId(), lendTransBo.getDataJson());

        creditPortraitService.saveCreditPortraitNew(lendTransBo, creditPortrait.getRsv2(), creditPortrait.getApplyNo(),
                creditForm.getCreditType(), creditForm.getCreditScene());
        // 区分第一次 还是第二次进来 第一次进来需要走授信 第二次进来只需要走同步文件上传
        facts.put(DecisionInputConstant.FACT_IS_FIRST_CREDIT, YesNoEnum.NO.name());
        facts.put(DecisionInputConstant.NEED_CREDIT_APPLY, YesNoEnum.NO.name());
        createBizFlow(lendTransBo, facts, creditForm);
        return CreditResp.builder()
                .message(creditPortrait.getMessage())
                .fundCreditNo(creditPortrait.getRsv2())
                .creditStatus(StatusEnum.SUCCESS.name())
                .lawId(Optional.ofNullable(creditPortraitRespBo).map(CreditPortraitRespBo::getLawId).orElse(null))
                .build();
    }

    private FocusLoanXDSyncSubmitCreditBO buildLoanFrontSubmitCreditBO(CreditForm creditForm) {
        // 构建请求参数
        LendTransBo lendTransBo = buildLendTransBo(creditForm, false);
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        // 构建业务流facts
        Map<String, Object> facts = buildFacts(creditForm, true, false);

        Tuple<Boolean, CreditPortraitWithBLOBs> checkBizSerialIsExist = checkBizSerialIsExist(creditForm);

        return FocusLoanXDSyncSubmitCreditBO.build()
                .setCreditForm(creditForm)
                .setCreditPortraitTuple(checkBizSerialIsExist)
                .setLendTransBo(lendTransBo)
                .setFacts(facts);
    }

    private CreditResp doLoanCenterFirstSyncFlow(FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO) {
        Map<String, Object> facts;
        CreditForm creditForm = syncSubmitCreditBO.getCreditForm();
        LendTransBo lendTransBo = syncSubmitCreditBO.getLendTransBo();
        String synKey = getRedisKey(creditForm);
        CreditResp creditResp = doSubmitCredit(creditForm);
        if (StringUtils.isNotBlank(creditResp.getFundCreditNo())) {
            facts = buildFacts(creditForm, true, true);
            facts.put("bank", lendTransBo.getLendForm().getBank());
            facts.put("assetId", lendTransBo.getLendForm().getAssetId());
            facts.put("uid", Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getUid).orElse(null));
            createStageOrder(lendTransBo, creditForm);
            createTransLog(lendTransBo, creditForm);
            lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
            lendTransBo.getDataJson().put(CREDIT_APPLY_NO, creditResp.getApplyNo());
            // 设置审核ID
            setLawIdToDataJson(creditResp.getLawId(), lendTransBo.getDataJson());

            lendTransBo.getLendProcess().setPortraitApplyNo(creditResp.getApplyNo());
            creditPortraitService.saveCreditPortraitNew(lendTransBo, creditResp.getFundCreditNo(), creditResp.getApplyNo(),
                    creditForm.getCreditType(), creditForm.getCreditScene());
            createBizFlow(lendTransBo, facts, creditForm);
            // 授信完成删除redis
            redisSerivce.delete(new String[]{synKey});
        }
        return creditResp;
    }

    private CreditResp doLoanCenterSecondSyncFlow(FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO) {
        CreditForm creditForm = syncSubmitCreditBO.getCreditForm();
        LendTransBo lendTransBo = syncSubmitCreditBO.getLendTransBo();
        CreditInfo creditInfo = syncSubmitCreditBO.getCreditInfo();
        Map<String, Object> facts = buildFacts(creditForm, false, false);
        Tuple<Boolean, CreditPortraitWithBLOBs> creditPortraitTuple = syncSubmitCreditBO.getCreditPortraitTuple();
        CreditPortraitWithBLOBs creditPortrait = creditPortraitTuple.getRight();
        // 灰度流程 过程中 一笔走了异步流程 后续走同步流程 直接返回成功 无需处理
        if (creditPortrait.getCreditType() == null) {
            return buildSuccessResp(creditPortrait);
        }
        // 区分第一次 还是第二次进来
        facts.put(DecisionInputConstant.FACT_IS_FIRST_CREDIT, YesNoEnum.NO.name());
        lendTransBo.getLendProcess().setPortraitApplyNo(creditPortrait.getApplyNo());
        // 贷中走授信的时候才塞值
        if (creditInfo != null && Objects.equals(creditInfo.getRsv3(), creditPortrait.getRsv1())) {
            lendTransBo.getDataJson().put(CREDIT_APPLY_NO, creditPortrait.getApplyNo());
        }
        CreditPortraitRespBo creditPortraitRespBo = creditPortraitService.parseRespInfoToBo(creditPortrait.getRespInfo());
        // 设置审核ID
        setLawIdToDataJson(creditPortraitRespBo.getLawId(), lendTransBo.getDataJson());

        creditPortraitService.saveCreditPortraitNew(lendTransBo, creditPortrait.getRsv2(), creditPortrait.getApplyNo(),
                creditForm.getCreditType(), creditForm.getCreditScene());

        createBizFlow(lendTransBo, facts, creditForm);
        return buildSuccessResp(creditPortrait);
    }

    private CreditResp doLoanCenterSyncLoanFlow(FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO) {
        CreditForm creditForm = syncSubmitCreditBO.getCreditForm();
        LendTransBo lendTransBo = syncSubmitCreditBO.getLendTransBo();
        CreditInfo creditInfo = syncSubmitCreditBO.getCreditInfo();
        CreditPortraitWithBLOBs creditPortrait = syncSubmitCreditBO.getCreditPortrait();
        // 预生成放款申请流水号，资信需要同步返回，资金提交流程为异步
        String preLendApplyNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.LEND);
        lendTransBo.getLendProcess().setPreGenLendApplyNo(preLendApplyNo);
        Map<String, Object> facts = buildFacts(creditForm, false, true);
        facts.put("bank", lendTransBo.getLendForm().getBank());
        facts.put("assetId", lendTransBo.getLendForm().getAssetId());
        facts.put("uid", Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getUid).orElse(null));
        lendTransBo.setBizSupport(BizSupportEnum.LEND);
        // 设置审核ID
        setLawIdToDataJson(preLendApplyNo, lendTransBo.getDataJson());

        creditPortraitService.saveCreditPortraitNew(lendTransBo, creditPortrait != null ? creditPortrait.getRsv2() : creditInfo.getCreditNo(),
                null, creditForm.getCreditType(), creditForm.getCreditScene());
        createStageOrder(lendTransBo, creditForm);
        createTransLog(lendTransBo, creditForm);
        CreditResp creditResp = creditPortrait != null ? buildSuccessResp(creditPortrait) : buildSuccessRespByCreditInfo(creditInfo);
        // 直接假小贷放款
        createBizFlow(lendTransBo, facts, creditForm);
        // 贷中场景从上下文中获取审核ID
        creditResp.setLawId(lendTransBo.getLendProcess().getPreGenLendApplyNo());
        return creditResp;
    }

    private FocusLoanXDSyncSubmitCreditBO buildLoanCenterSubmitCreditBO(CreditForm creditForm, RiskLoanAuditResp riskLoanAuditResp) {
        String uid = creditForm.getUid();
        String assetId = standardGrayChecker.queryAssetIdByValue(creditForm.getChannel(), riskLoanAuditResp.getBusinessType());
        String shareGroup = standardGrayChecker.queryShareGroup(creditForm.getChannel(), riskLoanAuditResp.getBusinessType());
        // 排除拒绝的
        CreditPortraitWithBLOBs creditPortrait =
                creditPortraitService.queryCreditPortraitWithBlobsByUidAndStatus(uid, Arrays.asList(StatusEnum.SUCCESS.name(), StatusEnum.UNKNOWN.name()));
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(uid, creditForm.getChannel(), assetId, shareGroup);
        Map<String, Object> facts = new HashMap<>();
        LendTransBo lendTransBo = buildLendTransBo(creditForm, true);
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        // 设置贷中借款金额信息
        covertLoanAuditParam(creditForm, lendTransBo, riskLoanAuditResp, creditForm.getBizSerial());
        // 查询表中是否有相同流水记录
        Tuple<Boolean, CreditPortraitWithBLOBs> checkBizSerialIsExist = checkBizSerialIsExist(creditForm);
        return FocusLoanXDSyncSubmitCreditBO.build()
                .setCreditInfo(creditInfo)
                .setCreditPortrait(creditPortrait)
                .setCreditForm(creditForm)
                .setCreditPortraitTuple(checkBizSerialIsExist)
                .setLendTransBo(lendTransBo)
                .setFacts(facts);
    }

    private CreditResp doAdjustLimitFirstSyncFlow(FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO) {
        CreditForm creditForm = syncSubmitCreditBO.getCreditForm();
        LendTransBo lendTransBo = syncSubmitCreditBO.getLendTransBo();
        CreditResp creditResp = doSubmitCredit(creditForm);
        Map<String, Object> facts = buildFacts(creditForm, true, false);
        if (StringUtils.isNotBlank(creditResp.getFundCreditNo())) {
            lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
            lendTransBo.getDataJson().put(CREDIT_APPLY_NO, creditResp.getApplyNo());
            lendTransBo.getLendProcess().setPortraitApplyNo(creditResp.getApplyNo());
            // 设置审核id
            setLawIdToDataJson(creditResp.getLawId(), lendTransBo.getDataJson());

            creditPortraitService.saveCreditPortraitNew(lendTransBo, creditResp.getFundCreditNo(), creditResp.getApplyNo(),
                    creditForm.getCreditType(), creditForm.getCreditScene());
            createBizFlow(lendTransBo, facts, creditForm);
            // 授信完成删除redis
            redisSerivce.delete(new String[]{getRedisKey(creditForm)});
        }
        return creditResp;
    }

    private CreditResp doAdjustLimitSecondSyncFlow(FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO) {
        CreditForm creditForm = syncSubmitCreditBO.getCreditForm();
        LendTransBo lendTransBo = syncSubmitCreditBO.getLendTransBo();
        Map<String, Object> facts = buildFacts(creditForm, false, false);
        String creditType = creditForm.getCreditType();
        String creditScene = creditForm.getCreditScene();
        Tuple<Boolean, CreditPortraitWithBLOBs> checkBizSerialIsExist = checkBizSerialIsExist(creditForm);
        // 第二次进来无需授信 直接走额度通知
        facts.put(DecisionInputConstant.FACT_IS_FIRST_CREDIT, YesNoEnum.NO.name());
        CreditPortraitWithBLOBs creditPortrait = checkBizSerialIsExist.getRight();
        // 灰度流程 过程中 前一笔走了异步流程 后一笔走同步流程 直接返回成功 无需处理
        if (creditPortrait.getCreditType() == null) {
            return buildSuccessResp(creditPortrait);
        }
        lendTransBo.getLendProcess().setPortraitApplyNo(creditPortrait.getApplyNo());
        CreditPortraitRespBo creditPortraitRespBo = creditPortraitService.parseRespInfoToBo(creditPortrait.getRespInfo());
        setLawIdToDataJson(creditPortraitRespBo.getLawId(), lendTransBo.getDataJson());
        creditPortraitService.saveCreditPortraitNew(lendTransBo, creditPortrait.getRsv2(), creditPortrait.getApplyNo(),
                creditType, creditScene);
        createBizFlow(lendTransBo, facts, creditForm);
        return buildSuccessResp(creditPortrait);
    }

    /**
     * 有授信记录，直接走调额通知流程
     * 调额通知改实时通知，流程中的调额节点加幂等判断。
     * 人行查数据，小贷侧的创建时间需要再查人行之前
     *
     * @param syncSubmitCreditBO 授信参数
     * @return 响应结果
     */
    private CreditResp doAdjustLimitNotifyFlow(FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO) {
        LendTransBo lendTransBo = syncSubmitCreditBO.getLendTransBo();
        CreditForm creditForm = syncSubmitCreditBO.getCreditForm();
        CreditInfo creditInfo = syncSubmitCreditBO.getCreditInfo();
        Map<String, Object> facts = buildFacts(creditForm, false, false);
        String synKey = getRedisKey(creditForm);
        // 保证幂等 每次请求流水号相同
        String portraitApplyNo;
        if (redisSerivce.hasKey(synKey)) {
            portraitApplyNo = redisSerivce.get(synKey);
        } else {
            portraitApplyNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.CREDIT_PORTRAIT);
            redisSerivce.set(synKey, portraitApplyNo);
        }
        lendTransBo.getLendProcess().setPortraitApplyNo(portraitApplyNo);
        lendTransBo.getDataJson().put(PORTRAIT_APPLY_NO, portraitApplyNo);

        CreditPortraitWithBLOBs creditPortrait = syncSubmitCreditBO.getCreditPortrait();
        CreditResp creditResp = creditPortrait != null ? buildSuccessResp(creditPortrait) : buildSuccessRespByCreditInfo(creditInfo);
        // 贷中有过授信记录，直接请求放款
        if (standardGrayChecker.support(StandardBusinessTypeEnum.ADJUST_LIMIT_GRAY.name(), creditForm.getChannel(), creditForm.getUid(), null)) {
            creditResp = doAdjustLimitNotify(syncSubmitCreditBO);
        }

        // 不等于成功直接返回即可
        if (!StatusEnum.SUCCESS.name().equals(creditResp.getCreditStatus())) {
            return creditResp;
        }

        // 设置审核ID
        setLawIdToDataJson(portraitApplyNo, lendTransBo.getDataJson());
        creditPortraitService.saveCreditPortraitNew(lendTransBo,
                creditInfo != null ? creditInfo.getCreditNo() : creditPortrait.getRsv2(),
                portraitApplyNo,
                creditForm.getCreditType(), creditForm.getCreditScene());
        createBizFlow(lendTransBo, facts, creditForm);
        // 审核流水号
        creditResp.setLawId(portraitApplyNo);
        return creditResp;
    }

    /**
     * 同步提交小贷调额记录
     *
     * @param syncSubmitCreditBO 同步提交小贷调额记录参数
     * @return 调额记录结果
     */
    private CreditResp doAdjustLimitNotify(FocusLoanXDSyncSubmitCreditBO syncSubmitCreditBO) {
        LendTransBo lendTransBo = syncSubmitCreditBO.getLendTransBo();
        CreditInfo creditInfo = syncSubmitCreditBO.getCreditInfo();
        LendForm lendForm = lendTransBo.getLendForm();
        CreditForm creditForm = syncSubmitCreditBO.getCreditForm();

        String synKey = getRedisKey(creditForm);
        try {
            // 保证幂等 每次请求流水号相同
            String portraitApplyNo = lendTransBo.getLendProcess().getPortraitApplyNo();
            JSONObject dataJson = new JSONObject();
            lendTransBo.getDataJson().putIfAbsent("uid", creditForm.getUid());
            dataJson.put(GwParamKeyConstant.FILE_PATH, lendTransBo.getDstPath());
            dataJson.put(GwParamKeyConstant.CONTRACT_INFO, lendTransBo.getContractNames());
            dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
            CreditLimitAdjustReq creditLimitAdjustReq = CreditLimitAdjustReq.builder()
                    .applyNo(portraitApplyNo)
                    .creditInfo(creditInfo)
                    .dataJson(dataJson)
                    .build();

            CreditPortraitResult creditPortraitResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(),
                    TransCodeEnum.PROMOTE_APPLY, JSONObject.toJSONString(creditLimitAdjustReq), CreditPortraitResult.class);

            if (creditPortraitResult != null && Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL).contains(creditPortraitResult.getStatus())) {
                lendTransBo.getLendProcess().setCreditPortraitResult(creditPortraitResult);
                // 授信完成删除redis
                redisSerivce.delete(new String[]{synKey});
                return CreditResp.builder()
                        .creditStatus(creditPortraitResult.getStatus().name())
                        .fundCreditNo(creditInfo.getCreditNo())
                        .message(creditPortraitResult.getRetMsg())
                        .applyNo(portraitApplyNo)
                        .lawId(portraitApplyNo)
                        .build();
            }
        } catch (Exception e) {
            log.info("调额记录申请失败-[{}]", e.getMessage());
        }
        return CreditResp.builder()
                .creditStatus(CreditPortraitStatusEnum.FAIL.name())
                .message("调额记录申请失败")
                .build();

    }

    private FocusLoanXDSyncSubmitCreditBO buildAdjustLimitSubmitCreditBO(CreditForm creditForm) {
        String uid = creditForm.getUid();
        String bizType = BusinessTypeEnum.CASH.name();
        LendTransBo lendTransBo = buildLendTransBo(creditForm, false);
        // 调额流水号
//        String adJustLimitApplyNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.CREDIT_PORTRAIT);
//        lendTransBo.getLendProcess().setPreGenPortraitApplyNo(adJustLimitApplyNo);
        lendTransBo.getLendForm().setBizType(bizType);
        String assetId = standardGrayChecker.queryAssetIdByValue(creditForm.getChannel(), bizType);
        lendTransBo.getLendForm().setAssetId(assetId);
        // 调额默认查cash户
        CreditInfo creditInfo = queryCreditInfo(lendTransBo, bizType);
        CreditPortraitWithBLOBs creditPortrait =
                creditPortraitService.queryCreditPortraitWithBlobsByUidAndStatus(uid, Arrays.asList(StatusEnum.SUCCESS.name(), StatusEnum.UNKNOWN.name()));
        Tuple<Boolean, CreditPortraitWithBLOBs> checkBizSerialIsExist = checkBizSerialIsExist(creditForm);
        return FocusLoanXDSyncSubmitCreditBO.build()
                .setCreditInfo(creditInfo)
                .setCreditPortrait(creditPortrait)
                .setCreditForm(creditForm)
                .setCreditPortraitTuple(checkBizSerialIsExist)
                .setLendTransBo(lendTransBo)
                .setFacts(new HashMap<>());
    }


    /**
     * 执行同步申请
     *
     * @param creditForm 请求参数
     * @return {@link LendForm}
     */
    private CreditResp doSubmitCredit(CreditForm creditForm) {
        String synKey = getRedisKey(creditForm);
        try {
            // 保证幂等 每次请求流水号相同
            String creditApplyNo;
            if (redisSerivce.hasKey(synKey)) {
                creditApplyNo = redisSerivce.get(synKey);
            } else {
                creditApplyNo = sequenceUtil.getSeqNo(creditForm.getChannel(), BizSupportEnum.CREDIT_PORTRAIT);
                redisSerivce.set(synKey, creditApplyNo);
            }
            LendForm lendForm = buildLendForm(creditForm);
            CreditApplyInfoBo creditApplyInfoBo = buildCreditApplyInfoBo(lendForm, creditApplyNo);
            // 通过网关进行授信申请
            CreditPortraitResult creditPortraitResult = commonCreditPortraitService.creditPortraitApply(lendForm, creditApplyInfoBo);
            if (creditPortraitResult != null) {
                return CreditResp.builder()
                        .creditStatus(creditPortraitResult.getStatus().name())
                        .fundCreditNo(creditPortraitResult.getOpenId())
                        .message(creditPortraitResult.getRetMsg())
                        .applyNo(creditPortraitResult.getApplyNo())
                        // 增加审核编号返回
                        .lawId(creditPortraitResult.getLawId())
                        .build();
            }
        } catch (Exception e) {
            log.info("获取小贷uid异常-[{}]", e.getMessage());
        }
        return CreditResp.builder()
                .creditStatus(CreditPortraitStatusEnum.FAIL.name())
                .message("获取小贷uid异常")
                .build();
    }

    /**
     * 创建授信业务流
     *
     * @param lendTransBo lendTransBo
     * @param facts       facts
     * @param creditForm  creditForm
     */
    private void createBizFlow(LendTransBo lendTransBo, Map<String, Object> facts, CreditForm creditForm) {
        Map<String, String> creditBizKeyMap = configs.getUniteRiskControlBsKey();
        String bsKey = creditBizKeyMap.get(lendTransBo.getBank());
        // 创建并异步执行业务流
        bizFlowFactory.runBizFlow(lendTransBo.getBank(), bsKey,
                lendTransBo.getLendForm().getBizSerial() + KEY_JOIN + creditForm.getCreditType(), facts, lendTransBo);
    }

    /**
     * 创建交易记录
     *
     * @param lendTransBo
     */
    private void createTransLog(LendTransBo lendTransBo, CreditForm creditForm) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(lendTransBo.getBizSerial() + KEY_JOIN + creditForm.getCreditType());
        transLog.setTransType(TranType.LEND.toString());
        transLog.setSubTransType(BankEnum.FOCUS_PETTY_LOAN.name() + KEY_JOIN + TranType.LEND.name());
        transLog.setStageOrderNo(lendTransBo.getStageOrderNo());
        transLog.setResult(StageOrderStatus.UNKNOWN.name());
        transLog.setUid(lendTransBo.getUid());
        transLog.setAmount(lendTransBo.getLendForm().getAmount());
        transLog.setTryNo("0");
        transLog.setBank(BankEnum.FOCUS_PETTY_LOAN.name());
        transLog.setAssetId(BankEnum.FOCUS_PETTY_LOAN.name());
        transLogService.insertSelective(transLog);
    }

    /**
     * 校验指定场景下协议是否存在 （流水号 + 新模板 、uid + 新老模板）
     *
     * @return boolean
     */
    private boolean checkEsignNotExist(CreditForm creditForm) {
        List<String> oldTemplateCodes = getOldContractTemplateCodes(creditForm);
        List<String> newTemplateCodes = getNewContractTemplateCodes(creditForm);
        return contractSystemService.queryNeedUploadContractInfoByCreditType(
                creditForm.getUid(), creditForm.getBizSerial(), newTemplateCodes, oldTemplateCodes
        ).stream().noneMatch(r -> oldTemplateCodes.contains(r.getTemplateCode()));
    }

    /**
     * 获取新模板
     *
     * @param creditForm
     * @return
     */
    private List<String> getNewContractTemplateCodes(CreditForm creditForm) {
        List<String> result = new ArrayList<>();
        BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(creditForm.getChannel());
        List<String> templateCodes = Splitter.on(",").splitToList(bankInfoConfig.getNeedUploadCreditContractList());
        if (RH.equals(creditForm.getCreditType())) {
            result.add(templateCodes.get(0));
        } else if (CREDIT.equals(creditForm.getCreditType())) {
            result.add(templateCodes.get(1));
        }
        return result;
    }

    /**
     * 根据场景获取老模版key
     *
     * @param form
     * @return
     */
    private List<String> getOldContractTemplateCodes(CreditForm form) {
        BankInfoConfig config = bankInfoConfigs.getBankInfoConfig().get(form.getChannel());
        String[] contractGroups = config.getXdrhzxContractList().split("#");
        List<String> rhCodes = Splitter.on(",").splitToList(contractGroups[0]);
        List<String> zxCodes = Splitter.on(",").splitToList(contractGroups[1]);
        return RH.equals(form.getCreditType()) ? rhCodes :
                CREDIT.equals(form.getCreditType()) ? zxCodes :
                        Collections.emptyList();
    }


    /**
     * 检查记录是否存在
     *
     * @param bizSerial  流水号
     * @param creditType 查征场景
     * @return Tuple
     */
    private Tuple<Boolean, CreditPortraitWithBLOBs> checkRecordExist(String bizSerial, String creditType) {
        CreditPortraitWithBLOBs creditPortrait = creditPortraitService.queryCreditPortraitByBizSerialAndCreditType(bizSerial, creditType);
        if (creditPortrait != null && StringUtils.isNotBlank(creditPortrait.getRsv2())) {
            return new Tuple<>(true, creditPortrait);
        }
        return new Tuple<>(false, null);
    }

    private Tuple<Boolean, CreditPortraitWithBLOBs> checkBizSerialIsExist(CreditForm creditForm) {
        CreditPortraitWithBLOBs creditPortrait = creditPortraitService.queryCreditPortraitByBizSerial(creditForm.getBizSerial());
        if (creditPortrait != null && StringUtils.isNotBlank(creditPortrait.getRsv2())) {
            return new Tuple<>(true, creditPortrait);
        }
        return new Tuple<>(false, null);
    }

    /**
     * 构造放款请求参数
     *
     * @param creditForm 请求参数
     * @return {@link LendForm}
     */
    private LendForm buildLendForm(CreditForm creditForm) {
        LendForm lendForm = new LendForm();
        lendForm.setBank(creditForm.getChannel());
        lendForm.setUid(creditForm.getUid());
        lendForm.setBizSerial(creditForm.getBizSerial());
        return lendForm;
    }

    /**
     * 构建授信请求参数
     *
     * @param lendForm
     * @return
     */
    private CreditApplyInfoBo buildCreditApplyInfoBo(LendForm lendForm, String applyNo) {
        String uid = lendForm.getUid();
        String bank = lendForm.getBank();
        JSONObject dataJson = new JSONObject();
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);
        CardVo card = obtainCardService.getCardInfoByUid(uid);
        dataJson.put("userApplyInfoResp", userInfo);
        dataJson.put("cardInfo", card);
        return CreditApplyInfoBo.builder()
                .uid(uid)
                .bank(bank)
                .applyNo(applyNo)
                .prodCode(lendForm.getAssetId())
                .dataJson(dataJson)
                .applyDt(new Date())
                .lendProcessParam(new LendProcessParam())
                .build();
    }

    /**
     * 构建业务流上下文
     *
     * @param creditForm
     * @return
     */
    private LendTransBo buildLendTransBo(CreditForm creditForm, boolean isLoanCenter) {
        LendTransBo lendTransBo = new LendTransBo();
        lendTransBo.setBank(creditForm.getChannel());
        lendTransBo.setLendForm(buildLendForm(creditForm));
        JSONObject dataJson = new JSONObject();
        dataJson.put("creditScene", creditForm.getCreditScene());
        dataJson.put("creditType", creditForm.getCreditType());
        LendProcessParam lendProcessParam = new LendProcessParam();
        if (isLoanCenter) {
            dataJson.put("xdLoanOrderCreatedAt", new Date());
        }
        lendTransBo.setDataJson(dataJson);
        lendTransBo.setLendProcess(lendProcessParam);
        return lendTransBo;
    }

    /**
     * 填充业务流输入项
     *
     * @param creditForm
     * @param needCreditApply
     * @return
     */
    private Map<String, Object> buildFacts(CreditForm creditForm, boolean needCreditApply, boolean needPettyLoan) {
        Map<String, Object> facts = new HashMap<>(8);
        // 如果提审数据为空，需要走授信流程
        facts.put(DecisionInputConstant.NEED_CREDIT_APPLY, needCreditApply ? YesNoEnum.YES.name() : YesNoEnum.NO.name());
        // 借款流程中判断是否需要上传征信协议，需要授信就无需上传协议，需要授信FBP借款就需要上传，保持协议有效性
        facts.put(DecisionInputConstant.FILE_TRANSFER_TO_DO, needCreditApply ? YesNoEnum.NO.name() : YesNoEnum.YES.name());
        // 是否需要走假小贷放款
        facts.put(DecisionInputConstant.FACT_NEED_PETTY_LOAN, needPettyLoan ? YesNoEnum.YES.name() : YesNoEnum.NO.name());
        // 是否走新流程
        facts.put(DecisionInputConstant.FACT_IS_NEW_FLOW, YesNoEnum.YES.name());
        // 授信场景，贷前、贷中(需要走FBP放款)
        facts.put(DecisionInputConstant.CREDIT_SCENE, creditForm.getCreditScene());
        facts.put(DecisionInputConstant.CREDIT_TYPE, creditForm.getCreditType());
        return facts;
    }

    /**
     * 构建失败的返回
     *
     * @return {@link CreditResp}
     */
    public CreditResp buildFailedResp(String message) {
        CreditResp creditResp = new CreditResp();
        creditResp.setCreditStatus(CreditPortraitStatusEnum.FAIL.name());
        creditResp.setMessage(message);
        return creditResp;
    }

    /**
     * 将重复的响应构建逻辑抽取为方法
     *
     * @param creditPortrait
     * @return
     */
    public CreditResp buildSuccessResp(CreditPortraitWithBLOBs creditPortrait) {
        CreditPortraitRespBo creditPortraitRespBo = creditPortraitService.parseRespInfoToBo(creditPortrait.getRespInfo());
        return CreditResp.builder()
                .message(creditPortrait.getMessage())
                .fundCreditNo(creditPortrait.getRsv2())
                .creditStatus(StatusEnum.SUCCESS.name())
                .lawId(Optional.ofNullable(creditPortraitRespBo).map(CreditPortraitRespBo::getLawId).orElse(null))
                .build();
    }

    public CreditResp buildSuccessRespByCreditInfo(CreditInfo creditInfo) {
        return CreditResp.builder()
                .fundCreditNo(creditInfo.getCreditNo())
                .creditStatus(StatusEnum.SUCCESS.name())
                .build();
    }

    public CreditResp buildEsignNotExistResp(CreditForm creditForm) {
        return CreditResp.builder()
                .message(String.format(ESIGN_NOT_EXIST_MESSAGE, creditForm.getCreditScene(),
                        creditForm.getChannel(), creditForm.getCreditType()))
                .creditStatus(StatusEnum.SUCCESS.name())
                .build();
    }


    /**
     * 获取本次提交订单的信息，从riskbizcore获取/riskbizocre/loan/query
     * 请求字段：订单号
     *
     * @param orderNo
     * @return
     */
    public RiskLoanAuditResp queryLoanAuditBo(String orderNo) {
        return riskBizCoreSystemService.getLoanAuditResult(orderNo);
    }

    /**
     * 获取借款的提交参数，填充到借款的上下文中
     *
     * @param creditForm
     * @param lendTransBo
     * @param riskLoanAuditResp
     */
    private void covertLoanAuditParam(CreditForm creditForm, LendTransBo lendTransBo,
                                      RiskLoanAuditResp riskLoanAuditResp, String bizSerial) {
        LendForm lendForm = lendTransBo.getLendForm();
        String assetId = standardGrayChecker.queryAssetIdByValue(lendForm.getBank(), riskLoanAuditResp.getBusinessType());
        lendTransBo.setAssetId(assetId);
        // 订单号
        lendForm.setStageOrderNo(creditForm.getBizSerial());
        // 借款金额
        lendForm.setAmount(riskLoanAuditResp.getAmount());
        // 期次
        lendForm.setTotalStage(riskLoanAuditResp.getStage());
        // 产品类型
        lendForm.setBizType(riskLoanAuditResp.getBusinessType());
        // 流水号
        lendForm.setBizSerial(bizSerial);
        // 资金包
        lendForm.setAssetId(assetId);
    }

    private boolean hasOrderExist(String bizSerial) {
        if (stageOrderService.getStageOrderByOrderAndFund(bizSerial, null) != null) {
            log.info("已存在相同订单号的流水:{}", bizSerial);
            return true;
        }
        return false;
    }

    private void createStageOrder(LendTransBo lendTransBo, CreditForm creditForm) {
        LendForm form = lendTransBo.getLendForm();
        StageOrder stageOrder = new StageOrder();

        // 还呗订单号，贷中就是bizSerial
        stageOrder.setStageOrderNo(creditForm.getBizSerial());
        // 借款金额
        stageOrder.setAmount(form.getAmount());
        // 分期期数
        stageOrder.setTotalStage(form.getTotalStage());
        // 用户ID
        stageOrder.setUid(form.getUid());
        // 还呗状态
        stageOrder.setHbStatus(StagePlanStatusEnum.UNKNOWN.name());
        // 资方状态
        stageOrder.setFundStatus(StagePlanStatusEnum.UNKNOWN.name());
        // 资金方
        stageOrder.setFund(BankEnum.FOCUS_PETTY_LOAN.name());
        // 业务类型
        stageOrder.setBizType(form.getBizType());
        // 借款请求序号
        stageOrder.setBizSerial(form.getBizSerial() + KEY_JOIN + creditForm.getCreditType());
        // 资方的业务类型
        stageOrder.setAssetId(BankEnum.FOCUS_PETTY_LOAN.name());
        stageOrder.setTransSerial(lendTransBo.getLendProcess().getApplyNo());

        stageOrderService.insertSelective(stageOrder);

    }

    public CreditInfo queryCreditInfo(LendTransBo lendTransBo, String bizType) {
        // 查询对应的assetId
        String shareGroup = standardGrayChecker.queryShareGroup(lendTransBo.getBank(), bizType);
        lendTransBo.setShareGroup(shareGroup);


        return creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .bank(lendTransBo.getBank())
                .assetId(lendTransBo.getAssetId())
                .uid(lendTransBo.getUid())
                .shareGroup(lendTransBo.getShareGroup())
                .build());
    }

    /**
     * 获取redis key
     *
     * @param creditForm creditForm
     * @return String
     */
    private String getRedisKey(CreditForm creditForm) {
        return String.format(SYN_CREDIT_INDEX, creditForm.getChannel(), creditForm.getUid(),
                creditForm.getBizSerial());
    }

    /**
     * 通用处理校验逻辑
     *
     * @param creditForm creditForm
     * @return Tuple
     */
    private CreditResp generalVerification(CreditForm creditForm) {
        String bizSerial = creditForm.getBizSerial();
        String creditType = creditForm.getCreditType();
        // 相同流水号、查询类型是否有记录存在
        Tuple<Boolean, CreditPortraitWithBLOBs> creditPortraitTuple = checkRecordExist(bizSerial, creditType);
        if (creditPortraitTuple.getLeft()) {
            return buildSuccessResp(creditPortraitTuple.getRight());
        }
        // 校验协议是否存在
        if (checkEsignNotExist(creditForm)) {
            return buildEsignNotExistResp(creditForm);
        }
        return null;
    }

    /**
     * 设置审核 ID
     *
     * @param lawId
     * @param dataJson
     */
    private void setLawIdToDataJson(String lawId, JSONObject dataJson) {
        dataJson.put("lawId", lawId);
    }
}
