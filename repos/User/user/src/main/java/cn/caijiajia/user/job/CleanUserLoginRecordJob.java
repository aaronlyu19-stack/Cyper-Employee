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
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;


/**
 * @author zhouairong
 */

@Service
@JobInfo
@Slf4j
public class CleanUserLoginRecordJob extends JobExecutor {

    @Autowired
    private UserService userService;

    @Autowired
    private UserDao userDao;

    /* (non-Javadoc)
     * @see cn.caijiajia.schedulerplus.client.JobExecutor#execute(java.lang.String)
     */
    @Override
    public JobResult execute(String jobScheduleId, String externalData) {
        try {
            Date minTime = new Date(System.currentTimeMillis() - 172800000l);
            int start = 0;
            final int limitSize = 300;
            List<String> uids = userDao.selectUidsByPage(minTime, start, limitSize);

            while (!CollectionUtils.isEmpty(uids)) {
                for (String uid : uids) {
                    if (!Boolean.TRUE.equals(getRunningFlag(jobScheduleId))) {
                        break;
                    }
                    userService.cleanUserLoginRecord(uid, minTime);
                    log.info("clean user login record success, start={}", start);
                }

                if (!Boolean.TRUE.equals(getRunningFlag(jobScheduleId))) {
                    break;
                }
                start = start + limitSize;
                uids = userDao.selectUidsByPage(minTime, start, limitSize);
            }
            log.info("clean user login record over");
        } catch(Exception e) {
            log.error("clean user login record error", e);
        }


        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
