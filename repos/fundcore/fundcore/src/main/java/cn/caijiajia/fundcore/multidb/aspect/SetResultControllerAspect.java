package cn.caijiajia.fundcore.multidb.aspect;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeansException;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 *  @desc  ：置结果拦截
 *  @auth  ：mickey
 *  @date  ：2023/2/22
 **/
@Slf4j
@Aspect
@Component
public class SetResultControllerAspect {

    @Value("${spring.application.name}")
    private String applicationName;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;

    @Pointcut("execution(* cn.caijiajia.fundcore.controller.*SetResultController*.*(..))")
    public void pointcut() {

    }

    @Around("pointcut()")
    public Object execute(ProceedingJoinPoint jp) throws Throwable {
        try {
            String bank = null;
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = attributes.getRequest();
            String url = request.getRequestURL().toString();
            List<String> bankLists = bankInfoConfigs.getSupportBankConfig().get(applicationName);

            String bankValue = bankLists.stream().filter(bankName -> url.contains(bankName)).findAny().orElse(null);
            if (bankValue != null) {
                bank = bankValue;
                log.info("ControllerAspect bank,args,url,{},{}",bank,url);
            } else {
                Object[] args = jp.getArgs();
                // 通过参数获取其中的资方信息，可能需要继续补充
                bank = getBankRouting(args);
                log.info("ControllerAspect bank,args,url,{},{},{}",bank,args,url);
            }
            if (Strings.isNullOrEmpty(bank)) {
                throw new CjjClientException(ErrorResponse.NO_SUPPORT_CODE, "资方信息不明确");
            }
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            return jp.proceed();
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }

    }

    /**
     * 获取资方路由key
     *
     * @param args
     * @return
     */
    private String getBankRouting(Object[] args) {
        String bank = null;
        for (Object arg : args) {
            if (arg instanceof Map) {
                //获取首个数组中参数
                arg = ((Map) arg).get("bank");
                return arg.toString();
            }
            if (arg instanceof String) {
                String originStr = (String) arg;
                int idx = originStr.indexOf(",");
                if (idx == -1) {
                    bank = originStr;
                } else {
                    bank = originStr.substring(0, idx);
                }
            }else {

                if (arg instanceof List) {
                    //获取首个数组中参数
                    arg = ((List) arg).get(0);
                }

                BeanWrapper bw = PropertyAccessorFactory.forBeanPropertyAccess(arg);
                bank = (String) getPropertyValue(bw, "bank");
                //TODO:这个bank有些情况下是assetId
                if (StringUtils.isBlank(bank)) {
                    bank = (String) getPropertyValue(bw, "channel");
                }
                if (Strings.isNullOrEmpty(bank)) {
                    if (getPropertyValue(bw, "bankEnum") != null) {
                        bank = getPropertyValue(bw, "bankEnum").toString();
                    } else {
                        bank = (String) getPropertyValue(bw, "channel");
                    }
                }
            }
            // 获取到资方信息后保存到线程本地变量
            String tmp = bank;
            if (!Strings.isNullOrEmpty(bank) && Stream.of(BankEnum.values()).anyMatch(bankEnum -> bankEnum.name().equals(tmp))) {
                break;
            }
        }
        return bank;
    }

    private Object getPropertyValue(BeanWrapper bw, String propertyName) {
        try {
            return bw.getPropertyValue(propertyName);
        } catch (BeansException e) {
            return null;
        }
    }

}
