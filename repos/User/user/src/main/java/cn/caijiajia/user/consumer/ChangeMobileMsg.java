/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */

package cn.caijiajia.user.consumer;

/**
 * Created by jishuai on 17/6/15.
 * <p>
 * Description:
 */
public class ChangeMobileMsg {

    // 旧uid
    private String uid;
    //旧手机号
    private String curMobile;
    //新手机号
    private String newMobile ;
    // 修改手机号场景
    private String scene;

    public String getScene() {
        return scene;
    }

    public void setScene(String scene) {
        this.scene = scene;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getCurMobile() {
        return curMobile;
    }

    public void setCurMobile(String curMobile) {
        this.curMobile = curMobile;
    }

    public String getNewMobile() {
        return newMobile;
    }

    public void setNewMobile(String newMobile) {
        this.newMobile = newMobile;
    }
}
