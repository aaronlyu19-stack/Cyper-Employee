/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.common.req;

import cn.caijiajia.user.common.constant.Meta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author Elliott
 *
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VcodeReq {

    @NotBlank(message = "mobile cannot be null")
    private String mobile;
    @NotNull(message = "vcodeType cannot be null")
    private Meta.VcodeType vcodeType;
    // 不填默认为 SmsType.SMS
    private Meta.SmsType smsType;

}
