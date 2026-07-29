package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.channelcore.entity.mqdto.ClosedAccountInfo;
import cn.caijiajia.channelcore.service.common.datafix.BaseApiDataFixService;
import cn.caijiajia.channelcore.service.common.datafix.IApiDataFixService;
import cn.caijiajia.channelcore.service.common.user.CloseAccountService;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;

/**
 * 账户注销修复
 */
@Slf4j
@Service
public class CloseAccountFixServiceImpl extends BaseApiDataFixService implements IApiDataFixService {

    @Autowired
    private CloseAccountService closeAccountService;

    @Override
    public String fixType() {
        return "FIX_CLOSE_ACCOUNT";
    }

    /**
     * 修复 by job
     * @param externalData job参数
     */
    @Override
    public void fixByJob(String externalData) {
        final String uid = JSON.parseObject(externalData).getString("uid");
        final String closedTime = JSON.parseObject(externalData).getString("closedTime");
        this.doFix(uid, closedTime);
    }

    /**
     * 修复 by dp
     * @param externalData job参数
     */
    @Override
    public void fixByDp(String externalData) {
        super.fixAsync(externalData, () -> super.fixFromOssFile(externalData, dataLineMap -> {
            final String uid = dataLineMap.get("uid");
            final String closedTime = dataLineMap.get("closedTime");
            this.doFix(uid, closedTime);
        }));
    }


    private void doFix(String uid, String closedTime) {
        try {
            log.info("uid {} and closedTime {} start fix close account", uid, closedTime);
            List<ClosedAccountInfo> closedAccountInfos = Lists.newArrayList();

            ClosedAccountInfo closedAccountInfo = new ClosedAccountInfo();
            closedAccountInfo.setUid(uid);
            closedAccountInfo.setClosedTime(DateUtil.parseDate(STANDARD_DATE_TIME_FORMAT,closedTime));
            closedAccountInfos.add(closedAccountInfo);
            closeAccountService.closeAccountHandle(JSON.toJSONString(closedAccountInfos));
        }catch (Exception e){
            log.error(String.format("uid %s and closedTime %s doFix error", uid, closedTime), e);
        }
    }

}
