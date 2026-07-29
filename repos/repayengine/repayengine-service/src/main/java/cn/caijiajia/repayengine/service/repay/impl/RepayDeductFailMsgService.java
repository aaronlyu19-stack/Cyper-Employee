package cn.caijiajia.repayengine.service.repay.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.repayengine.client.feign.CardClient;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 扣款失败话术转换服务
 *
 * @author: wuqingwu
 * @create: 2024/11/06 10:31
 */
@Component
public class RepayDeductFailMsgService {

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private CardClient cardClient;

    /**
     * 校验是否走策略转换扣款失败话术
     * @param processContext 流程参数
     */
    public void checkGrayHengine(ProcessContext<RepayContext> processContext){
        RepayApplyContext repayApplyContext = (RepayApplyContext) processContext.getRequestParam();
        //灰度内uid
        if(configFunctions.checkDeductFailMsgGrayUid(repayApplyContext.getUid())){
            DeductBill sourceDeductBill = deductBillService.getByDeductBillNo(repayApplyContext.getBo().getCurrentDeductBillNo());
            //扣款失败场景需要。
            if(DeductStatus.DEDUCT_FAILED == sourceDeductBill.getDeductStatus()){
                processContext.getFacts().put(CommonConst.DEDUCT_FAIL_MSG_GRAY_FLAG,Boolean.TRUE);
                return;
            }
        }
        processContext.getFacts().put(CommonConst.DEDUCT_FAIL_MSG_GRAY_FLAG,Boolean.FALSE);
    }


    /**
     * 扣款失败话术策略入参
     * @param processContext 流程参数
     */
    public void deductFailMsgInput(ProcessContext<RepayContext> processContext){
        RepayApplyContext repayApplyContext = (RepayApplyContext) processContext.getRequestParam();
        DeductBill sourceDeductBill = deductBillService.getByDeductBillNo(repayApplyContext.getBo().getCurrentDeductBillNo());
        if(PayType.DEBIT_CARD == sourceDeductBill.getPayType()){
            CardWrapper cardWrapper = cardClient.getCardByCardNo(sourceDeductBill.getUid(),sourceDeductBill.getPayInstrumentNo());
            if (cardWrapper == null || cardWrapper.getCard() == null) {
                throw REExceptionUtils.newClientException(ErrorCode.DEBIT_CARD_NOT_FOUND);
            }
            processContext.getFacts().put(RouteFactConstants.STRATEGY_PARAM_SOURCE_DEDUCT_BANK_NAME,cardWrapper.getCard().getBankName());
        }
        processContext.getFacts().put(RouteFactConstants.STRATEGY_PARAM_SOURCE_DEDUCT_FAIL_MSG,sourceDeductBill.fetchExtInfo().getMessage());
    }

    /**
     * 扣款失败话术策略出参，并更新数据库
     * @param processContext 流程参数
     */
    public void deductFailMsgOutput(ProcessContext<RepayContext> processContext){
        RepayApplyContext repayApplyContext = (RepayApplyContext) processContext.getRequestParam();
        DeductBill sourceDeductBill = deductBillService.getByDeductBillNo(repayApplyContext.getBo().getCurrentDeductBillNo());
        String standardMessage = RouteConvertUtils.parseFact(processContext.getFacts().get(RouteFactConstants.STRATEGY_PARAM_DEDUCT_STANDARD_MESSAGE));
        String standardCode = RouteConvertUtils.parseFact(processContext.getFacts().get(RouteFactConstants.STRATEGY_PARAM_DEDUCT_STANDARD_CODE));
        if(StringUtils.isNotBlank(standardMessage)){
            DeductBillExtInfo extInfo = sourceDeductBill.fetchExtInfo();
            extInfo.setStandardMessage(standardMessage);
            if(StringUtils.isNotBlank(standardCode)){
                extInfo.setStandardCode(standardCode);
            }
            deductBillService.updateExtInfo(sourceDeductBill.getRepayApplyNo(),sourceDeductBill.getDeductBillNo(),extInfo,CommonConst.REPAY_ENGINE);
        }
    }
}
