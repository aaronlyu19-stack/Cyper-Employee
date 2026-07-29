package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardResult;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.domain.context.Context;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @description: 兜底决策节点
 * @author: wuqingwu
 * @create: 2022/09/07 13:51
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P130015)
public class CommonBindCardP130015ServiceImpl extends AbstractBizFlowServiceImpl {

    public static final String NEED_PAYMENT_CHANNEL_SEND_VCODE = "needPaymentChannelSendVcode";
    @Autowired
    private ICardTransService cardTransService;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P130015;
    }

    @Override
    public void initFacts(ProcessContext<Context> processContext) {
        BindCardApplyBo bindCardApplyBo = ((BindCardApplyContext) processContext.getRequestParam()).getBindCardApplyBo();
        BindCardResult bindCardResult = bindCardApplyBo.getBindCardResult();
        //只有在资金渠道绑卡返回<已绑定不发码>时需要走payment渠道兜底发码。
        if(TransChannelEnum.DOCKING == bindCardApplyBo.getTransChannel() && bindCardResult.getResult().isSuccessStatus() && !bindCardResult.getSendVcode()){
            bindCardApplyBo.setTransChannel(TransChannelEnum.PAYMENT);
            bindCardApplyBo.setPaymentSendVcodeForFailed(Boolean.TRUE);
            bindCardApplyBo.setDockingDefaultCard(Boolean.FALSE);
            processContext.getFacts().put(NEED_PAYMENT_CHANNEL_SEND_VCODE,true);
            //该场景添加参数，后续添加资方绑定关系
            Map<String, Object> reqExtInfo = bindCardApplyBo.getReqExtInfo();
            reqExtInfo.put(CommonConst.NEED_FUND_RELATION,Boolean.TRUE);
            //更新数据库
            cardTransService.updateByTransSerial(CardTrans.builder()
                    .transSerial(bindCardApplyBo.getTransSerial())
                    .transChannel(bindCardApplyBo.getTransChannel())
                    .extInfo(reqExtInfo)
                    .build());
            return;
        }
        processContext.getFacts().put(NEED_PAYMENT_CHANNEL_SEND_VCODE,false);
    }

    @Override
    public ProcessResult process(BindCardApplyContext bindCardApplyContext) {
        return createSuccessProcessResult();
    }

}