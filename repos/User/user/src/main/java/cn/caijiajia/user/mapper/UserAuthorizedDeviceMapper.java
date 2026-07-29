/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserAuthorizedDevice;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * Created by Harry on 2017/6/14.
 */
public interface UserAuthorizedDeviceMapper {

    List<UserAuthorizedDevice> getUserAuthorizedDevices(String uid);

    void saveUserAuthorizedDevices(UserAuthorizedDevice device);

    void deleteAuthorizedDevice(UserAuthorizedDevice device);

    Integer countOfDevice(@Param("uid") String uid, @Param("beforeDate") Date beforeDate);
}
