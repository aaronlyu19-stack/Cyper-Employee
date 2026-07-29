package cn.caijiajia.fundcore.service.standard.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.CreditAccessResult;
import cn.caijiajia.fundcore.bo.credit.CustomerLevelBo;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.CreditAccessEnum;
import cn.caijiajia.fundcore.enums.UserTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.CustomerLevelServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * 授信准入Process
 *
 * @Author wangjingyuan
 * @Date 2019-10-25 17:09
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_PREPARE)
public class FundStandardCreditAccessProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    private static final Integer QUERY_ACCESS_TYPE = 1;
    private static final Integer QUERY_LIMIT_TYPE = 2;

    @Autowired
    protected Configs configs;
    @Autowired
    private CreditAccessService creditAccessService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CustomerLevelServiceFactory customerLevelServiceFactory;


    /**
     * 授信准入
     *
     * @param context     上下文
     * @param lendTransBo 业务参数
     * @return Process执行状态
     */
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            // 灰度内资方 依赖前置撞库的结果
            if (lendTransBo.getAlreadyAccess()) {
                return doCreditAccessV2(context, lendTransBo);
            }
            return doCreditAccess(context, lendTransBo);
        } catch (Exception e) {
            log.warn("授信准入执行异常", e);
            return createPausedProcessResult("授信准入执行异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 执行旧的授信准入逻辑
     *
     * @param context 上下文
     * @param lendTransBo 借出trans bo
     * @return {@link ProcessResult }
     */
    private ProcessResult doCreditAccess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        Tuple<CreditAccessEnum, CreditInfo> accessResult = creditAccessService.isCreditAccess(lendTransBo);
        if (accessResult.getLeft() == CreditAccessEnum.ACCESS) {
            context.addFact(DecisionInputConstant.NEED_CREDIT_APPLY, "SUCCESS");
            return createSuccessProcessResult();
        } else if (accessResult.getLeft() == CreditAccessEnum.UNKNOWN) {
            return createPausedProcessResult(lendTransBo.getBank() + "暂时无法授信");
            // 针对用户在别的渠道已从资方授信，我们直接取用户额度。
        } else if (accessResult.getLeft() == CreditAccessEnum.QUERY_LIMIT) {
            context.addFact(DecisionInputConstant.NEED_CREDIT_APPLY, "QUERY_LIMIT");
            return createSuccessProcessResult();
        } else {
            context.addFact(DecisionInputConstant.NEED_CREDIT_APPLY, "ALREADY_CREDIT");
            return createSuccessProcessResult();
        }
    }

    /**
     * 执行新的授信准入逻辑
     * 1、有准入结果的 根据结果设置facts
     * 2、
     * 3、
     *
     * @param context 上下文
     * @param lendTransBo lendTransBo
     * @return {@link ProcessResult }
     */
    private ProcessResult doCreditAccessV2(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        CreditInfo creditInfo = creditAccessService.getCreditInfo(lendTransBo);
        CreditAccessResult creditAccessResult = lendTransBo.getCreditAccessResult();
        // 将准入结果挂到 LendProcessParam，传递 fundSerialNo 给后续授信流程
        LendProcessParam lendProcess = lendTransBo.getLendProcess();
        if (lendProcess != null) {
            lendProcess.setCreditAccessResult(creditAccessResult);
        }
        context.addFact(DecisionInputConstant.NEED_CREDIT_APPLY, "SUCCESS");
        // 没有准入结果（接口超时） 需要走授信
        if (creditAccessResult == null || creditAccessResult.getIsTimeOut()) {
            return createSuccessProcessResult();
        }
        // 保存新老户信息
        creditInfoService.updateCreditInfo(creditInfo.getId(), getUserFlag(creditAccessResult.getAccessType()));
        // 保存客户等级
        CustomerLevelBo customerLevelBo = CustomerLevelBo.build().setUid(creditInfo.getUid()).setBank(creditInfo.getChannel());
        CustomerLevelDto customerLevelDto = customerLevelServiceFactory.getCustomerLevelService(creditInfo.getChannel())
                .getCustomerLevel(customerLevelBo);
        customerLevelServiceFactory.getCustomerLevelService(creditInfo.getChannel()).saveCustomerLevel(customerLevelDto);

        if (creditAccessResult.getAccessType() != null && QUERY_LIMIT_TYPE.equals(creditAccessResult.getAccessType())) {
            context.addFact(DecisionInputConstant.NEED_CREDIT_APPLY, "QUERY_LIMIT");
            return createSuccessProcessResult();
        }
        return createSuccessProcessResult();
    }

    private String getUserFlag(Integer accessType) {
        String userFlag = UserTypeEnum.NEW_USER.getCode();
        if (QUERY_LIMIT_TYPE.equals(accessType) || QUERY_ACCESS_TYPE.equals(accessType)) {
            userFlag = UserTypeEnum.OLD_USER.getCode();
        }
        return userFlag;
    }

}
