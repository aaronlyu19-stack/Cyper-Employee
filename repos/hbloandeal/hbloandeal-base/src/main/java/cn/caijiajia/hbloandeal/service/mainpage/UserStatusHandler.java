package cn.caijiajia.hbloandeal.service.mainpage;

import cn.caijiajia.hbloandeal.bo.UserAuditStatusInfo;
import cn.caijiajia.hbloandeal.bo.UserReapplyInfo;
import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.common.constant.LoanProductConstants;
import cn.caijiajia.hbloandeal.common.enums.*;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.DsApplyStatusEnum;
import cn.caijiajia.hbloandeal.delegator.ApplyCenterFeignClient;
import cn.caijiajia.hbloandeal.delegator.HbapplycollectFeignClient;
import cn.caijiajia.hbloandeal.service.SysDateService;
import cn.caijiajia.hbloandeal.service.memoization.apply.UserReapplyInfoMemoizationService;
import cn.caijiajia.hbloandeal.service.user.SolutionInfoService;
import cn.caijiajia.lendengine.feignclient.LendEnginePreLoanFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Calendar;

/**
 * 获取用户状态
 * @author wangtingting
 * */
@Service
@Slf4j
public class UserStatusHandler {

    @Autowired
    private SolutionInfoService solutionInfoService;
    @Autowired
    private Configs configs;
    @Autowired
    private HbapplycollectFeignClient hbapplycollectFeignClient;
    @Autowired
    private SysDateService sysDateService;
    @Autowired
    private UserReapplyInfoMemoizationService userReapplyInfoMemoizationService;

    @Autowired
    private ApplyCenterFeignClient applyCenterFeignClient;

    @Autowired
    private LendEnginePreLoanFeignClient lendEnginePreLoanFeignClient;

    public UserStatusBo getUserStatusResp(String uid) {
        return getUserStatus(uid,false);
    }

    /**
     * 查询用户的状态信息
     *
     * @param uid
     * @param showDsEntry
     * @return
     */
    public UserStatusBo getUserStatus(String uid,boolean showDsEntry) {
        UserStatusBo userStatusBo = new UserStatusBo();
        if (LoanProductConstants.EMPTY_UUID.equals(uid) || StringUtils.isEmpty(uid)) {
            userStatusBo.setUserStatus(UserStatusEnum.GUEST);
            return userStatusBo;
        }

        UserAuditStatusInfo userInfo = hbapplycollectFeignClient.getUserAuditStatusInfo(uid);

        //查询是否为未知状态: 未申请 --- 未登录
        UserStatusEnum userStatus = getUnknownStatus(uid);

        // 查询是否是创建了申请步骤
        userStatus = (userStatus == null) ? getCreatedStatus(userInfo, uid, userStatusBo,showDsEntry) : userStatus;

        // 查询是否已经申请
        userStatus = (userStatus == null) ? getAuditedStatus(userInfo, uid,showDsEntry) : userStatus;

        userStatusBo.setUserStatus(userStatus);
        return userStatusBo;
    }

    /**
     * 用户ID未获取到或者没有发起申请
     *
     * @param uid
     * @return
     */
    private UserStatusEnum getUnknownStatus(String uid) {
        UserReapplyInfo userReapplyInfo = userReapplyInfoMemoizationService.get(uid);
        if (userReapplyInfo != null && ReapplyStatusEnum.fromCode(userReapplyInfo.getStatus()) == ReapplyStatusEnum.NOT_START && userReapplyInfo.getSteps() != null) {
            return solutionInfoService.overReapplyTime(userReapplyInfo) ? UserStatusEnum.OVER_TIME : UserStatusEnum.IN_REAPPLY_TIME;
        }

        return null;
    }


