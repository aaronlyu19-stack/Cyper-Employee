/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted input any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.lendengine.consumer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * Created by Harry on 2018/1/19.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoanAuditMsg {

    private String orderNo;

    private String uid;

    private String accountNo;

    private Date applyAt;

    private String bankName;

    private String lendBank;

    private String extInfo;

    private String result;

    private String requestChannel;

    private String product;

    private Map<String, Object> extendResult;

    /**
     * 业务模式
     */
    private String businessMode;

    /**
     * 执行模式
     */
    private String executeMode;

    /**
     * 断直连外审审核参数
     */
    private Map<String, Object> cutLineCreditParam;
}