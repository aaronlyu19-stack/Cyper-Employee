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

public class WeiXinReq {
    private String unionId;
    /**
     * mvc 中的bindFrom字段
     */
    private String appId;
    private String uid;

    public String getUnionId() {
        return unionId;
    }

    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    /**
     * @return
     * @deprecated use <code>appId</code> instead
     */
    @Deprecated
    public String getBindFrom() {
        return appId;
    }

    /**
     * @param bindFrom
     * @deprecated use <code>appId</code> instead
     */
    @Deprecated
    public void setBindFrom(String bindFrom) {
        this.appId = bindFrom;
    }
}
