package cn.caijiajia.fundcore.service.fundcore.repay.plan;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.imp.CommonRepayPlanStoreService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款计划落库服务工厂类
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 11:15
 * @Version 1.0
 **/
@Slf4j
@Component
public class RepayPlanStoreServiceFactory {

    @Autowired
    private List<IRepayPlanStoreService> services;

    @Autowired
    private CommonRepayPlanStoreService commonRepayPlanStoreService;

    /**
     * 获取还款计划落库服务
     *
     * @param bank 资方
     * @return
     */
    public IRepayPlanStoreService getService(String bank) {
        List<IRepayPlanStoreService> supportServices = services.stream()
                .filter(service -> service.supportBank(bank))
                .collect(Collectors.toList());

        if (supportServices == null || supportServices.size() == 0) {
            throw new CjjClientException(ErrorResponse.BANK_NOT_SUPPORTED_CODE,
                    ErrorResponse.BANK_NOT_SUPPORTED_MSG + bank);
        } else if (supportServices.size() > 1) {
            for (IRepayPlanStoreService service : supportServices) {
                if (service instanceof CommonRepayPlanStoreService) {
                    return service;
                }
            }
            throw new CjjServerException(ErrorResponse.BANK_MULTI_SUPPORTED_CODE,
                    ErrorResponse.BANK_MULTI_SUPPORTED_MSG + bank);
        } else {
            return supportServices.get(0);
        }
    }

    /**
     * 新增一个根据资方查找具体的服务
     */
    public IRepayPlanStoreService getConcreteService(String bank) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank), commonRepayPlanStoreService);
    }

}
