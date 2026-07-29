package cn.caijiajia.hbloandeal.service.user;

import cn.caijiajia.hbloandeal.bo.UserAuditStatusInfo;
import cn.caijiajia.hbloandeal.bo.UserReapplyInfo;
import cn.caijiajia.hbloandeal.common.enums.ApplyStepEnum;
import cn.caijiajia.hbloandeal.common.enums.AuditStatusEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.SysDateService;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by zhangzhiwei on 17/2/13.
 */
@Slf4j
@Service
public class SolutionInfoService {

    @Autowired
    private Configs configs;

    @Autowired
    private SysDateService sysDateService;

    public String getAuditStatus(UserAuditStatusInfo userInfo) {
        String origin = userInfo.getAuditStatus();

        if (needJustTime(origin) && cantShowAccept(getFinishAt(userInfo))) {
            return AuditStatusEnum.AUDITING.toString();
        }

        return origin;
    }

    private DateTime getFinishAt(UserAuditStatusInfo userInfo) {
        if (userInfo.getAuditFinishAt() == null) {
            return new DateTime().minusDays(1000);
        }
        Date auditFinishAt = userInfo.getAuditFinishAt();
        return new DateTime(auditFinishAt);
    }

    private boolean needJustTime(String origin) {
        return configs.getTimeSeeAccept() != null
                && AuditStatusEnum.ACCEPTED.toString().equals(origin);
    }

    private boolean cantShowAccept(DateTime auditFinishAtJ) {
        return auditFinishAtJ.plusMinutes(configs.getTimeSeeAccept())
                .isAfter(new DateTime(sysDateService.getDate()));
    }

    public boolean overReapplyTime(UserReapplyInfo userReapplyInfo) {
        return new Date().after(userReapplyInfo.getEffectiveEnd());
    }


    public String getStepProcess(UserAuditStatusInfo userInfo, UserReapplyInfo userReapplyInfo) {
        String applyProgress = "";
        if (userReapplyInfo != null && userReapplyInfo.getStatus().toString().equals("2") && userReapplyInfo.getSteps() != null) {
            applyProgress = getStepProcess4Reapply(userInfo, userReapplyInfo);
        } else {
            applyProgress = getStepProcess4NormalApply(userInfo);
        }
        return applyProgress;
    }

    private String getStepProcess4NormalApply(UserAuditStatusInfo userInfo) {
        Integer totalSteps = 0;
        if (StringUtils.isNotEmpty(userInfo.getApplyRoute())) {
            totalSteps = userInfo.getApplyRoute().split(",").length;
            if (userInfo.getApplyRoute().contains("0")) {
                totalSteps--;
            }
        } else {
            totalSteps = configs.getTotalSteps();
        }

        int currentProcess = 0;

        if (StringUtils.isNotEmpty(userInfo.getApplyStep())) {
            if (userInfo.getApplyStep().contains(ApplyStepEnum.CONTRACT.toString())) {
                currentProcess = userInfo.getApplyStep().split(",").length - 1;
            } else {
                currentProcess = userInfo.getApplyStep().split(",").length;
            }
        }

        return currentProcess + "-" + totalSteps;
    }

    private String getStepProcess4Reapply(UserAuditStatusInfo userInfo, UserReapplyInfo userReapplyInfo) {
        Integer totalSteps = 5;
        List<String> split = Lists.newArrayList(Splitter.on(",").split(userInfo.getApplyStep()));
        String currentStep = split.get(split.size() - 1);
        int currentProcess = 0;
        int stepLength = userReapplyInfo.getSteps().split(",").length;
        if (StringUtils.isNotEmpty(userInfo.getApplyStep())) {
            if (stepLength == 5) {
                currentProcess = userInfo.getApplyStep().split(",").length;
            } else if (stepLength == 4) {
                if (split.indexOf(currentStep) == 0) {
                    currentProcess = 2;
                } else if (split.indexOf(currentStep) == 1) {
                    currentProcess = 3;
                } else if (split.indexOf(currentStep) == 2) {
                    currentProcess = 4;
                }
            } else if (stepLength == 3) {
                if (split.indexOf(currentStep) == 0) {
                    currentProcess = 2;
                } else if (split.indexOf(currentStep) == 1) {
                    currentProcess = 4;
                }
            } else if (stepLength == 2) {
                if (split.indexOf(currentStep) == 0) {
                    currentProcess = 4;
                }
            }
        }
        return currentProcess + "-" + totalSteps;
    }
}


