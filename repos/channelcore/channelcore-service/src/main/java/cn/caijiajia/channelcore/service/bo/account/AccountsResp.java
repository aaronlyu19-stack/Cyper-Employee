/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.channelcore.service.bo.account;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * Created by Harry on 2017/11/24.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountsResp {

    private List<FeeRateResp> feeRateInfoList;

    private String accountNo;

    private String uid;

    private Integer limit;

    private Integer availableLimit;

    private Integer usedLimit;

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

    private String businessType;
    
    private String parentBusinessType;
    
    private String lastNodeBusinessType;

    private String cutDayUserLevel;

    private String userLevel;

    private String auditMobile;

    private String defaultCreditCardNo;

    private String defaultDebitCardNo;

    private Integer refundAmount;

    private Integer cutDayRefundAmount;

    private Integer tempLimit;

    private Integer cutDayTempLimit;

    private Date expiredAt;

    private String limitType;
    
    private String accountStatus;
}