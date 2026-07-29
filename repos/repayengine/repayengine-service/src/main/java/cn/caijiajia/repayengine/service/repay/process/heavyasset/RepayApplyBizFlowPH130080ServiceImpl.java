package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @description: 支付工具初始化
 * @author: wuqingwu
 * @create: 2023/08/23 15:48
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130080)
public class RepayApplyBizFlowPH130080ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private PayToolsHandler payToolsHandler;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130080;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            //初始化上下文对象
            repayContext.setBo(RepayApplyBo.builder()
                    .repayApplyDate(LocalDateTime.now())
                    .build());

            repayContext.getBo().buildBoFromReq(repayContext.getReq());
            repayContext.getBo().setRepayApplyNo(repayContext.getBizSerial());
            //初始化支付工具
            List<PayToolItem> payToolItemList = payToolsHandler.refreshPayTools(repayContext.getBo().getPayToolItemList());
            payToolItemList.stream().filter(item -> PayType.isCard(item.getPayType())).forEach(payItme -> {
                Map<String, String> extInfoMap = payItme.getExtInfoMap();
                if(extInfoMap == null){
                    extInfoMap = Maps.newHashMap();
                }
                extInfoMap.put(Constant.PAY_ITEM_EXINFO_BSNK_NAME, payItme.getBankName());
                payItme.setExtInfoMap(extInfoMap);
            });
            repayContext.getBo().setPayToolItemList(payToolItemList);
        } catch (CjjClientException | CjjServerException ce) {
            RE_LOG.warn(ce, "初始化支付工具「PH130080」发生异常");
            repayContext.setMessage(ce.getMessage());
            return createErrorProcessResult(ce.getMessage());
        }
        return createSuccessProcessResult();
    }

}
