/**
 * Caijiajia confidential
 * <p/>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p/>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.hbloandeal.bo;

import java.util.Date;

/**
 * @author Elliott
 */
public class User {

    private String uid;

    private String mobile;

    private Date createdAt;

    private Date updatedAt;

    private Boolean transPwdSetFlag;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getTransPwdSetFlag() {
        return transPwdSetFlag;
    }

    public void setTransPwdSetFlag(Boolean transPwdSetFlag) {
        this.transPwdSetFlag = transPwdSetFlag;
    }
}
