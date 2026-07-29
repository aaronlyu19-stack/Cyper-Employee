/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.form;


import cn.caijiajia.user.common.req.DeviceInfo;
import cn.caijiajia.user.common.req.TraceBo;

import javax.validation.constraints.NotBlank;

/**
 * @author Elliott
 *
 */
public class TrustedLoginForm {
    @NotBlank
    private String mobile;

    @NotBlank
    private String trustToken;

    private DeviceInfo deviceInfo;

    private TraceBo traceBo;

    public TraceBo getTraceBo() {
        return traceBo;
    }

    public void setTraceBo(TraceBo traceBo) {
        this.traceBo = traceBo;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getTrustToken() {
        return trustToken;
    }

    public void setTrustToken(String trustToken) {
        this.trustToken = trustToken;
    }

    public DeviceInfo getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(DeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

}
