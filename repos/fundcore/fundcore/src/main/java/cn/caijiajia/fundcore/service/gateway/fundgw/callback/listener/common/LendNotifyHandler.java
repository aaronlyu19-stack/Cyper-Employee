package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.org.apache.commons.lang3.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.CommonConstant.TERMINAL_STATUS;

@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.LEND_NOTIFY)
public class LendNotifyHandler extends DefaultFundgwCallbackHandler<QuotaHandleResult> {
    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    protected CreditInfoService creditInfoService;

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, QuotaHandleResult result) {
        String transSerial = result.getApplyNo();
        if (StringUtils.isNotBlank(transSerial)) {
            StageOrder order = stageOrderService.getStageOrderByTransSerial(transSerial);
            if (order == null) {
                order = stageOrderService.getStageOrderBizSerial(transSerial);
            }
            //分期乐借款回调资方返的字段为商户订单id，此处需特殊处理
            if ("FENQILEFUND".equals(DbKeyThreadlocalStore.getBankThreadLocal()) && order == null) {
                order = stageOrderService.getStageOrderByStageOrderNo(transSerial);
                result.setApplyNo(order.getTransSerial());
                log.info("分期乐还款回调查询stageOrder:{},还呗状态hbStatus:{}", JSONObject.toJSONString(order), order.getHbStatus());
            }
            //西藏信托资方返回借据号
            if (BankEnum.XZTRUST.name().equals(event.getBank().name())) {
                CreditInfo creditInfo = creditInfoService.getCreditInfoByRsv1(transSerial);
                if (creditInfo != null) {
                    order = stageOrderService.getStageOrderBizSerial(creditInfo.getRsv3());
                    if (order != null) {
                        result.setLoanNo(transSerial);
                        result.setApplyNo(order.getTransSerial());
                    }
                }
                log.info("西藏信托放款回调查询stageOrder:{},资方返结果:{}", JSONObject.toJSONString(order), JSONObject.toJSONString(result));
            }
            //盛银使用资方的借据号
            if (BankEnum.SYXJ.name().equals(event.getBank().name())) {
                order = stageOrderService.getStageOrderLoanReceiptNo(result.getLoanNo());
                result.setApplyNo(order.getTransSerial());
                log.info("盛银消金回调查询stageOrder:{},资方返结果:{}", JSONObject.toJSONString(order), JSONObject.toJSONString(result));
            }

            // 小贷放款回调个性化逻辑
            if (BankEnum.FOCUS_LOAN_XD.equals(event.getBank()) && "FBP".equals(result.getTradeModel()) && order == null) {
                // 需要区分真假小贷
                order = stageOrderService.getStageOrderByTransSerialByFund(transSerial, BankEnum.FOCUS_PETTY_LOAN.name());
            }

            if (order == null) {
                throw CommonExceptionFactory.orderNotFoundException;
            }
            return TERMINAL_STATUS.contains(order.getHbStatus()) ? null : order.getBizSerial();
        }
        return null;
    }

    @Override
    public JSONObject buildBody(QuotaHandleResult result) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("applyNo", result.getApplyNo());
        return jsonObject;
    }
}
