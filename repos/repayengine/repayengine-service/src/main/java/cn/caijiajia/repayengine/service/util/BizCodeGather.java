package cn.caijiajia.repayengine.service.util;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.base.Enums;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2020/7/9
 */
@Slf4j
@Component
public class BizCodeGather {

    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private RepayEngineFunctions functions;

    @Autowired
    private ConfigFunctions configFunctions;


    /**
     * 灰度迁移中
     */
    public String calcBizCodeV2(BaseDeductBill deductBill, RepayReq repayReq) {
        if (configFunctions.bgBizCodeMigrate(Enums.getIfPresent(BankEnum.class, repayReq.getBank()).orNull())) {
            return repayReq.getBank();
        }
        String bizCode = functions.getPaymentBizCode(deductBill.getDeductBillExtInfo(), Enums.getIfPresent(BankEnum.class, repayReq.getBank()).orNull());
        if (!StringUtils.equals(bizCode, repayReq.getBank())) {
            RE_LOG.warn(null, LogPayLoad.of("docking扣款计算出的BizCode与预期不符 : " + bizCode, repayReq.getBank()));
        }
        return bizCode;
    }
}
