package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.common.constant.SmartFunSwitchCode;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.ConfigSmartFunctions;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.configuration.dto.DarkPeriodConfig;
import cn.caijiajia.repayfront.domain.bo.DarkPeriodBo;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.IRepayRuleConfigService;
import cn.caijiajia.repayfront.util.DateUtil;
import cn.caijiajia.repayfront.util.Logger;
import com.google.common.base.Predicate;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

/**
 * Created by zengxiaojie on 2019/07/04.
 * 黑暗期
 */
@Slf4j
@Component
public class CheckFundDarkPeriodPredicate implements Predicate<RepayOrderBo> {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private Configs configs;

    @Autowired
    private ConfigSmartFunctions configSmartFunctions;

    @Autowired
    private IFundConfigGather fundConfigGather;

    @Autowired
    private IRepayRuleConfigService repayRuleConfigService;

    @Override
    public boolean apply(RepayOrderBo repayOrderBo) {
        if(configs.getNewCheckDarkGrayUidConf().stream().anyMatch(repayOrderBo.getUid()::startsWith)){
            return true;
        }
        DarkPeriodBo darkPeriod;
        if (!configSmartFunctions.isSwitchOn(SmartFunSwitchCode.REPAY_DARK_PERIOD.REPAY_DARK_PERIOD, repayOrderBo.getUid())) {
            darkPeriod = isDarkPeriod(repayOrderBo.getAssetBank());
        } else {
            String darkPeriodMsg = repayRuleConfigService.repayDarkPeriodBlock(repayOrderBo.getAssetBank(), repayOrderBo.getAssetId(), repayOrderBo.getUid());
            darkPeriod = DarkPeriodBo.builder()
                    .darkPeriod(StringUtils.isNotBlank(darkPeriodMsg))
                    .message(darkPeriodMsg)
                    .build();
        }
        if (darkPeriod.isDarkPeriod()) {
            if (!configSmartFunctions.isSwitchOn(SmartFunSwitchCode.REPAY_CHECK_DARK_MSG)) {
                darkPeriod.setMessage(ErrorResponseConstants.DARK_PERIOD.getMsg());
            }
            LOGGER.warn(null, String.format("资方正处于还款黑暗期内，还款被阻塞，bank:%s，assetId：%s", repayOrderBo.getAssetBank(), repayOrderBo.getAssetId()));
            throw new RepayFrontBizException(ErrorResponseConstants.DARK_PERIOD.getCode(), darkPeriod.getMessage());
        }

        return true;
    }

    public DarkPeriodBo isDarkPeriod(String bank) {
        DarkPeriodBo darkPeriodBo = DarkPeriodBo.builder().darkPeriod(false).message("").build();
        if (configs.getDarkPeriodConfig() == null) {
            return darkPeriodBo;
        }

        Map<String, Map<String, DarkPeriodConfig>> darkPeriodConfigs = configs.getDarkPeriodConfig();
        Map<String, DarkPeriodConfig> pointConfig = darkPeriodConfigs.get(bank);
        if (pointConfig != null) {
            DarkPeriodConfig periodConfig = pointConfig.get("REPAY");
            if (periodConfig != null) {
                String guideWords = periodConfig.getGuideWords();
                guideWords = !Strings.isNullOrEmpty(guideWords) ? guideWords : "暂时无法还款";

                String startTimeStr = periodConfig.getNightStartTime();
                String endTimeStr = periodConfig.getMorningEndTime();

                if (DateUtil.isInHour(new Date(), startTimeStr, endTimeStr)) {
                    //黑暗期
                    darkPeriodBo.setDarkPeriod(true);
                    darkPeriodBo.setMessage(guideWords);
                    return darkPeriodBo;
                }
            }
        }

        return darkPeriodBo;
    }
}
