package cn.caijiajia.hbloandeal.service.card;

import cn.caijiajia.hbloandeal.service.cache.CacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class PreLoanCardService {
    private final static String PRE_LOAN_DEFAULT_CARD = ":preLoanDefaultCard";

    @Autowired
    private CacheService cacheService;

    public String getPreLoanDefaultCardId(String uid) {
        return cacheService.get(uid + PRE_LOAN_DEFAULT_CARD);
    }

    public void setPreLoanDefaultCard(String uid, String cardId) {
        String key = uid + PRE_LOAN_DEFAULT_CARD;
        cacheService.set(key, cardId, 1, TimeUnit.DAYS);
    }
}
