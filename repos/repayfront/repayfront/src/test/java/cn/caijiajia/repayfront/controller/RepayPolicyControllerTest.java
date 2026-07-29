package cn.caijiajia.repayfront.controller;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.status.AuditPolicyMgrOperate;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleMgrPost;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionCode;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.*;
import cn.caijiajia.repayfront.controller.builder.AuditPolicyFormBuilder;
import cn.caijiajia.repayfront.controller.builder.PolicySectionBuilder;
import cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.req.MgrAuditPolicyPostReq;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Test;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/4/23 18:04
 **/
public class RepayPolicyControllerTest {

    @Test
    public void mainGet() {
    }

    @Test
    public void post() {

        MgrAuditPolicyPostReq req = new MgrAuditPolicyPostReq();
        req.setOperator("lmlTest");

        AuditPolicyArticleMgrPost mgrPost = new AuditPolicyArticleMgrPost();
        mgrPost.setPolicyCode("temp_code");
        mgrPost.setPolicyName("策略名称演示");
        mgrPost.setPriority(1);
        mgrPost.setMgrOperate(AuditPolicyMgrOperate.OFFLINE);

        AuditPolicyForm form = AuditPolicyFormBuilder.builder()

                .addPolicySection(PolicySectionBuilder.builder()
                        .setSectionCode(AuditPolicySectionCode.BIZ_TYPE)
                        .addOption(AuditPolicyBizTypeOption.BALANCE_TRANSFER, Lists.newArrayList())
                        .addOption(AuditPolicyBizTypeOption.BUSINESS_LOAN, Lists.newArrayList())
                        .addOption(AuditPolicyBizTypeOption.CASH, Lists.newArrayList())
                        .addOption(AuditPolicyBizTypeOption.CREDIT_TRANSACTION, Lists.newArrayList())
                        .addOption(AuditPolicyBizTypeOption.ENJOY_PAY, Lists.newArrayList())
                        .addOption(AuditPolicyBizTypeOption.HUGE_LOAN, Lists.newArrayList())
                        .build())

                .addPolicySection(PolicySectionBuilder.builder()
                        .setSectionCode(AuditPolicySectionCode.CUSTOMER_GROUP)
                        .addOption(AuditPolicyCustomerGroupOption.ALL, Lists.newArrayList())
                        .addOption(AuditPolicyCustomerGroupOption.MAGIC, Lists.newArrayList("test_magic1", "test_magic2"))
                        .addOption(AuditPolicyCustomerGroupOption.UID, Lists.newArrayList())
                        .addOption(AuditPolicyCustomerGroupOption.UID_PREFIX, Lists.newArrayList("123", "qweqw"))
                        .build())

                .addPolicySection(PolicySectionBuilder.builder()
                        .setSectionCode(AuditPolicySectionCode.ASSET_BANK)
                        .addOption(AuditPolicyAssetBankOption.ASSET_ID, Lists.newArrayList(BankEnum.FOCUS_LOAN.name(), BankEnum.ZRB.name()))
                        .addOption(AuditPolicyAssetBankOption.ALL, null)
                        .build())

                .addPolicySection(PolicySectionBuilder.builder()
                        .setSectionCode(AuditPolicySectionCode.EARLY_SETTLE_DATE)
                        .addOption(AuditPolicyEarlySettleOption.DATE_INTERVAL, Lists.newArrayList("8"))
                        .build())

                .addPolicySection(PolicySectionBuilder.builder()
                        .setSectionCode(AuditPolicySectionCode.LEND_COUPON)
                        .addOption(AuditPolicyCouponOption.NONE, Lists.newArrayList())
                        .addOption(AuditPolicyCouponOption.FIXED_RATE_COUPON, Lists.newArrayList())
                        .addOption(AuditPolicyCouponOption.INTEREST_DISCOUNT_COUPON, Lists.newArrayList())
                        .build())

                .addPolicySection(PolicySectionBuilder.builder()
                        .setSectionCode(AuditPolicySectionCode.LEND_DATE)
                        .addOption(AuditPolicyLendDateOption.START, Lists.newArrayList("2019-08-08"))
                        .addOption(AuditPolicyLendDateOption.END, Lists.newArrayList("2020-08-08"))
                        .build())

                .addPolicySection(PolicySectionBuilder.builder()
                        .setSectionCode(AuditPolicySectionCode.ORDER_STAGE)
                        .addOption(AuditPolicyOrderStageOption.STAGE_9, null)
                        .addOption(AuditPolicyOrderStageOption.STAGE_1, null)
                        .addOption(AuditPolicyOrderStageOption.STAGE_6, null)
                        .addOption(AuditPolicyOrderStageOption.STAGE_12, null)
                        .build())

                .setMatchSection(PolicySectionBuilder.builder()
                        .setMatchAction(PolicyMatchActionCode.MANUAL_AUDIT, null)
                        .setMatchAction(PolicyMatchActionCode.AUTO_REJECTED, Lists.newArrayList("30", "测试系统审批拒绝话术，"))
                        .build())
                .build();

        mgrPost.setAuditPolicyForm(form);
    }
}