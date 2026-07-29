package cn.caijiajia.accountingoperation.bo.offlinerepay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Date:2019/1/11
 * Time:下午7:33
 *
 * @author:lilongsheng
 */

@Data
@AllArgsConstructor
@NoArgsConstructor

public class GetAccountBo {
    private String accountNo;

    private String uid;

    private Integer limit;

    private Integer availableLimit;

    private String blockCode;

    private Date createdAt;

    private Date updatedAt;

    private String updatedBy;

    private String userGroup;

    private String mobile;

    private String channel;

    private String fundSource;

    private String historyStatus;

    private String currentStatus;

    private String lastStatus;

    private String identificationNo;

    private Integer orderCusNoSeed;

    private String name;

    private String customerNo;

    private Integer cutDayLimit;

    private Integer cutDayAvailableLimit;

    private String bussinessType;

    private String cutDayUserLevel;

    private String userLevel;

    private String auditMobile;

    private String defaultCreditCardNo;

    private String defaultDebitCardNo;

    private Integer refundAmount;

    private Integer cutDayRefundAmount;

    private Integer tempLimit;

    private Integer cutDayTempLimit;
}
