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

/**
 * Created by Harry on 2017/11/24.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeRateResp {

    private float interestRate;
    private float discountRate;
    //期数
    private Integer stage;
    private Integer productId;
    private float cooperateLateFeeRate;
    //年化定价
    private float annualFeeRate;
    private Integer groupId;
    private float cooperateFeeRate;
    private float lateFeeRate;
    //月手续费率
    private float feeRate;
}