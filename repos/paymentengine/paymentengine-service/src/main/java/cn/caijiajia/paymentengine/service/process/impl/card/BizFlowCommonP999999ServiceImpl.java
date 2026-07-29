package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.domain.context.Context;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @description: 统一收尾节点
 * @author: wuqingwu
 * @create: 2021/11/05 11:52
 */
@Slf4j
@Process(BizFlowConstants.COMMON_PROCESS_NODE_P999999)
public class BizFlowCommonP999999ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private ICardTransService cardTransService;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_PROCESS_NODE_P999999;
    }

    @Override
    public ProcessResult process(Context context) {
        CardTrans cardTrans = null;
        if(context instanceof OneClickBindCardContext){
            cardTrans = cardTransService.getByBizSerial(context.getBizSerial());
            cardTransService.updateByTransSerial(buildCardTrans(cardTrans));
        }
        if(context instanceof BindCardConfirmContext){
            BindCardConfirmBo cardConfirmBo = ((BindCardConfirmContext) context).getBindCardConfirmBo();
            cardTrans = cardTransService.getByTransSerial(cardConfirmBo.getTransSerial());
            cardTransService.updateByTransSerial(buildCardTrans(cardTrans));
        }
        return createSuccessProcessResult();
    }

    private CardTrans buildCardTrans(CardTrans cardTrans) {
        Map<String, Object> extInfo = cardTrans.getExtInfo();
        extInfo.put(CommonConst.BIZFLOW_END_FLAG,Boolean.TRUE);
        return CardTrans.builder().transSerial(cardTrans.getTransSerial()).extInfo(extInfo).build();
    }

    @Override
    public void refreshProcessContext(ProcessContext<Context> processContext) {
        if (processContext.getProcessInfo() != null && processContext.getProcessInfo().getRequestParam() != null
                && processContext.getProcessInfo().getRequestParam() instanceof OneClickBindCardContext) {
            processContext.getProcessInfo().setRequestParam(null);
            //注意此处不能更新为空对象，空对象无法触发数据库字段更新
            processContext.getBizFlowTask().setRequestParam(CommonConst.CHAR_SEPARATOR_BAR);
        }
    }

}