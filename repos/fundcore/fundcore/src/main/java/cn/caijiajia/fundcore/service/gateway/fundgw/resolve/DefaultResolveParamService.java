package cn.caijiajia.fundcore.service.gateway.fundgw.resolve;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.callback.CallBackBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.resolve.param.AbstractResolveParamService;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 默认解析类
 *
 * @Author wangjingyuan
 * @Date 2019-08-15 14:46
 * @Version 1.0
 **/
@Slf4j
@Service
public class DefaultResolveParamService implements IResolveParamService {

    @Autowired
    private List<AbstractResolveParamService> services;

    @Override
    public CallBackBo resolve(String bank, TransCodeEnum transCode, GateWayMessageRequest resp) {
        List<AbstractResolveParamService> matchedServices = services.stream().filter(service -> {
            Class<?> clazz = service.getClass();
            return clazz.isAnnotationPresent(SupportBank.class)
                    && clazz.getAnnotation(SupportBank.class).value() == BankEnum.valueOf(bank);
        }).collect(toList());

        if (matchedServices.size() != 1) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "配置有误，请检查");
        } else {
            return matchedServices.get(0).resolve(bank, transCode, resp);
        }
    }
}
