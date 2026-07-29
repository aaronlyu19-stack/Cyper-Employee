package cn.caijiajia.channelcore.service.common.access;

import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.RedisUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @description: 撞库策略service
 * @author: xiajiyun
 * @createDate: 2023-03-23 6:15 下午
 */
@Service
@Slf4j
public class AccessStrategyService {

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 0点～6点累计撞库总量
     * @param assessZeroFuseTotalDate
     * @param channel
     * @param accessStage 撞库类型 AccessStepEnum
     * @return
     */
    public String getAssessZeroFuseTotal(String assessZeroFuseTotalDate, String channel, String accessStage){
        log.info("getAssessZeroFuseTotal, assessZeroFuseTotalDate = {}, channel = {}, accessStage = {}",
                assessZeroFuseTotalDate, channel, accessStage);
        String currentDateStr = DateUtil.convertSimpleDateString(new Date());
        String redisKey = String.format(CommonConsts.ASSESS_ZERO_FUSE_TOTAL_KEY, channel, accessStage,currentDateStr);
        return getAssessTotal(assessZeroFuseTotalDate, redisKey);
    }

    /**
     * 6点后～截止当前时间累计撞库总量
     * @param assessSixFuseTotal
     * @param channel
     * @param accessStage 撞库类型 AccessStepEnum
     * @return
     */
    public String getAssessSixFuseTotal(String assessSixFuseTotal, String channel, String accessStage){
        log.info("getAssessSixFuseTotal, assessSixFuseTotal = {}, channel = {}, accessStage = {}",
                assessSixFuseTotal, channel, accessStage);
        String currentDateStr = DateUtil.convertSimpleDateString(new Date());
        String redisKey = String.format(CommonConsts.ASSESS_SIX_FUSE_TOTAL_KEY, channel, accessStage, currentDateStr);
        return getAssessTotal(assessSixFuseTotal, redisKey);
    }

    /**
     * 累计准入撞库总量
     *
     * @return
     */
    private String getAssessTotal(String assessDateConfPlus, String redisKey) {
        if (StringUtils.isBlank(assessDateConfPlus)) {
            log.info("assessDateConfplus = {}, confplus未配置时间区间", assessDateConfPlus);
            return null;
        }
        // 处理时间拼接
        String[] split = assessDateConfPlus.split("-");
        int length = 2;
        if (split.length != length) {
            return null;
        }
        try {
            String ymd = DateUtil.currentDate();
            String fmt = "%s %s";
            String startStr = String.format(fmt, ymd, split[0]);
            String endStr = String.format(fmt, ymd, split[1]);
            // 时间区间
            Date startDate = DateUtil.parseDate(DateUtil.STANDARD_DATE_TIME_FORMAT, startStr);
            Date endDate = DateUtil.parseDate(DateUtil.STANDARD_DATE_TIME_FORMAT, endStr);
            // 判断当前系统时间是否在配置的区间
            boolean scope = DateUtil.isScope(startDate, endDate, new Date());
            // 撞库统计到redis
            if (scope) {
                String redisValue = redisUtil.get(redisKey);
                log.info("assessDateConfplus = {}, 累计准入撞库总量, redisValue = {}", assessDateConfPlus, redisValue);

                Long increment = null;
                if (StringUtils.isNotBlank(redisValue)) {
                    increment = redisUtil.increment(redisKey, Long.parseLong(redisValue), CommonConsts.ASSESS_STRATEGY_KEY_TTL, TimeUnit.HOURS);
                } else {
                    increment = redisUtil.increment(redisKey, 0, CommonConsts.ASSESS_STRATEGY_KEY_TTL, TimeUnit.HOURS);
                }
                return Objects.nonNull(increment) ? increment.toString() : null;
            }
        } catch (Exception e) {
            log.warn("assessDateConfplus = {}, 累计准入撞库总量出现异常:", assessDateConfPlus, e);
        }
        return null;
    }


}
