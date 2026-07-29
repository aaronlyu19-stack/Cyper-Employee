package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.payment.PaymentService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.fundcore.constant.CommonConstant.CHANGE_REPAY_CARD_BEFORE_CONTRACT_NO_SYNC;
import static cn.caijiajia.fundcore.constant.StageOrderExtendConstant.LEND_SOURCE;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.*;
import static cn.caijiajia.fundcore.enums.YesNoEnum.NO;
import static cn.caijiajia.fundcore.enums.YesNoEnum.YES;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.ASSET_ID;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.BANK;


/**
 * 重资产还款交易入口类
 *
 * @author liuchenglong
 * @date 2021/12/29 上午11:32
 */
@Service
public class FundStandardRepayEntranceProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private BankInfoConfigs bankInfoConfigs;

    @Autowired
    private Configs configs;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    public static final String NEED_CHANGE_REPAY_CARD = "needChangeRepayCard";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        // 还款入口参数处理
        dealRepayEntrance(processContext, repayTransBo);

        return createSuccessProcessResult();
    }

    /**
     * 还款入口处理
     *
     * @param processContext 还款处理上下文
     * @param repayTransBo   还款交易bo
     */
    public void dealRepayEntrance(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        repayTransBo.setStandardRepay(true);
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(repayTransBo.getOrderNo());
        repayTransBo.setRepayStartTime(new Date());
        repayTransBo.setRepayCardNoEqualsLendCardNo(StringUtils.equals(stageOrder.getLendCardNo(), repayTransBo.getRepayReq().getCardNo()));
        repayTransBo.setAssetId(stageOrder.getAssetId());
        repayTransBo.setLoanNo(stageOrder.getLoanReceiptNo());
        repayTransBo.setOrderNo(stageOrder.getStageOrderNo());
        repayTransBo.setUid(stageOrder.getUid());
        // 还款校验灰度标志
        repayTransBo.setRepayCheckGrayFlag(standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), stageOrder.getFund(), stageOrder.getUid(), stageOrder.getAssetId()));
        RepayReq req = repayTransBo.getRepayReq();
        req.setOrderNo(stageOrder.getStageOrderNo());
        Optional.ofNullable(req.getRepayTypeEnum())
                .ifPresent(repayTypeEnum
                        -> repayTransBo.getDataJson().put("isOffRepay", RepayTypeEnum.OFFLINE.equals(repayTypeEnum)));

        String bank = repayTransBo.getBank();
        String assetId = repayTransBo.getAssetId();

        /*
         * 主要完成策略调用前，输入项facts的设值
         */
        Map<String, Object> factsMap = new HashMap<>(8);
        factsMap.put(BANK, bank);
        factsMap.put(ASSET_ID, assetId);
        String extendString = stageOrder.getExtend();
        if (StringUtils.isNotBlank(extendString)) {
            OrderExtendBo extend = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
            factsMap.put(LEND_SOURCE, extend.getLendSource());
        }
        // 以下两个输入项，组成一个还款前
        factsMap.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.REPAY);
        factsMap.put(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
        // 还款方式：线上or线下
        factsMap.put(DecisionInputConstant.FACT_REPAY_TYPE, req.getRepayTypeEnum());

        // 是否需要调用还款卡号变更
        factsMap.put(DecisionInputConstant.FACT_NEED_CHANGE_REPAY_CARD_FLAG, isNeedChangeRepayCard(bank) ? YES.name() : NO.name());

        // 还款协议号同步前变更还款卡
        factsMap.put(FACT_CHANGE_REPAY_CARD_BEFORE_CONTRACT_NO_SYNC,
                changeRepayCardBeforeContractNoSync(bank) ? YES.name() : NO.name());

        // 后续小贷非联合贷这边需要判断灰度
        // todo 小贷切扣
        boolean needPaymentDeduct = paymentService.needPaymentDeduct(bank, assetId, repayTransBo.getTransType(), stageOrder.getUid());
        // 还款是否走payment扣款
        factsMap.put(FACT_NEED_PAYMENT_DEDUCT, needPaymentDeduct ? YES.name() : NO.name());
        // 还款Payment扣款成功后执行个性流程
        factsMap.put(FACT_DO_AFTER_PAYMENT_SUCCESS, needPaymentDeduct && doAfterPaymentSuccess(bank, assetId)
                ? YES.name() : NO.name());
        // 是否联合贷
        factsMap.put(FACT_IS_JOINT_LOAN, Boolean.TRUE.equals(repayTransBo.getJointLoan()) ? YES.name() : NO.name());

        // 判断是否是动码后置流程，如果是，填充还款卡信息
        fillCardInfo(repayTransBo, factsMap);

        processContext.addFacts(factsMap);
        Map<String, Object> darkCheckExtInfoMap = new HashMap<>(8);
        darkCheckExtInfoMap.put("uid", stageOrder.getUid());
        repayTransBo.setDarkCheckExtInfoMap(darkCheckExtInfoMap);
    }

    /**
     * 填充还款卡信息
     *
     * @param repayTransBo 还款交易bo
     * @param factsMap     决策输入项
     */
    private void fillCardInfo(RepayTransBo repayTransBo, Map<String, Object> factsMap) {
        if (BooleanUtils.isNotTrue(repayTransBo.isVcodePostpositionAsset())) {
            return;
        }
        CustomerCardInfoBo customerCardInfoBo = fundCoreCustomerCardService.getCardByCardNo(repayTransBo.getUid(), repayTransBo.getRepayReq().getCardNo());
        if (Objects.isNull(customerCardInfoBo) || StringUtils.isBlank(customerCardInfoBo.getMobile())) {
            return;
        }
        repayTransBo.setRepayCardMobile(customerCardInfoBo.getMobile());
        factsMap.put(PHONE_NO, customerCardInfoBo.getMobile());
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    private boolean isNeedChangeRepayCard(String bank) {
        return configs.getBankAssetidList().containsKey(NEED_CHANGE_REPAY_CARD) && configs.getBankAssetidList().get(NEED_CHANGE_REPAY_CARD).contains(bank);
    }

    private boolean changeRepayCardBeforeContractNoSync(String bank) {
        List<String> bankList = configs.getBankAssetidList().get(CHANGE_REPAY_CARD_BEFORE_CONTRACT_NO_SYNC);
        return CollectionUtils.isNotEmpty(bankList) && bankList.contains(bank);
    }

    private BankInfoConfig getBankInfoConfig(String key) {
        return Optional.ofNullable(bankInfoConfigs.getBankInfoConfig())
                .map(v -> v.get(key)).orElse(null);
    }

    private boolean doAfterPaymentSuccess(String bank, String assetId) {
        String key = bank + "." + assetId;
        BankInfoConfig bankInfoConfig = getBankInfoConfig(key);
        if (bankInfoConfig == null) {
            bankInfoConfig = getBankInfoConfig(bank);
        }
        return Optional.ofNullable(bankInfoConfig)
                .map(BankInfoConfig::getDoAfterPaymentSuccess)
                .orElse(false);
    }

}
