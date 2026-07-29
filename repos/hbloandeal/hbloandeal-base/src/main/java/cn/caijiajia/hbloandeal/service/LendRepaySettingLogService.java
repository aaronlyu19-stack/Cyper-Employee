package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.domain.LendRepaySettingLog;
import cn.caijiajia.hbloandeal.domain.LendRepaySettingLogExample;
import cn.caijiajia.hbloandeal.mapper.LendRepaySettingLogMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * lend_repay_setting_log 表相关操作
 *
 * @author hh～～
 * @date 2024-02-01 10:43
 */
@Service
public class LendRepaySettingLogService {
    @Autowired
    private LendRepaySettingLogMapper lendRepaySettingLogMapper;

    /**
     * 根据订单号获取生效的设置
     *
     * @param orderNo 订单号
     * @param uid     用户id
     * @param type    设置类型
     * @return 借还款设置相关记录
     */
    public LendRepaySettingLog getLendRepaySettingLogByOrderNo(String orderNo, String uid, String type) {
        LendRepaySettingLogExample lendRepaySettingLogExample = new LendRepaySettingLogExample();
        lendRepaySettingLogExample.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andUidEqualTo(uid)
                .andSettingTypeEqualTo(type)
                .andEffectiveEqualTo(true);
        List<LendRepaySettingLog> settingLogList = lendRepaySettingLogMapper.selectByExample(lendRepaySettingLogExample);
        if (CollectionUtils.isNotEmpty(settingLogList)) {
            return settingLogList.get(0);
        } else {
            return null;
        }
    }
}
