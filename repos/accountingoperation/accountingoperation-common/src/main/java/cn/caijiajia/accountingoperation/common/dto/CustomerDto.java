package cn.caijiajia.accountingoperation.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Date:2019/1/9
 * Time:上午11:21
 *
 * @author:lilongsheng
 */

@Data
@AllArgsConstructor
@NoArgsConstructor

public class CustomerDto {
    private Integer id;

    private String uid;

    private String customerNo;

    private String name;

    private String mobile;

    private String identificationNo;

    private Integer creditLimit;

    private String currentStatus;

    private String historyStatus;

    private String blockCode;

    private String defaultDebitCard;

    private Date debitCardUpdatedAt;

    private String defaultCreditCard;

    private Date creditCardUpdatedAt;

    private String auditMobile;

    private Date createdAt;

    private Date updatedAt;

    private Integer overflowAccount;

    private Integer cutDayOverflowAccount;

    private Integer availableLimit;

    private String defaultLendDebitCard;

}
