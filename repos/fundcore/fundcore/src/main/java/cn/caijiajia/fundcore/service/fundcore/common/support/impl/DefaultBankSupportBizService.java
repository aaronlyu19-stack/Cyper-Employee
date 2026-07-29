package cn.caijiajia.fundcore.service.fundcore.common.support.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.support.IBankSupportBizService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 资方支持业务默认实现类，可通过重写该方法发来修改支持业务
 *
 * @Author wangjingyuan
 * @Date 2019-05-10 10:56
 * @Version 1.0
 **/
@Slf4j
@Service
public class DefaultBankSupportBizService implements IBankSupportBizService {

    @Autowired
    private Configs config;

    /**
     * 判断资方是否支持业务类型
     *
     * @param bank
     * @param bizSupport
     * @return
     */
    @Override
    public boolean isBankSupportBiz(String bank, BizSupportEnum bizSupport) {
        if (config.getBankSupportBiz() == null) {
            log.warn("通过Confplus获取资方支持业务列表配置失败，请确认");
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, ErrorResponse.SYSTEM_ERROR_MSG);
        }
        List<String> supportBiz = config.getBankSupportBiz().get(bank);
        return supportBiz.contains(bizSupport.name());
    }
}
