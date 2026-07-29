package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.diversion;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base.BfLendApplyDataAssembleCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitInput;
import cn.caijiajia.lendengine.service.impl.availabelimit.AvailableLimitServiceImpl;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


/**
 * 授信后轻资产额度校验
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_HEAVY_TO_LIGHT_AFTER_CHECK)
public class BfLendApplyHeavyToLightAfterCheckModule extends BfLendApplyDataAssembleCommonModule {

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private AvailableLimitServiceImpl availableLimitService;

    @Autowired
    private LendEngineLogSupport lendEngineLogSupport;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.HEAVY_TO_LIGHT_CHECK_SUCCESS);
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();

        // 额度校验
        if (limitCheck(input, lendApplyBo, processContext)) {
            // 未通过，继续轮询
            return createSuccessProcessResult();
        }

        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.HEAVY_TO_LIGHT_CHECK_SUCCESS, Boolean.TRUE);
        lendApplyBo.setHeavyToLightHeavy(Boolean.TRUE);
        return createSuccessProcessResult();
    }


    /**
     * 对借款申请进行额度检查
     *
     * @param input       借款申请输入参数，包含申请人信息和借款详情。
     * @param lendApplyBo 借款申请业务对象，封装了借款申请的详细状态和数据。
     * @return 校验不通过返回true；否则返回false
     */
    private boolean limitCheck(LendApplyCommitInput input, LendApplyBo lendApplyBo, ProcessContext<LendApplyCommitContext> processContext) {
        int availableLimit;
        // 轻资产预借款轮询流程 - 此时未贷中审核,lendApplyBo-account-limit未赋值
        boolean isLightPreLoanProcess = BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.PRE_LIGHT_LOAN).orElse(false);
        //额度系统值
        availableLimit = getUserLightTotalAvailableLimit(input, isLightPreLoanProcess, lendApplyBo);
        AvailableLimitInput availableLimitInput = buildAvailableLimitInput(input, availableLimit, lendApplyBo);
        //与资金撮合后值
        availableLimit = availableLimitService.calcSpecialAvailableLimitV2(availableLimitInput);
        if (isLightPreLoanProcess) {
            lendApplyBo.fetchAccount().setPreAvailableLimit(Math.max(availableLimit, 0));
        }
        if (BizFlowFieldGetter.lendAmount(input, lendApplyBo) > availableLimit) {
            lendEngineLogSupport.saveForLimitCheck(lendApplyBo.getStageOrderNo(), "可用额度小于借款额度,额度值:" + availableLimit);
            return true;
        }
        return false;
    }


    /**
     * 获取用户可用额度
     * 通过调用信用账户Feign客户端，查询用户的闪借额度信息。如果查询结果为空，则返回0，表示用户没有可用的闪借额度。
     *
     * @param input 借款申请的输入参数，包含用户ID等信息。
     * @return 用户可用的闪借额度，以整数形式表示。如果查询结果为空，则返回0。
     */
    private Integer getUserLightTotalAvailableLimit(LendApplyCommitInput input, boolean isLightPreLoanProcess, LendApplyBo lendApplyBo) {
        // 查询额度
        List<GetLimitResp> limitRespList = creditAccountFeignClient.listLimitsV1(GetLimitReq.builder()
                .uid(input.getUid())
                .businessTypes(Lists.newArrayList(BusinessTypeEnum.TT_CASH.name()))
                .requireMarketLimit(false)
                .build());
        if (limitRespList == null || limitRespList.isEmpty()) {
            return 0;
        }
        GetLimitResp userLimitAccount = limitRespList.get(0);
        if (null == userLimitAccount.getRiskAvailableAcl() || null == userLimitAccount.getRiskCreditAcl()) {
            log.warn("授信后额度校验额度为空异常: uid-{},userLimitAccount-{}", input.getUid(), JSON.toJSON(userLimitAccount));
        }
        // 轻资产预借款赋值
        if (isLightPreLoanProcess) {
            LendApplyBo.Account account = lendApplyBo.fetchAccount();
            account.setPreAvailableLimit(Math.max(userLimitAccount.getRiskAvailableAcl(), 0));
            account.setPreLimit(userLimitAccount.getRiskCreditAcl());
            account.setFrozen(userLimitAccount.getFrozen());
            account.setCustomerAvailableLimit(Math.max(userLimitAccount.getRiskAvailableAcl(), 0));
        }
        return userLimitAccount.getRiskAvailableAcl();
    }


    /**
     * 根据输入信息和可用限额构建可用限额输入对象。
     *
     * @param input          借款申请提交的输入信息。
     * @param availableLimit 可用的限额。
     * @param lendApplyBo    借款申请业务对象，包含银行路由信息等。
     * @return 构建的可用限额输入对象。
     */
    private AvailableLimitInput buildAvailableLimitInput(LendApplyCommitInput input, int availableLimit, LendApplyBo lendApplyBo) {
        // 获取银行路由信息
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = lendApplyBo.fetchBankRoute().getBankInfo();
        AvailableLimitInput availableLimitInput = new AvailableLimitInput();

        // 设置用户ID
        availableLimitInput.setUid(input.getUid());
        // 设置业务序列号，优先使用父业务序列号，若不存在则使用输入的业务序列号
        availableLimitInput.setBizSerial(null != lendApplyBo.getParentBizSerial() ? lendApplyBo.getParentBizSerial() : input.getBizSerial());
        // 设置业务类型
        availableLimitInput.setBizType(input.getBizType());
        // 设置账户类型
        availableLimitInput.setAccountType(BusinessTypeEnum.TT_CASH.name());
        // 设置资产银行信息
        availableLimitInput.setAssetBank(bankInfo.getBank());
        // 设置资产产品ID
        availableLimitInput.setAssetProductId(bankInfo.getAssetId());
        // 设置资金来源
        availableLimitInput.setLendSource(input.getLendSource());
        // 设置可用限额
        availableLimitInput.setAvailableLimit(availableLimit);

        return availableLimitInput;
    }

    /**
     * 组装轻资产类型的贷款申请的额度信息。
     * 此方法用于在贷款申请过程中，根据用户的输入和系统的限制条件，计算并设置用户可借款的额度。
     * 它从缓存中获取用户的额度信息，并根据这些信息更新贷款申请对象中的额度相关字段。
     *
     * @param lendApplyBo 贷款申请业务对象，包含了用户的账户信息和贷款申请的详细信息。
     * @param input       贷款申请提交的输入参数，包含了用户的标识、账户类型等关键信息。
     */
    protected void assembleLimitForLightLoan(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        // 从贷款申请业务对象中获取用户的账户信息。
        LendApplyBo.Account account = lendApplyBo.fetchAccount();

        // 通过缓存服务获取用户的额度信息，这里指定了只从远程缓存中获取。
        UserLimitAccount userLimitAccount = lendBizCacheProxyService.safetyUserLimitAccount(input.getBizSerial(), UserAccountGatherReq.builder()
                .uid(input.getUid())
                .accountType(account.getAccountType())
                .userAccType(calcUserAccType(input.getBank(), lendApplyBo.fetchAccount()))
                .productCd(account.getProductCd())
                .lendSource(input.getLendSource())
                .build(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE);

        // 更新账户对象中的预可用额度、预设额度和冻结额度，确保这些值是有效的（大于等于0）。
        // 此处轻资产取 TRAFFIC_TRANSFER 或 TT_CASH 额度
        account.setPreAvailableLimit(Math.max(userLimitAccount.getAvailableLimit(), 0));
        account.setPreLimit(userLimitAccount.getLimit());
        account.setFrozen(userLimitAccount.getFrozen());

        // 设置账户对象中的对客可用额度，这是用户实际可以借款的额度。
        // 对客额度
        account.setCustomerAvailableLimit(userLimitAccount.getCustomerAvailableLimit());
    }

}