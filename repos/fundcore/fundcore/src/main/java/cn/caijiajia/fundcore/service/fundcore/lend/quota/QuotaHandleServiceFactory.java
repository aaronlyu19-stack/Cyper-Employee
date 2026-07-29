package cn.caijiajia.fundcore.service.fundcore.lend.quota;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.impl.CommonQuotaHandleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 额度支用服务工厂类
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 15:20
 * @Version 1.0
 **/
@Slf4j
@Component
public class QuotaHandleServiceFactory {

    @Value("${fundCore.isNewStruct:false}")
    private boolean isNewStruct;
    @Autowired
    private List<IQuotaHandleService> services;

    /**
     * 通过Spring上下文查找合适的bean
     *
     * @param bank 资方
     * @return 资方还款试算bean
     */
    public IQuotaHandleService getService(String bank) {
        List<IQuotaHandleService> supportServices = services.stream()
                .filter(service -> service.supportBank(bank))
                .collect(Collectors.toList());

        if (supportServices == null || supportServices.size() == 0) {
            throw new CjjClientException(ErrorResponse.BANK_NOT_SUPPORTED_CODE,
                    ErrorResponse.BANK_NOT_SUPPORTED_MSG + bank);
        } else if (supportServices.size() > 1) {
            // 针对粤财新老共存的特殊处理
            if (isNewStruct) {
                for (IQuotaHandleService service : services) {
                    if (service instanceof CommonQuotaHandleService) {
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
