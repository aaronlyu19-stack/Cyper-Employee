package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.IRepayNotifyTransLogHandleService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.RepayNotifyTransLogHandleServiceFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.org.apache.commons.lang3.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static cn.caijiajia.fundcore.constant.CommonConstant.TERMINAL_STATUS;
@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.REPAY_NOTIFY)
public class RepayNotifyHandler extends DefaultFundgwCallbackHandler<RepayResult> {

    @Autowired
    protected TransLogService transLogService;
    @Autowired
    private RepayNotifyTransLogHandleServiceFactory repayNotifyTransLogHandleServiceFactory;
    @Override
    protected String getBizSerial(FundGwCallbackEvent event, RepayResult result) {
        String repayNo = result.getRepayNo();
        if (StringUtils.isNotBlank(repayNo)) {
            TransLog transLog = transLogService.queryTransLogBySerialNo(repayNo);
            if (transLog != null) {
                return TERMINAL_STATUS.contains(transLog.getResult()) ? null : getBizSerial(transLog);
            }
        }
//        log.info("RepayNotifyHandler-getBizSerial,{},{}",event.getBank(),DbKeyThreadlocalStore.getBankThreadLocal());
//        if(BankEnum.TCQZC.name().equals(DbKeyThreadlocalStore.getBankThreadLocal())){
//            result.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
//            Optional.ofNullable(repayNotifyTransLogHandleServiceFactory.getService(DbKeyThreadlocalStore.getBankThreadLocal())).ifPresent(service->service.handleTransLog(result));
//        }
        return null;
    }

    /**
     * 获取业务流水号
     *
     * @param transLog
     * @return
     */
    public String getBizSerial(TransLog transLog) {
        if (BankEnum.FOCUS_LOAN_XD.name().equals(transLog.getBank())) {
            return getXDBizSerial(transLog);
        }
        return transLog.getBizSerial();
    }

    @Override
    public JSONObject buildBody(RepayResult result) {
        return null;
    }


    /**
     * 获取xd业务流水号
     *
     * @param transLog trans日志
     * @return {@link String }
     */
    private String getXDBizSerial(TransLog transLog) {
        String parentSerial = transLog.getParentSerial();
        String bizSerial = transLog.getBizSerial();
        if (StringUtils.isBlank(parentSerial)) {
            return RepayTypeEnum.OFFLINE.name().equals(transLog.getSubTransType())
                    ? bizSerial : bizSerial.substring(0, bizSerial.lastIndexOf("_"));
        }
        return transLog.getParentSerial().substring(0, parentSerial.lastIndexOf("_"));
    }
}
