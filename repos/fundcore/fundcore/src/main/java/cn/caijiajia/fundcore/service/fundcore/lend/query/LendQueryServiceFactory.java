package cn.caijiajia.fundcore.service.fundcore.lend.query;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.lend.query.impl.CommonLendQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 放款结果查询工厂类
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 17:32
 * @Version 1.0
 **/
@Slf4j
@Component
public class LendQueryServiceFactory {

    @Value("${fundCore.isNewStruct:false}")
    private boolean isNewStruct;
    @Autowired
    private List<ILendQueryService> services;

    /**
     * 获取放款结果查询服务
     *
     * @param bank 资方
     * @return
     */
    public ILendQueryService getService(String bank) {
        List<ILendQueryService> supportServices = services.stream()
                .filter(service -> service.supportBank(bank))
                .collect(Collectors.toList());

        if (supportServices == null || supportServices.size() == 0) {
            throw new CjjClientException(ErrorResponse.BANK_NOT_SUPPORTED_CODE,
                    ErrorResponse.BANK_NOT_SUPPORTED_MSG + bank);
        } else if (supportServices.size() > 1) {
            // 针对粤财新老共存的特殊处理
            if (isNewStruct) {
                for (ILendQueryService service : services) {
                    if (service instanceof CommonLendQueryService) {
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
