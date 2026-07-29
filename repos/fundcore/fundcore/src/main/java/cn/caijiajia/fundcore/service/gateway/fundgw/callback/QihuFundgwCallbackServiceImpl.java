package cn.caijiajia.fundcore.service.gateway.fundgw.callback;

import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@Order(value = Ordered.HIGHEST_PRECEDENCE)
public class QihuFundgwCallbackServiceImpl extends DefaultGwCallbackService {

    private static final String QHJT_INTERFACE_ID = "qhjt.result.notify";
    private static final String REPAY_CALL_BACK = "repayfeedback";
    private static final String CREDIT_CALL_BACK = "approvefeedback";
    private static final String LEND_CALL_BACK = "orderfeedback";
    private final static String AMOUNT_ADJUST_FEEDBACK = "amountadjustfeedback";


    private static final Tuple<BankEnum, BizSupportEnum> REPAY_NOTIFY = new Tuple<>(BankEnum.QHJT, BizSupportEnum.REPAY_NOTIFY);
    private static final Tuple<BankEnum, BizSupportEnum> BATCH_DEDUCT_NOTIFY = new Tuple<>(BankEnum.QHJT, BizSupportEnum.BATCH_DEDUCT_NOTIFY);
    private static final Tuple<BankEnum, BizSupportEnum> CREDIT_NOTIFY = new Tuple<>(BankEnum.QHJT, BizSupportEnum.CREDIT_NOTIFY);
    private static final Tuple<BankEnum, BizSupportEnum> LEND_NOTIFY = new Tuple<>(BankEnum.QHJT, BizSupportEnum.LEND_NOTIFY);
    private static final Tuple<BankEnum, BizSupportEnum> AMOUNT_NOTIFY = new Tuple<>(BankEnum.QHJT, BizSupportEnum.ACCOUNT_CHANGE);

    @Autowired
    private TransLogService transLogService;

    @Override
    protected Tuple<BankEnum, BizSupportEnum> analyzeInfo(GateWayMessageRequest req) {
        JSONObject reqJson = JSONObject.parseObject(req.getMessageBody());
        if (reqJson.containsKey("verifySign") && reqJson.getBoolean("verifySign")) {
            String method = reqJson.getString("method");
            Tuple<BankEnum, BizSupportEnum> tuple = null;
            switch (method) {
                case REPAY_CALL_BACK :
                    tuple = getTuple(reqJson);
                    break;
                case LEND_CALL_BACK :
                    tuple = LEND_NOTIFY;
                    break;
                case CREDIT_CALL_BACK :
                    tuple = CREDIT_NOTIFY;
                    break;
                case AMOUNT_ADJUST_FEEDBACK :
                    tuple = AMOUNT_NOTIFY;
                    break;
                default:
                    break;
            }
            return tuple;
        } else {
            throw CommonExceptionFactory.systemException;
        }
    }

    @Override
    public String handle(GateWayMessageRequest req, Map<String, String> headerMap) {
        try {
            return super.handle(req, headerMap);
        } catch (Exception ex) {
            log.warn("360回调处理异常", ex);
            return defaultHandle(req, headerMap);
        }

    }

    public Tuple<BankEnum, BizSupportEnum> getTuple(JSONObject reqJson) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.QHJT.toString());
        RepayResult repayResult = JSONObject.parseObject(reqJson.getString("bizData"), RepayResult.class);
        return Optional.ofNullable(repayResult).ofNullable(repayResult.getRepayNo()).map(repayNo -> {
            TransLog transLog = transLogService.queryTransLogBySerialNo(repayNo);
            return transLog != null ? REPAY_NOTIFY : BATCH_DEDUCT_NOTIFY;
        }).orElse(null);
    }

    @Override
    protected String getContent(GateWayMessageRequest req) {
        JSONObject reqJson = JSONObject.parseObject(req.getMessageBody());
        return reqJson.getString("bizData");

    }

    @Override
    public boolean canHandle(GateWayMessageRequest request) {
        return QHJT_INTERFACE_ID.equals(request.getInterfaceId());
    }
}