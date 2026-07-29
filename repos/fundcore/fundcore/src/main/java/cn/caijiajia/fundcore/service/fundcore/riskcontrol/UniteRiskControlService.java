package cn.caijiajia.fundcore.service.fundcore.riskcontrol;


import cn.caijiajia.bankgateway.common.form.ApplyCreditPortraitForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class UniteRiskControlService {
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private DefaultCreditPortraitService defaultService;

    @Autowired
    private List<ICreditPortraitService> creditPortraitServices;

    /**
     * 外部系统调用该接口，返回给联合风控结果数据，该数据具体内容需与风控协定。
     *
     * @param params
     * @return
     */
    public Object applyCreditPortrait(ApplyCreditPortraitForm params) {
        try {
            distributedLock.lock("credit_portrait:" + params.getUid());
            ICreditPortraitService service = findCreditPoraitService(BankEnum.valueOf(params.getBank()));
            return service.creditPortrait(params);
        } catch (Exception e) {
            log.warn("bank={}, 查询联合风控结果异常", params.getBank(), e);
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, e.getMessage());
        } finally {
            distributedLock.unlock("credit_portrait:" + params.getUid());
        }
    }

    public CreditPortraitStatusEnum queryPortraitStatus(String uid) {
        ICreditPortraitService service = findCreditPoraitService(BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));
        return service.queryPortraitStatus(uid);
    }

    public ICreditPortraitService findCreditPoraitService(BankEnum bankEnum) {
        return ServiceSupportUtils.getAnalysisService(creditPortraitServices, bankEnum, defaultService);
    }

}
