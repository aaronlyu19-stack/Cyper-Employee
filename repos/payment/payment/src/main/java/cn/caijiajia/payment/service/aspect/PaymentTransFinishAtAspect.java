package cn.caijiajia.payment.service.aspect;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Slf4j
@Aspect
@Component
public class PaymentTransFinishAtAspect {

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private PaymentProducer paymentProducer;

    @Pointcut("execution(* cn.caijiajia.payment.repository.master.PaymentTransMapper.update*(..))")
    public void pointcutUpdate() {
    }

    @Pointcut("execution(* cn.caijiajia.payment.repository.master.PaymentTransMapper.insert*(..))")
    public void pointcutInsert() {
    }

    @Before("pointcutInsert()")
    public void beforeInsert(JoinPoint jp) {
        try {
            if (jp.getArgs() == null || jp.getArgs().length == 0) {
                log.warn("PaymentTransFinishAtAspect beforeInsert jp.args=null");
                return;
            }

            PaymentTrans reqTransLog = null;
            List<Object> params = Arrays.asList(jp.getArgs());
            for (Object obj : params) {
                if (obj instanceof PaymentTrans) {
                    reqTransLog = (PaymentTrans) obj;
                }
            }

            if (reqTransLog == null) {
                log.warn("PaymentTransFinishAtAspect beforeInsert parse args={} reqTransLog=null", JSONObject.toJSONString(params));
                return;
            }

            if (transResultIsFinal(reqTransLog.getResult())) {
                reqTransLog.setFinishAt(new Date());
            }
        } catch (Exception e) {
            log.warn("PaymentTransFinishAtAspect beforeInsert error args={}", JSONObject.toJSONString(jp.getArgs()), e);
        }

    }

    @Before("pointcutUpdate()")
    public void beforeUpdate(JoinPoint jp) {
        try {
            if (jp.getArgs() == null || jp.getArgs().length == 0) {
                log.warn("PaymentTransFinishAtAspect beforeUpdate args=null");
                return;
            }

            PaymentTrans reqTransLog = null;
            PaymentTransExample transLogExample = null;
            List<Object> params = Arrays.asList(jp.getArgs());
            if (params.size() > 1) {
                for (Object obj : params) {
                    if (obj instanceof PaymentTransExample) {
                        transLogExample = (PaymentTransExample) obj;
                    }

                    if (obj instanceof PaymentTrans) {
                        reqTransLog = (PaymentTrans) obj;
                    }
                }
            } else {
                for (Object obj : params) {
                    if (obj instanceof PaymentTrans) {
                        reqTransLog = (PaymentTrans) obj;
                        break;
                    }
                }
            }

            if ((reqTransLog == null && transLogExample == null)
                    || (transLogExample != null && reqTransLog == null)) {
                log.warn("PaymentTransFinishAtAspect beforeUpdate parse error reqTransLog=null && transLogExample=null, reqTransLog={}, transLogExample={}", JSONObject.toJSONString(reqTransLog), JSONObject.toJSONString(transLogExample));
                return;
            }

            if (transLogExample != null) {
                // 则 reqTransLog 肯定 != null
                // 根据 transLogExample 进行更新
                if (transResultIsFinal(reqTransLog.getResult())) {
                    List<PaymentTrans> dbTransLogs = paymentTransMapper.selectByExample(transLogExample);

                    if (!CollectionUtils.isEmpty(dbTransLogs)
                            && dbTransLogs.size() == 1) {
                        PaymentTrans dbTransLog = dbTransLogs.get(0);
                        paymentProducer.handleMerchPayResult(dbTransLog,reqTransLog);
                        if (needAddFinishAt(dbTransLog, reqTransLog)) {
                            reqTransLog.setFinishAt(new Date());
                        } else {
                            reqTransLog.setFinishAt(dbTransLog.getFinishAt());
                        }
                    }
                }
            } else {
                // 根据 primary 进行更新
                if (reqTransLog.getOrderNo() != null
                        && transResultIsFinal(reqTransLog.getResult())) {

                    PaymentTrans dbTransLog = paymentTransMapper.selectByPrimaryKey(reqTransLog.getOrderNo());
                    paymentProducer.handleMerchPayResult(dbTransLog,reqTransLog);
                    if (needAddFinishAt(dbTransLog, reqTransLog)) {
                        reqTransLog.setFinishAt(new Date());
                    } else {
                        reqTransLog.setFinishAt(dbTransLog.getFinishAt());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("PaymentTransFinishAtAspect beforeUpdate error args={}", JSONObject.toJSONString(jp.getArgs()), e);
        }
    }

    private boolean needAddFinishAt(PaymentTrans dbTransLog, PaymentTrans reqTransLog) {
        if (dbTransLog != null) {
            String result = dbTransLog.getResult();
            if (!StringUtils.equals(result, reqTransLog.getResult())) {
                // db中状态和req中终态不一致

                if (transResultIsFinal(result)) {
                    // 已经终态则不更新finish_at
                    return false;
                }
                return true;
            }
        }
        return false;
    }

    private boolean transResultIsFinal(String transResult) {
        if (!StringUtils.isBlank(transResult)) {
            TransResultStatus transResultStatus = TransResultStatus.valueOf(transResult);
            if (PayUtils.isFinalStatus(transResultStatus)) {
                // 当前要更新成终态
                return true;
            }
        }
        return false;
    }
}
