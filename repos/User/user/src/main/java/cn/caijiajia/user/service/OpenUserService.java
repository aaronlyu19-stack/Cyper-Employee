/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.sequence.client.SequenceClient;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.mapper.UserMobileHashMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author Elliott
 */
@Service
public class OpenUserService {

    private static Logger logger = LoggerFactory.getLogger(OpenUserService.class);

    @Autowired
    private Configs configs;

    @Autowired
    private AppService appService;

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private UserMobileHashMapper userMobileHashMapper;

    public boolean checkIfIdfaExists(String idfa) {

        try {
            Map<String, Object> sequence = sequenceClient.getBatchSeqNum("check_idfa");
            if (((Long) sequence.get("value")) > configs.getIdfaCheckDailyLimits()) {
                throw new CjjClientException(6051, "超过每日查询次数！");
            }

            if (appService.checkIfIdfaExists(idfa)) {
                return true;
            }
        } catch (CjjClientException e) {
            throw e;
        } catch (Exception e) {
            logger.warn("Failed in checkIfIdfaExists.", e);
            throw new CjjServerException(6053, "内部错误");
        }

        return false;
    }

    public List<String> getExistMobileHashes(List<String> mobileHashes) {

        try {
            if (mobileHashes == null || mobileHashes.size() == 0) {
                throw new CjjClientException(6052, "参数有误！");
            }

            if (mobileHashes.size() > 10000) {
                throw new CjjClientException(6053, "超过单次查询数量！");
            }

            Map<String, Object> sequence = sequenceClient.getBatchSeqNum("check_mobile_hashes");
            if (((Long) sequence.get("value")) > configs.getMobileCheckDailyLimits()) {
                throw new CjjClientException(6051, "超过每日查询次数！");
            }

            return userMobileHashMapper.getExistMobileHashes(mobileHashes);

        } catch (CjjClientException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed in getExistMobileHashes.", e);
            throw new CjjServerException(6054, "内部错误");
        }

    }

    public List<String> getExistActivatedMobiles(List<String> mobiles) {

        try {
            if (mobiles == null || mobiles.size() == 0) {
                throw new CjjClientException(6052, "参数有误！");
            }

            if (mobiles.size() > 10000) {
                throw new CjjClientException(6053, "超过单次查询数量！");
            }

            Map<String, Object> sequence = sequenceClient.getBatchSeqNum("check_mobiles");
            if (((Long) sequence.get("value")) > configs.getMobileCheckDailyLimits()) {
                throw new CjjClientException(6051, "超过每日查询次数！");
            }

            return userMobileHashMapper.getExistActivatedMobiles(mobiles);

        } catch (CjjClientException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed in getExistActivatedMobiles.", e);
            throw new CjjServerException(6054, "内部错误");
        }

    }

    public String getUidByMobileHash(String mobileHash) {
        return userMobileHashMapper.getUidByMobileHash(mobileHash);
    }

}
