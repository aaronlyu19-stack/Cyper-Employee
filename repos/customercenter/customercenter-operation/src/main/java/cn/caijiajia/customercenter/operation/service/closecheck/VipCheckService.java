package cn.caijiajia.customercenter.operation.service.closecheck;

import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.vipship.common.resp.VipCheckStatusInfoResp;
import cn.caijiajia.vipship.feignclient.VipAccountFeignClient;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 功能描述：检查用户的会员资格情况
 * 通过会员系统查询注销是否需要确认
 *
 * @author 刘豪
 * @date 2024/5/24 15:01
 */
@Service
@Slf4j
public class VipCheckService extends CheckService implements CheckServiceInterface {

    public static final String NEED_CONFORM_REASON = "需用户确认“是否注销会员”";
    public static final String NO_NEED = "无需";
    @Resource
    private VipAccountFeignClient vipAccountFeignClient;

    /**
     * 检查用户的会员资格情况
     *
     * @param uid 用户id
     * @return 审核报告
     */
    @Override
    public CustomerCloseAuditReport checkClose(String uid) {

        CustomerCloseAuditReport auditReport = CustomerCloseAuditReport.builder()
                .stepName(CloseCheckTypeEnum.VIP.getDesc())
                .stepType(CloseCheckTypeEnum.VIP.name())
                .customerUid(uid)
                .dataSource("/vipship/userLogout/checkVip")
                .build();
        try {
            VipCheckStatusInfoResp res = getVipCheckStatusInfoResp(uid);
            if (res.isClosable()) {
                auditReport.setNeedConfirm(res.isNeedConfirm());
                if (res.isNeedConfirm()) {
                    auditReport.setAuditFlag(false);
                    auditReport.setSkipAuditFlag(true);
                    auditReport.setAuditReason(NEED_CONFORM_REASON);
                    return auditReport;
                }
                auditReport.setAuditFlag(true);
                auditReport.setAuditReason(NO_NEED);
                return auditReport;
            }
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(true);
            auditReport.setAuditReason(res.getTips());
            return auditReport;

        } catch (Exception e) {
            log.warn("用户注销 - 失败 - uid: {} - 原因: {}", uid, e.getMessage(), e);
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(true);
            auditReport.setAuditReason(e.getMessage());
        }

        return auditReport;
    }

    /**
     * 获取会员系统查询注销是否需要确认
     *
     * @param uid 客户UID
     * @return 会员系统注销检查
     */
    private VipCheckStatusInfoResp getVipCheckStatusInfoResp(String uid) {
        VipCheckStatusInfoResp res = null;
        String datasourceName = "会员系统查询查询注销是否需要确认";
        try {
            res = vipAccountFeignClient.getCheckVipInfo(uid);
        } catch (Exception e) {
            log.warn("{} - 请求失败 - {}", datasourceName, uid, e);
            Preconditions.checkState(false, "%s - 请求失败", datasourceName);
        }

        Preconditions.checkState(res != null, "%s - 返回为空(null)", datasourceName);

        return res;

    }
}