    /**
     * 获取申请创建流程的用户状态
     *
     * @param userInfo
     * @param uid
     * @param userStatusBo
     * @param showDsEntry
     * @return userStatusEnum
     */
    private UserStatusEnum getCreatedStatus(UserAuditStatusInfo userInfo, String uid, UserStatusBo userStatusBo,boolean showDsEntry) {
        if (!InfoStepEnum.CREATED.toString().equals(userInfo.getAuditStatus())) {
            return null;
        }
        if (StringUtils.isEmpty(userInfo.getApplyStep())) {
            return UserStatusEnum.NOT_APPLY;
        }
        if (DsApplyStatusEnum.PRE_AUDIT_FAIL.toString().equals(userInfo.getDsApplyStatus()) && showDsEntry) {
            return UserStatusEnum.DS_PRE_AUDIT_FAIL;
        }
        String applyStep = userInfo.getApplyStep();
        String[] split = applyStep.split(",");
        String currentStep = split[split.length - 1];
        ApplyStepEnum applyStepEnum = ApplyStepEnum.valueOf(currentStep);
        UserStatusEnum userStatusEnum = applyStepEnum.getUserStatusEnum();
        Integer step = getApplyStep(userInfo, uid);
        userStatusBo.setApplyStep(step);
        return userStatusEnum;
    }


    /**
     * 获取申请步骤
     *
     * @param userInfo
     * @param uid
     * @return
     */
    private Integer getApplyStep(UserAuditStatusInfo userInfo, String uid) {
        if (!InfoStepEnum.CREATED.toString().equals(userInfo.getAuditStatus())) {
            return null;
        }
        UserReapplyInfo userReapplyInfo = userReapplyInfoMemoizationService.get(uid);
        String applyProcess = solutionInfoService.getStepProcess(userInfo, userReapplyInfo);
        String[] process = applyProcess.split("-");
        Integer currentProcess = Integer.parseInt(process[0]);
        Integer totalProcess = Integer.parseInt(process[1]);
        return totalProcess - currentProcess;
    }

    /**
     * 审核的用户状态
     *
     * @param userInfo
     * @param uid
     * @param showDsEntry
     * @return
     */
    private UserStatusEnum getAuditedStatus(UserAuditStatusInfo userInfo, String uid, boolean showDsEntry) {

        String auditStatus = userInfo.getAuditStatus();
        //还享花直销申请状态
        boolean dsApplyCommit = AuditStatusEnum.AUDITING.toString().equals(auditStatus) && showDsEntry;
        if( dsApplyCommit && DsApplyStatusEnum.COMMITED.toString().equals(userInfo.getDsApplyStatus())){
            return UserStatusEnum.DS_APPLY_COMMITED;
        }
        if(dsApplyCommit && DsApplyStatusEnum.SUCCEED.toString().equals(userInfo.getDsApplyStatus())){
            return UserStatusEnum.DS_SUCCEED;
        }

        UserStatusEnum status = null;
        if (AuditStatusEnum.AUDITING.toString().equals(auditStatus)) {
            status = UserStatusEnum.AUTO_AUDITING;
        }

        String userAuditStatus = solutionInfoService.getAuditStatus(userInfo);

        if (AuditStatusEnum.ACCEPTED.toString().equals(userAuditStatus)) {
            status = UserStatusEnum.AUDIT_ACCEPTED;
        } else if (AuditStatusEnum.DENIED.toString().equals(auditStatus)) {
            status = UserStatusEnum.AUDIT_DENIED;
        }

        if (AuditStatusEnum.AUDITING.toString().equals(userAuditStatus)) {
            status = UserStatusEnum.AUTO_AUDITING;
        }

        if (AuditStatusEnum.DENIED.toString().equals(auditStatus) && userInfo.getAuditFinishAt() != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(userInfo.getAuditFinishAt());
            //FIXME 授信结果延迟展示时间
            calendar.add(Calendar.HOUR, configs.getAuditStatusVisibleDelayHour());
            if (sysDateService.getDate().compareTo(calendar.getTime()) < 0) {
                status = UserStatusEnum.AUTO_AUDITING;
            }
        }
        if (UserStatusEnum.AUTO_AUDITING.equals(status)) {
            Boolean isGreyListIng = applyCenterFeignClient.isGreyListIng(uid);
            if (isGreyListIng != null && isGreyListIng) {
                status = UserStatusEnum.GREY_LIST_SUPPLEMENT;
            }
        }

        boolean preLoanSwitchOpen = UserStatusEnum.AUTO_AUDITING.equals(status) && configs.getPreLoanSwitch() != null && configs.getPreLoanSwitch() == 1;
        if (preLoanSwitchOpen) {
            //是否已经成功提交预借款
            boolean hasPreLoanRequest = lendEnginePreLoanFeignClient.hasPreLoanInfo(uid);
            status = hasPreLoanRequest ? UserStatusEnum.AUTO_AUDITING : UserStatusEnum.PRELOAN;
        }
        return status;
    }
}
