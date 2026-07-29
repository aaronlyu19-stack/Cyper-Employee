package cn.caijiajia.fundcore.events.listeners;

import cn.caijiajia.fundcore.bo.credit.CreditAvailableLimitBo;
import cn.caijiajia.fundcore.enums.CreditOperateType;
import cn.caijiajia.fundcore.events.CreditAvailableLimitEvent;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.availablelimit.DefaultCreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.credit.availablelimit.ICreditLimitService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.SmartApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 可用额度监听事件
 * 提额
 * 额度支用
 * 额度恢复
 */
@Service
@Slf4j
public class CreditAvailableLimitListener implements SmartApplicationListener{

    @Autowired
    @Lazy
    private List<ICreditLimitService> creditAvailableLimitServices;

    @Autowired
    @Lazy
    private DefaultCreditLimitService defaultCreditAvailableLimitService;

    @Async(value = "commonThreadPoolExecutor")
    @Override
    public void onApplicationEvent(ApplicationEvent event) {

        try {
            CreditAvailableLimitEvent creditAvailableLimitEvent = (CreditAvailableLimitEvent)event;
            if (StringUtils.isBlank(creditAvailableLimitEvent.getBank())) {
                log.warn("可用额度监听异常，bank信息为空，event：{}", JSON.toJSONString(creditAvailableLimitEvent));
                return;
            }
            CreditAvailableLimitBo creditAvailableLimitBo = (CreditAvailableLimitBo) event.getSource();
            log.info("收到额度监听事件，开始处理，{}", JSONObject.toJSONString(creditAvailableLimitBo));

            if (StringUtils.isBlank(creditAvailableLimitBo.getUid()) || null == creditAvailableLimitBo.getCreditOperateType()) {
                log.warn("可用额度事件参数缺失，{}",JSONObject.toJSONString(creditAvailableLimitBo));
                return;
            }
            DbKeyThreadlocalStore.setBankThreadLocal(creditAvailableLimitEvent.getBank());
            if (CreditOperateType.CREDIT_RECOVERY.equals(creditAvailableLimitBo.getCreditOperateType())) {
                availableLimitRecovery(creditAvailableLimitEvent.getBank(),creditAvailableLimitBo.getUid(),creditAvailableLimitBo.getAmount(), creditAvailableLimitBo.getAssetId());
            }
            if (CreditOperateType.CREDIT_DRAW.equals(creditAvailableLimitBo.getCreditOperateType())) {
                availableLimitDraw(creditAvailableLimitEvent.getBank(),creditAvailableLimitBo.getUid(),creditAvailableLimitBo.getAmount(), creditAvailableLimitBo.getAssetId());
            }
            if (CreditOperateType.CREDIT_REFRESH.equals(creditAvailableLimitBo.getCreditOperateType())) {
                availableLimitRefresh(creditAvailableLimitEvent.getBank(),creditAvailableLimitBo.getUid(),creditAvailableLimitBo.getAmount(), creditAvailableLimitBo.getAssetId());
            }

        } catch (Exception e) {
            log.warn("可用额度监听事件异常，event:{}",JSONObject.toJSONString(event),e);
        }finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }

    }

    private void availableLimitDraw(String bank, String uid, BigDecimal amount, String assetId) {
        ICreditLimitService analysisService = ServiceSupportUtils.getAnalysisService(creditAvailableLimitServices, BankEnum.valueOf(bank), defaultCreditAvailableLimitService);
        analysisService.availableLimitDraw(bank,uid,amount, assetId);
    }

    /**
     * bank 资方是否有额度查询接口，如果有，以资方额度查询接口返回结果为准，如果没有，跟据资金记录表计算
     * @param bank
     * @param uid
     * @param amount
     */
    private void availableLimitRecovery(String bank,String uid, BigDecimal amount, String assetId) {
        ICreditLimitService analysisService = ServiceSupportUtils.getAnalysisService(creditAvailableLimitServices, BankEnum.valueOf(bank), defaultCreditAvailableLimitService);
        analysisService.availableLimitRecovery(bank, uid, amount, assetId);
    }

    private void availableLimitRefresh(String bank, String uid, BigDecimal amount, String assetId) {
        ICreditLimitService analysisService = ServiceSupportUtils.getAnalysisService(creditAvailableLimitServices, BankEnum.valueOf(bank), defaultCreditAvailableLimitService);
        analysisService.availableLimitRefresh(bank,uid,amount, assetId);
    }


    @Override
    public boolean supportsEventType(Class<? extends ApplicationEvent> eventType) {
        return CreditAvailableLimitEvent.class == eventType;
    }

    @Override
    public boolean supportsSourceType(Class<?> sourceType) {
        return CreditAvailableLimitBo.class == sourceType;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
