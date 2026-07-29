package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.stageorderconfirm;

import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.bo.TransResult;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendResultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.LoanCoreStageOrderConfirmService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.service.loan.NewConfirmOrderReq;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_STAGE_ORDER_CONFIRM_FLASH_PAY)
public class BfLendApplyStageOrderConfirmFlashPayModule extends BfLendApplyStageOrderConfirmBaseModule {

    @Autowired
    private LoanCoreStageOrderConfirmService loanCoreStageOrderConfirmService;

    @Autowired
    private BfLendApplyBaseDoLendResultModule baseDoLendResultModule;

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private Configs configs;

    @Override
    protected NewConfirmOrderReq buildNewConfirmOrderReq(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        Optional<Coupon> coupon = bizFlowBizPojoGetter.notSpecialCoupon(input, lendApplyBo);
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.LendRecordDataBo.DockingResult dockingResult = lendApplyBo.fetchLendRecordDataBo().fetchDockingResult();
        NewConfirmOrderReq newConfirmCreateOrderReq = new NewConfirmOrderReq();
        coupon.ifPresent(item -> {
            newConfirmCreateOrderReq.setCoupon(loanCoreStageOrderConfirmService.buildCouponForLoanCord(item));
            newConfirmCreateOrderReq.setCouponInput(item);
        });
        newConfirmCreateOrderReq.setOrderNo(lendApplyBo.getStageOrderNo());
        newConfirmCreateOrderReq.setBank(lendRecordDataBo.getBank());
        newConfirmCreateOrderReq.setAssetId(lendRecordDataBo.getAssetId());
        newConfirmCreateOrderReq.setCreationSerial(input.getBizSerial());
        newConfirmCreateOrderReq.setLendCardId(lendRecordDataBo.getLendCardId());
        newConfirmCreateOrderReq.setLendFundCode(dockingResult.getLendFundCode());
        BankStageOrderBo bankOrderInfoBo = dockingResult.getBankStageOrderBo();
        if (Objects.isNull(bankOrderInfoBo) && LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.QUERY_BANK_STAGE_ORDER, input.getBizSerial(), configs.getFunGraySwitchNew())) {
            bankOrderInfoBo = queryBankStageOrder(lendApplyBo, input);
            dockingResult.setBankStageOrderBo(bankOrderInfoBo);
        }
        newConfirmCreateOrderReq.setBankOrderInfoBo(bankOrderInfoBo);
        newConfirmCreateOrderReq.setLendDate(BizFlowFieldGetter.dockingLendDate(input, lendApplyBo));
        newConfirmCreateOrderReq.setOuterRiskCode(lendApplyBo.fetchLoanAudit().getApiRejectHlOwner());
        return newConfirmCreateOrderReq;
    }

    /**
     * 查询订单放款状态
     *
     * @param lendApplyBo 借款申请订单信息
     * @param input       借款提交确认参数
     * @return 订单放款状态
     */
    public BankStageOrderBo queryBankStageOrder(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        BankStageOrderBo bankStageOrderBo = null;
        try {
            // 查资金获取放款结果
            UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
            Map<String, Object> queryResult = baseDoLendResultModule.queryDockingNotifyResult(input, lendApplyBo, userInfo, null);
            TransResult transResult = baseDoLendResultModule.getTransResult(queryResult, null);
            if (Objects.nonNull(transResult) && Objects.nonNull(transResult.getBankStageOrderBo())) {
                bankStageOrderBo = transResult.getBankStageOrderBo();
            }
        } catch (Exception e) {
            log.warn("放款入账查询订单放款状态异常，{},{}", JSON.toJSONString(lendApplyBo), JSON.toJSONString(input), e);
        }
        return bankStageOrderBo;
    }
}
