package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubLoanReceiptService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 联合贷额度刷新服务，处理牵头行和联合行的额度更新逻辑
 * 牵头行直接查询小贷的额度同步接口
 * 联合行需要拿子分期表或子借据表计算额度
 *
 * @author 黄士民
 * @date 2025/5/21 11:18
 */
@Slf4j
@Service
public class JointLoanCreditLimitService {

    @Autowired
    private AccountLimitQueryService accountLimitQueryService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private StageService stageService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private SubLoanReceiptService subLoanReceiptService;

    @Autowired
    private SubRepayPlanService subRepayPlanService;

    @Autowired
    private ConfigurationService configurationService;

    /**
     * 刷新可用额度，分别更新牵头行和联合行的额度
     *
     * @param basicConfig 联合行配置信息
     * @param bank        主资方，当前方法未使用该参数
     * @param uid         用户唯一标识
     * @param assetId     主资金包标识
     */
    public void availableLimitRefresh(FundConfigBasicConfig basicConfig, String bank, String uid, String assetId) {
        // 从联合行配置中获取合作伙伴基础配置模块
        PartnerBasicConfigModule partnerBasicConfigModule = basicConfig.getPartnerBasicConfigModule();
        // 更新牵头行额度
        String leadBank = partnerBasicConfigModule.getLeadBank();
        updateLeadBankLimit(leadBank, uid);

        // 更新联合贷额度
        String jointBank = partnerBasicConfigModule.getJointBank();
        FundConfigLendConfig lendConfig = configurationService.getLendConfig(jointBank, assetId);
        // 非循环额度，可不更新额度
        if (!"circle".equals(lendConfig.getCreditBasicConfigModule().getCreditRules())) {
            return;
        }
        updateJointBankLimit(jointBank, uid, assetId);
    }

