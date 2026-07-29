/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserPendingMessage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created by MARK on 2016/7/26.
 */
public interface UserPendingMessageMapper {

    List<UserPendingMessage> getUserPendingMessages(@Param("uid") String uid, @Param("appName") String appName);

    int save(UserPendingMessage userPendingMessage);

    int setNotified(UserPendingMessage userPendingMessage);
    
    void cleanMessage();
}
