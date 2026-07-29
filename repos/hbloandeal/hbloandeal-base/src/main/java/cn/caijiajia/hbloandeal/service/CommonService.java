package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.DarkPeriodBo;
import cn.caijiajia.hbloandeal.bo.loan.DarkPeriodConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanproduct.common.constant.PointEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

@Slf4j
@Service
public class CommonService {

    @Autowired
    private Configs configs;

    /**
     * 根据配置判断是否轻资产资方
     *
     * @param bank 资方
     * @return 是否轻资产
     */
    public boolean isSeamless(String bank) {
        if (configs.getSeamlessBanks() != null && StringUtils.isNotEmpty(bank)) {
            return configs.getSeamlessBanks().contains(bank);
        }
        return false;
    }

    /**
     * 查询是否处于黑暗期
     *
     * @param bank
     * @param pointEnum
     * @return 返回配置的话术
     */
    public DarkPeriodBo isDarkPeriod(String bank, PointEnum pointEnum) {
        DarkPeriodBo darkPeriodBo = DarkPeriodBo.builder().darkPeriod(false).message("").build();
        if (configs.getDarkPeriodConfig() != null) {
            Map<String, Map<PointEnum, DarkPeriodConfig>> darkPeriodConfigs = configs.getDarkPeriodConfig();
            Map<PointEnum, DarkPeriodConfig> pointConfig = darkPeriodConfigs.get(bank);
            if (pointConfig != null) {
                DarkPeriodConfig periodConfig = pointConfig.get(pointEnum);
                if (periodConfig != null) {
                    String nightStartTimeStr = periodConfig.getNightStartTime();
                    String morningEndTimeStr = periodConfig.getMorningEndTime();
                    String guideWords = periodConfig.getGuideWords();
                    guideWords = StringUtil.isNotEmpty(guideWords) ? guideWords : "暂时无法借还款";
                    Date now = new Date();
                    String[] nightStartTime = nightStartTimeStr.split(":");
                    String[] morningEndTime = morningEndTimeStr.split(":");
                    DateTime startTimeOfDay = new DateTime(now).withHourOfDay(0).withMinuteOfHour(0).withSecondOfMinute(0);
                    Date morningTimeLimit = startTimeOfDay.plusHours(Integer.valueOf(morningEndTime[0]))
                            .plusMinutes(Integer.valueOf(morningEndTime[1]))
                            .plusSeconds(Integer.valueOf(morningEndTime[2]))
                            .toDate();
                    if (now.before(morningTimeLimit)) {
                        //黑暗期
                        darkPeriodBo.setDarkPeriod(true);
                        darkPeriodBo.setMessage(guideWords);
                        return darkPeriodBo;
                    }
                    Date nightTimeLimit = startTimeOfDay.plusHours(Integer.valueOf(nightStartTime[0]))
                            .plusMinutes(Integer.valueOf(nightStartTime[1]))
                            .plusSeconds(Integer.valueOf(nightStartTime[2]))
                            .toDate();
                    if (now.after(nightTimeLimit)) {
                        //黑暗期
                        darkPeriodBo.setDarkPeriod(true);
                        darkPeriodBo.setMessage(guideWords);
                        return darkPeriodBo;
                    }
                }
            }
        }
        return darkPeriodBo;
    }

    /**
     * 现金贷分支
     *
     * @return 返回配置的话术
     */
    public boolean toLendCash(String businessType) {
        return BizTypeCode.isHbImpRest(businessType) || BizTypeCode.isCash(businessType) || BizTypeCode.isHugeLoan(businessType) || BizTypeCode.isBusinessLoan(businessType);
    }


}
