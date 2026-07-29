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


import javax.validation.constraints.NotBlank;

/**
 * Created by Harry on 2017/6/14.
 */
public class InnerLoginReq {

    @NotBlank
    private String mobile;

    @NotBlank
    private String sessionId;

    private DeviceInfo deviceInfo;

    private TraceBo traceBo;

    public TraceBo getTraceBo() {
        return traceBo;
    }

    public void setTraceBo(TraceBo traceBo) {
        this.traceBo = traceBo;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public DeviceInfo getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(DeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }
}