    /**
     * 更新联合行额度
     *
     * @param jointBank 联合行名称
     * @param uid       用户唯一标识
     * @param assetId   资金包标识
     */
    private void updateJointBankLimit(String jointBank, String uid, String assetId) {
        try {
            // 设置当前线程的数据库键为联合行名称
            DbKeyThreadlocalStore.setBankThreadLocal(jointBank);

            // 查询用户授信成功的记录
            CreditInfo creditInfo = this.creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                    .uid(uid).bank(jointBank)
                    .assetId(assetId).build());
            // 如果用户授信成功记录不存在，记录警告日志并返回
            if (null == creditInfo) {
                log.warn("用户授信成功记录不存在,{}", uid);
                return;
            }
            // 查询分期订单列表
            List<StageOrder> stageOrders = queryStageOrders(uid, creditInfo, jointBank);
            // 如果分期订单列表为空，直接返回
            if (CollectionUtils.isEmpty(stageOrders)) {
                return;
            }
            // 用于累加已使用的本金
            AtomicInteger sumPrincipal = new AtomicInteger();
            // 重新计算分期订单已使用的额度
            recalculateStageOrderLimit(stageOrders, sumPrincipal);

            // 查询成功的子借据列表
            List<SubLoanReceipt> subLoanReceiptList = subLoanReceiptService.querySuccessLoanReceiptByUidAndSubFund(uid, jointBank, Arrays.asList(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.PAY_OFF.name()));
            // 重新计算子借据已使用的额度
            recalculateSubLoanLimit(subLoanReceiptList, sumPrincipal);

            // 计算可用额度，授信额度减去已使用的本金
            int sum = creditInfo.getCreditLimit() - sumPrincipal.get();
            // 如果可用额度小于0，将其置为0
            if (sum < 0) {
                sum = 0;
            }
            // 如果可用额度大于授信额度，将其置为授信额度
            if (sum > creditInfo.getCreditLimit()) {
                sum = creditInfo.getCreditLimit();
            }
            // 更新用户的可用额度
            this.creditInfoService.updateCreditAvailableAmount(creditInfo, new BigDecimal(sum));
        } finally {
            // 清除当前线程的数据库键
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 重新计算子借据已使用的额度
     *
     * @param subLoanReceiptList 子借据列表
     * @param sumPrincipal       用于累加已使用本金的原子整数
     */
    private void recalculateSubLoanLimit(List<SubLoanReceipt> subLoanReceiptList, AtomicInteger sumPrincipal) {
        // 过滤出处于放款中的子借据
        subLoanReceiptList.stream().filter(subLoanReceipt -> StagePlanStatusEnum.LENDING.name().equals(subLoanReceipt.getFundStatus()))
                .forEach(subLoanReceipt -> {
                    // 查询子借据对应的还款计划列表
                    List<SubRepayPlanItemBo> subRepayPlans = subRepayPlanService.querySubRepayPlanBySubLoanNoAndSubFund(subLoanReceipt.getSubLoanReceiptNo(), subLoanReceipt.getSubFund());
                    // 如果还款计划列表为空，将子借据的放款金额累加到已使用本金中
                    if (CollectionUtils.isEmpty(subRepayPlans)) {
                        sumPrincipal.getAndAdd(subLoanReceipt.getSubFundLoanAmount());
                    } else {
                        // 计算处于放款中的还款计划的原始应还本金总和
                        int sum = subRepayPlans.stream().filter(subRepayPlan -> StagePlanStatusEnum.LENDING.name().equals(subRepayPlan.getFundStatus())).mapToInt(SubRepayPlanItemBo::getOrigDuePrincipal).sum();
                        // 将总和累加到已使用本金中
                        sumPrincipal.getAndAdd(sum);
                    }
                });
    }

    /**
     * 重新计算分期订单已使用的额度
     *
     * @param stageOrders  分期订单列表
     * @param sumPrincipal 用于累加已使用本金的原子整数
     */
    private void recalculateStageOrderLimit(List<StageOrder> stageOrders, AtomicInteger sumPrincipal) {
        // 过滤出处于放款中的分期订单
        stageOrders.stream().filter(stageOrder -> StagePlanStatusEnum.LENDING.name().equals(stageOrder.getFundStatus()))
                .forEach(stageOrder -> {
                    // 查询分期订单对应的分期计划列表
                    List<StagePlan> stagePlans = this.stageService.queryStagePlansByStageOrderNo(stageOrder.getStageOrderNo());
                    // 如果分期计划列表为空，将分期订单的金额累加到已使用本金中
                    if (CollectionUtils.isEmpty(stagePlans)) {
                        sumPrincipal.getAndAdd(stageOrder.getAmount());
                    } else {
                        // 计算处于放款中的分期计划的本金总和
                        int sum = stagePlans.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus())).mapToInt(StagePlan::getPrincipal).sum();
                        // 将总和累加到已使用本金中
                        sumPrincipal.getAndAdd(sum);
                    }
                });
    }

    /**
     * 查询分期订单列表
     *
     * @param uid        用户唯一标识
     * @param creditInfo 用户授信信息
     * @param jointBank  联合行名称
     * @return 分期订单列表
     */
    private List<StageOrder> queryStageOrders(String uid, CreditInfo creditInfo, String jointBank) {
        // 如果授信信息中的共享组为空，查询用户所有成功的分期订单
        if (StringUtils.isBlank(creditInfo.getShareGroup())) {
            return this.stageService.querySuccessStageOrdersByUid(uid);
        } else {
            // 根据联合行和共享组查询资产ID列表
            List<String> assetIdList = standardGrayChecker.queryAssetIdByShareGroup(jointBank, creditInfo.getShareGroup());
            // 根据用户ID、资产ID列表和状态查询分期订单
            return stageOrderService.getOrdersByUidAndAssetIdAndHbStatus(uid, assetIdList, Arrays.asList(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.PAY_OFF.name()));
        }
    }

    /**
     * 更新牵头行额度
     *
     * @param leadBank 牵头行名称
     * @param uid      用户唯一标识
     */
    private void updateLeadBankLimit(String leadBank, String uid) {
        try {
            // 设置当前线程的数据库键为牵头行名称
            DbKeyThreadlocalStore.setBankThreadLocal(leadBank);
            // 查询用户的授信信息
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(uid, leadBank, null, "SHARE_CASH");
            // 获取账户信息以更新额度
            accountLimitQueryService.getAccountInfo(creditInfo);
        } finally {
            // 清除当前线程的数据库键
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
