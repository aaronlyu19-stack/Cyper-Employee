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


import javax.validation.constraints.NotBlank;

/**
 * @author Elliott
 *
 */
public class BindWeixinForm {

    @NotBlank(message = "c cannot be blank.")
    private String c;
    @NotBlank(message = "appId cannot be blank.")
    private String appId;
    @NotBlank(message = "openId cannot be blank.")
    private String openId;
    @NotBlank(message = "token cannot be blank.")
    private String token;

    private String unionId;

    public String getC() {
        return c;
    }

    public void setC(String c) {
        this.c = c;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUnionId() {
        return unionId;
    }

    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

}
