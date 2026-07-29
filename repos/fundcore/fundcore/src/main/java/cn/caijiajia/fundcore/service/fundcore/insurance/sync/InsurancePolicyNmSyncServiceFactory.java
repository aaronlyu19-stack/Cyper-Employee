package cn.caijiajia.fundcore.service.fundcore.insurance.sync;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.insurance.sync.impl.CommonInsurancePolicyNmSyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 保单同步接口工厂类
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 18:26
 * @Version 1.0
 **/
@Slf4j
@Component
public class InsurancePolicyNmSyncServiceFactory {

    @Value("${fundCore.isNewStruct:false}")
    private boolean isNewStruct;
    @Autowired
    private List<IInsurancePolicyNmSyncService> services;

    /**
     * 获取保单同步服务类
     *
     * @param bank 资方
     * @return
     */
    public IInsurancePolicyNmSyncService getService(String bank) {
        List<IInsurancePolicyNmSyncService> supportServices = services.stream()
                .filter(service -> service.supportBank(bank))
                .collect(Collectors.toList());

        if (supportServices == null || supportServices.size() == 0) {
            throw new CjjClientException(ErrorResponse.BANK_NOT_SUPPORTED_CODE,
                    ErrorResponse.BANK_NOT_SUPPORTED_MSG + bank);
        } else if (supportServices.size() > 1) {
            // 针对粤财新老共存的特殊处理
            if (isNewStruct) {
                for (IInsurancePolicyNmSyncService service : services) {
                    if (service instanceof CommonInsurancePolicyNmSyncService) {
                        return service;
                    }
                }
            }
            throw new CjjServerException(ErrorResponse.BANK_MULTI_SUPPORTED_CODE,
                    ErrorResponse.BANK_MULTI_SUPPORTED_MSG + bank);
        } else {
            return supportServices.get(0);
        }
    }

}
