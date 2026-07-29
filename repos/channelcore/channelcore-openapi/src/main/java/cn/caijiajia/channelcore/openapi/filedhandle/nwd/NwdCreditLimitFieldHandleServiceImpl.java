package cn.caijiajia.channelcore.openapi.filedhandle.nwd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditLimitFieldHandleVo;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdQuotaStatus;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.Objects;

/**
 * <pre>
 * 你我贷额度查询映射
 * </pre>
 */
@Service("nwdCreditLimitFieldHandleServiceImpl")
public class NwdCreditLimitFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CREDIT_LIMIT.name();
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    /**
     * 可用余额转换
     * @param handleVo handleVo
     * @return 可用余额
     */
    public String remainAmountConvert(CreditLimitFieldHandleVo handleVo) {
        final String accountStatus = handleVo.getAccountStatus();
        if (StringUtils.isNotBlank(accountStatus) && Constants.ACCOUNT_STATUS_ACTIVE.equals(accountStatus)) {
            BigDecimal decimalAmount = handleVo.getAvailableAmount();
            if (decimalAmount != null) {
                return decimalAmount.multiply(new BigDecimal(100)).setScale(0, RoundingMode.DOWN).toPlainString();
            }
        }
        return Constants.ZERO;
    }

    /**
     * 授信余额转换
     * @param handleVo handleVo
     * @return 可用余额
     */
    public String creditAmountConvert(CreditLimitFieldHandleVo handleVo) {
        final BigDecimal decimalAmount = handleVo.getCreditAmount();
        if (decimalAmount != null) {
            return decimalAmount.multiply(new BigDecimal(100)).setScale(0, RoundingMode.DOWN).toPlainString();
        }
        return Constants.ZERO;
    }
}
