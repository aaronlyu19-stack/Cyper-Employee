package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.bo.card.BindDefaultCardBo;
import cn.caijiajia.paymentengine.domain.context.BindDefaultCardContext;
import cn.caijiajia.paymentengine.domain.context.Context;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.feign.impl.BankGateWayFeignClient;
import cn.caijiajia.paymentengine.service.constants.RouteFactConstants;
import cn.caijiajia.paymentengine.service.flowtrace.FlowTraceProxy;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Optional;

/**
 * @description: 策略输入项处理
 * @author: wuqingwu
 * @create: 2021/12/01 15:39
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_STRATEGY_NODE_P900010)
public class CommonBindCardStrategyP900010ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private BankGateWayFeignClient bankGateWayFeignClient;
    @Autowired
    private PaymentEngineConfigFunctions configFunctions;
    @Autowired
    private FlowTraceProxy flowTraceProxy;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_STRATEGY_NODE_P900010;
    }

    @Override
    public void initFacts(ProcessContext<Context> processContext) {
        //绑卡策略入参
        if(processContext.getRequestParam() instanceof BindCardApplyContext){
            BindCardApplyBo bindCardApplyBo = ((BindCardApplyContext) processContext.getRequestParam()).getBindCardApplyBo();
            Map<String, Object> routeFacts = Maps.newHashMap();
            routeFacts.put(RouteFactConstants.BIND_CARD_SCENE_CODE, bindCardApplyBo.getSceneCode());
            routeFacts.put(RouteFactConstants.BIND_CARD_SUB_SCENE_CODE, bindCardApplyBo.getSubSceneCode());
            routeFacts.put(RouteFactConstants.BIND_CARD_TRANS_TYPE, bindCardApplyBo.getTransType().name());
            routeFacts.put(RouteFactConstants.BIND_CARD_SUB_TRANS_TYPE, bindCardApplyBo.getSubTransType().name());
            routeFacts.put(RouteFactConstants.BIND_CARD_ASSET_BANK, bindCardApplyBo.getAssetBank() != null ? bindCardApplyBo.getAssetBank().name() : null);
            routeFacts.put(RouteFactConstants.BIND_CARD_ASSET_ID, bindCardApplyBo.getAssetId());
            routeFacts.put(RouteFactConstants.BIND_CARD_PROTOCOL_PAYMENT_CONFIG, bindCardApplyBo.isProtocolPaymentConfig());
            routeFacts.put(RouteFactConstants.BIND_CARD_ASSET_REPAY_CARD_CONFIG, configFunctions.assetRepayCardConfigEnabled(bindCardApplyBo.getAssetBank(),bindCardApplyBo.getAssetId()));
            routeFacts.put(RouteFactConstants.BIND_CARD_PAYMENT_SIGN_CHANNEL, CollectionUtils.isNotEmpty(bindCardApplyBo.getPaymentSignChannelList()) ?  bindCardApplyBo.getPaymentSignChannelList().get(0) : null);
            routeFacts.put(RouteFactConstants.BIND_CARD_DOCKING_SINGED, checkFundSign(bindCardApplyBo.getUid(),bindCardApplyBo.getAssetBank(),bindCardApplyBo.getCardNo(),bindCardApplyBo.isProtocolPaymentConfig()));
            routeFacts.put(RouteFactConstants.BIND_CARD_ASSET_TYPE, configFunctions.getAssetType(bindCardApplyBo.getAssetBank(),bindCardApplyBo.getAssetId()));

            processContext.addFacts(routeFacts);
            return;
        }
        //设置默认卡策略入参
        if(processContext.getRequestParam() instanceof BindDefaultCardContext){
            BindDefaultCardBo bindDefaultCardBo = ((BindDefaultCardContext) processContext.getRequestParam()).getBindDefaultCardBo();
            Map<String, Object> routeFacts = Maps.newHashMap();
            routeFacts.put(RouteFactConstants.BIND_CARD_TRANS_TYPE, bindDefaultCardBo.getTransType().name());
            routeFacts.put(RouteFactConstants.BIND_CARD_ASSET_BANK, bindDefaultCardBo.getAssetBank() != null ? bindDefaultCardBo.getAssetBank().name() : null);
            routeFacts.put(RouteFactConstants.BIND_CARD_ASSET_ID, bindDefaultCardBo.getAssetId());
            routeFacts.put(RouteFactConstants.BIND_CARD_PROTOCOL_PAYMENT_CONFIG, queryBankProtocol(bindDefaultCardBo.getAssetBank(),bindDefaultCardBo.getAssetId()));
            routeFacts.put(RouteFactConstants.BIND_CARD_ASSET_REPAY_CARD_CONFIG, configFunctions.assetRepayCardConfigEnabled(bindDefaultCardBo.getAssetBank(),bindDefaultCardBo.getAssetId()));
            routeFacts.put(RouteFactConstants.BIND_CARD_ASSET_TYPE, configFunctions.getAssetType(bindDefaultCardBo.getAssetBank(),bindDefaultCardBo.getAssetId()));
            processContext.addFacts(routeFacts);
        }
    }


    public Boolean checkFundSign(String uid, BankEnum bank, String cardNo,boolean protocolPaymentConfig){
        if(!protocolPaymentConfig){
            return Boolean.FALSE;
        }
        if(bank == null || BankEnum.SELF == bank || StringUtils.isBlank(cardNo)){
            return null;
        }
        return bankGateWayFeignClient.checkFundSigned(uid, bank, cardNo);
    }

    private boolean queryBankProtocol(BankEnum assetBank, String assetId) {
        if(assetBank == null || BankEnum.SELF == assetBank || StringUtils.isBlank(assetId)){
            return false;
        }
        Optional<LendRule> lendRuleOpt = configFunctions.fetchLendRule(assetBank.name(), assetId);
        return lendRuleOpt.filter(lendRule -> BooleanUtils.isTrue(lendRule.getProtocolPaymentConfig())).isPresent();
    }


    @Override
    public ProcessResult process(Context context) {
        //埋点
        if(context instanceof BindCardApplyContext){
            flowTraceProxy.channelStrategyNode((BindCardApplyContext) context);
        }
        return createSuccessProcessResult();
    }
}