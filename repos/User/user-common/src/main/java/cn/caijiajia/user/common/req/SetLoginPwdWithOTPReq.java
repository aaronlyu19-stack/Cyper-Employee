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

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @author Elliott
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SetLoginPwdWithOTPReq {

    @NotBlank(message = "cipherLoginPwd cannot be blank.")
    private String cipherLoginPwd;
    @NotNull(message = "keyVersion cannot be null.")
    private String keyVersion;
    @NotNull(message = "deviceInfo cannot be null.")
    private DeviceInfo deviceInfo;
    @NotBlank(message = "mobile cannot be blank.")
    private String mobile;
    @NotBlank(message = "tdId cannot be blank.")
    private String tdId;
    /**
     * 在动码或其他操作中获取到的用于下一步动作的 token (one time password)
     */
    @NotBlank(message = "otp cannot be blank.")
    private String otp;

    private Boolean autoLogin;

    @Size(max = 20, message = "invite code max length is 20")
    private String inviteCode;

    private TraceBo traceBo;
}
