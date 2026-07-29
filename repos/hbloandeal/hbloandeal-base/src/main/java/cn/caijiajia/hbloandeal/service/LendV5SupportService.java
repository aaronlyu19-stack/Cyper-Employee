package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.bo.configs.H5LendPageConfig;
import cn.caijiajia.hbloandeal.common.bo.DescPositionBo;
import cn.caijiajia.hbloandeal.common.enums.NoticePositionEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.lend.v2.common.LendLocationDto;
import cn.caijiajia.hbloandeal.lend.v3.LendV5SchemePageConfigInfo;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 借款5.0服务类
 *
 * @author 郭永康
 * @date 2024-07-13 11:54
 */
@Slf4j
@Service
public class LendV5SupportService {

    @Autowired
    private LendUpgradeConfigs upgradeConfigs;

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService cacheService;


    /**
     * 设置借款居住地位置信息。
     *
     * @param lendV5Flag      标志位，指示是否使用V5版本的借书功能。
     * @param lendLocationDto 借款居住地的数据传输对象，用于存储和传递借款居住地位置信息。
     */
    public void setLendLocationPosition(Boolean lendV5Flag, LendLocationDto lendLocationDto) {
        // 当lendV5Flag为true且lendLocationDto不为空时，更新借款居住地位置的公告栏位置信息
        try{
            if (BooleanUtils.isTrue(lendV5Flag) && null != lendLocationDto) {
                DescPositionBo positionBo = upgradeConfigs.getLendV5DescPositionConfig();
                DescPositionBo.PositionInfo lendLocation = positionBo.getLendLocation();
                lendLocationDto.setDescPosition(getNoticePosition(lendLocation));
            }
        }catch (Exception e){
            log.error("设置借款居住地位置信息异常",e);
            lendLocationDto.setDescPosition(NoticePositionEnum.UP.name());
        }
    }





    /**
     * 根据借款生命周期查询是否只能使用借记卡的提示信息。
     *
     * @param loanLifeToken 借款生命周期，用于查询贷款状态。
     * @return 只能使用借记卡的提示信息。如果处于借款5.0灰度测试中，且配置了特定的提示信息，则返回相应的格式化信息；
     * 否则，返回通用的提示信息。
     */
    public String queryOnlyUseDebitCardMsg(String loanLifeToken) {
        // 查询是否处于借款5.0灰度测试中
        boolean result = cacheService.queryLendV5Flag(loanLifeToken);

        if (result) {
            // 获取借款5.0配置信息
            LendV5SchemePageConfigInfo v5Config = upgradeConfigs.getLendV5SchemePageConfig();
            String onlyUseDebitCardMsg = v5Config.getOnlyUseDebitCardMsg();

            // 判断是否配置了特定的提示信息
            if (StringUtil.isNullOrEmpty(onlyUseDebitCardMsg)) {
                // 如果没有配置特定提示信息，则返回通用提示信息
                return configs.getUserCardMsgConfig().queryOnlyUseDebitCardMsg();
            }

            // 如果配置了特定提示信息且包含格式化参数，则格式化输出带时间的信息
            if (onlyUseDebitCardMsg.contains("%s")) {
                return String.format(onlyUseDebitCardMsg, DateUtil.convert2Str(new Date(new Date().getTime() + 30 * 60 * 1000), "HH:mm"));
            }

            // 返回配置的特定提示信息
            return onlyUseDebitCardMsg;
        }

        // 如果不在借款5.0灰度测试中，返回通用提示信息
        return configs.getUserCardMsgConfig().queryOnlyUseDebitCardMsg();
    }




    /**
     * 根据通知位置信息获取通知的位置名称
     *
     * @param positionInfo 通知位置的信息对象，包含位置是否上移的标志
     * @return 通知位置的名称，根据位置是否上移返回不同的值
     * 如果位置上移，则返回"UP"；否则返回"DOWN"
     */
    public String getNoticePosition(DescPositionBo.PositionInfo positionInfo) {
        // 判断通知位置是否上移
        if (positionInfo.isDescPositionUp()) {
            return NoticePositionEnum.UP.name();
        } else {
            return NoticePositionEnum.DOWN.name();
        }
    }

    /**
     * 根据lendV5Flag决定是否设置借款5.0的还款方式描述。
     * 当lendV5Flag为真时，从升级配置中获取借款5.0还款方案页面配置，并将描述信息设置到还款方法信息中。
     * 如果借款5.0还款方式下方描述配置为空，则记录警告日志并退出函数。
     *
     * @param h5Repayment 原配置信息
     * @param lendV5Flag  标志位，用于判断是否需要设置借款5.0的还款方式描述。
     */
    public void setShowDescForLendV5(H5LendPageConfig.H5Repayment h5Repayment, Boolean lendV5Flag) {
        // 判断是否需要设置借款5.0的还款方式描述
        if (BooleanUtils.isNotTrue(lendV5Flag)) {
            return;
        }
        // 从升级配置中获取借款5.0还款方案页面配置
        LendV5SchemePageConfigInfo v5SchemePageConfig = upgradeConfigs.getLendV5SchemePageConfig();
        // 如果还款方案页面配置为空，则记录警告日志并返回
        if (null == v5SchemePageConfig) {
            log.warn("借款5.0还款方式下方描述配置为空异常");
            return;
        }
        // 替换
        h5Repayment.setFreeRepayPlanRichText(v5SchemePageConfig.getRepayPlanText());
        h5Repayment.setRepayPlanRichText(v5SchemePageConfig.getRepayPlanText());
    }
}
