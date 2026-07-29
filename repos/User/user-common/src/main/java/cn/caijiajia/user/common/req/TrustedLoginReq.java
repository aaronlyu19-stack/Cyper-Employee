package cn.caijiajia.user.common.req;

import javax.validation.constraints.NotBlank;

/**
 * @author luzhenyu
 * @date 2020/02/27
 */
public class TrustedLoginReq {
    private String mobile;

    private String trustToken;

    private DeviceInfo deviceInfo;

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
