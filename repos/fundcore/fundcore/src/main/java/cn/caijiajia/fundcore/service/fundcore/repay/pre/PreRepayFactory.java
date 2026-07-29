package cn.caijiajia.fundcore.service.fundcore.repay.pre;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.fundcore.service.fundcore.repay.pre.impl.CommonPreRepayService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Created by wangzhiwei on 2019/10/17.
 */
@Slf4j
@Component
public class PreRepayFactory implements ApplicationContextAware {
    private final static Map<String, IPreRepayService> PRE_REPAY_MAP = new ConcurrentHashMap<>();

    @Autowired
    private CommonPreRepayService commonPreRepayService;

    @Autowired
    private List<IPreRepayService> preRepayServiceList;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, IPreRepayService> preRepays = applicationContext.getBeansOfType(IPreRepayService.class);
        preRepays.values().forEach(preRepay -> PRE_REPAY_MAP.putIfAbsent(preRepay.getBank().name(), preRepay));
    }

    public PreRepayResp preRepay(String bank, PreRepayReq repayReq) {
        IPreRepayService preRepayService = ServiceSupportUtils.getAnalysisService(preRepayServiceList, BankEnum.valueOf(bank), commonPreRepayService);
        return preRepayService.preRepayHandle(repayReq);
    }
}
