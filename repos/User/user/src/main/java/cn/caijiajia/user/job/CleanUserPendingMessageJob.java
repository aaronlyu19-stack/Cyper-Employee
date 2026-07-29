/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.user.dao.DynamicDataSource;
import cn.caijiajia.user.service.UserService;
import cn.caijiajia.user.utils.DataSourceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zhouairong
 */

@Service
@JobInfo
public class CleanUserPendingMessageJob extends JobExecutor {

    @Autowired
    private UserService userService;

    /* (non-Javadoc)
     * @see cn.caijiajia.schedulerplus.client.JobExecutor#execute(java.lang.String)
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            DynamicDataSource.DataSourceContextHolder.setHuanbeiType();
            userService.cleanUserPendingMessage();
            DynamicDataSource.DataSourceContextHolder.setLanshanType();
            userService.cleanUserPendingMessage();
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DataSourceUtil.clearDataSourceType();
        }
    }

}
