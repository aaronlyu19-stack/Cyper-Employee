package cn.caijiajia.payment.bo;

import cn.caijiajia.payment.util.DateUtil;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2019-09-18 17:07
 */
@Data
public class AccountingServiceFeeJobParams {

    private Integer limit;

    private String dealTime;

    public Date getDealTime() {
        if (StringUtils.isBlank(dealTime)) {
            dealTime = DateUtil.dateToString(new Date(), null);
        }
        return DateUtil.stringToDate(dealTime, null);
    }

    public Integer getLimit() {
        return null == limit ? 500 : limit;
    }

}
