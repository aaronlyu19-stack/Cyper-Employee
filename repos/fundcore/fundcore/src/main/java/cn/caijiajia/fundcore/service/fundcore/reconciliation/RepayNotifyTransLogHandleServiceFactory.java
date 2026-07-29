package cn.caijiajia.fundcore.service.fundcore.reconciliation;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 授信申请服务工厂类
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 20:27
 * @Version 1.0
 **/
@Slf4j
@Component
public class RepayNotifyTransLogHandleServiceFactory {

    @Autowired
    private List<IRepayNotifyTransLogHandleService> services;

    /**
     * 获取还款批扣回调处理服务
     *
     * @param bank 资方
     * @return
     */
    public IRepayNotifyTransLogHandleService getService(String bank) {
        List<IRepayNotifyTransLogHandleService> supportServices = services.stream()
                .filter(service -> service.supportBank(bank))
                .collect(Collectors.toList());

        if (supportServices == null || supportServices.size() == 0) {
            return null;
//            throw new CjjClientException(ErrorResponse.BANK_NOT_SUPPORTED_CODE,
//                    ErrorResponse.BANK_NOT_SUPPORTED_MSG + bank);
        } else if (supportServices.size() > 1) {
            throw new CjjServerException(ErrorResponse.BANK_MULTI_SUPPORTED_CODE,
                    ErrorResponse.BANK_MULTI_SUPPORTED_MSG + bank);
        } else {
            return supportServices.get(0);
        }
    }

}
