package cn.caijiajia.fundcore.service.fundcore.credit.availablelimit;

import cn.caijiajia.fundcore.bo.credit.CreditLimitBo;

import java.math.BigDecimal;

public interface ICreditLimitService {

    CreditLimitBo getCreditLimit(String bank, String uid, BigDecimal amount, String assetId);

    void availableLimitRecovery(String bank, String uid, BigDecimal amount, String assetId);

    void availableLimitDraw(String bank, String uid, BigDecimal amount, String assetId);

    void availableLimitRefresh(String bank, String uid, BigDecimal amount, String assetId);
}
