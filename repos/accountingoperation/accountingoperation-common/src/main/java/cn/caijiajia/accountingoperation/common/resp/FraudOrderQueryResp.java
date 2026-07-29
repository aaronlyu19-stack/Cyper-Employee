package cn.caijiajia.accountingoperation.common.resp;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * @author : wangzhicheng
 * @create 2023/6/3 3:00 PM
 */
@Getter
@Setter
public class FraudOrderQueryResp {

    private List<FraudOrder> fraudOrderList;

    @Getter
    @Setter
    public static class FraudOrder{
        private String billNo;
        private Date withDrowDate;
        private Date paidOutDate;
        private List<TransInfo> transInfoList;
    }

    @Getter
    @Setter
    public static class TransInfo{
        private String paymentName;
        private String paymentAccount;
        private boolean selfRepay;
        private String bankSerial;
        private Date transDate;
    }
}
