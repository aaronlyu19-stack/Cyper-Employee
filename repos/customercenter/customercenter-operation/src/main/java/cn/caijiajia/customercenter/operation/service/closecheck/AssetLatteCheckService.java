package cn.caijiajia.customercenter.operation.service.closecheck;

import cn.caijiajia.account.common.resp.assets.AssetsPositionResp;
import cn.caijiajia.account.feignclient.AccountFeignClient;
import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 功能描述：拿铁资产校验服务
 *
 * @author 刘豪
 * @date 2024/5/24 11:39
 */
@Service
@Slf4j
public class AssetLatteCheckService extends CheckService {

    public static final String ACCOUNT_ASSETS_USER_UID_POSITION = "/account/assets/user/{uid}/position";
    public static final String NO_CHECK = "无须检查";
    public static final String datasourceName = "拿铁是否有资产";
    public static final String POSITION_ZERO = "无持仓(0): 无资产&无用户设备信息";
    public static final String POSITION_TWO = "不明确(2): 无资产&查到用户设备信息";
    public static final String POSITION_ONE = "持仓(1): 有资产";
    @Resource
    private AccountFeignClient accountFeignClient;

    /**
     * 用户注销检查是否有拿铁资产 - 灰度开关，拿铁下线后生效
     */
    private boolean isCheckLatteAsset() {
        return this.isEnabled("user:close:latte:asset:check");

    }

    /**
     * 根据指定用户的UID检查关闭审计报告。
     *
     * @param uid 用户的唯一标识符。
     * @return 返回一个客户关闭审计报告，包含了检查的步骤信息、结果等。
     */
    @Override
    public CustomerCloseAuditReport checkClose(String uid) {
        // 初始化审计报告，设置基础信息
        CustomerCloseAuditReport auditReport = CustomerCloseAuditReport.builder()
                .stepName(CloseCheckTypeEnum.LATTE.getDesc())
                .stepType(CloseCheckTypeEnum.LATTE.name())
                .customerUid(uid)
                .dataSource(ACCOUNT_ASSETS_USER_UID_POSITION)
                .build();

        // 检查是否需要进行Latte资产的检查
        if (!isCheckLatteAsset()) {
            // 如果不需要检查，则直接标记审计通过，并设置原因
            auditReport.setAuditFlag(true);
            auditReport.setAuditReason(NO_CHECK);
            return auditReport;
        }

        // 生成Latte资产校验报告
        return generateLatteAssetReport(uid, auditReport);

    }


    /**
     * 生成Latte资产校验报告
     *
     * @param uid         用户的唯一标识符
     * @param auditReport 检查 报告
     * @return 注销报告
     */
    private CustomerCloseAuditReport generateLatteAssetReport(String uid, CustomerCloseAuditReport auditReport) {
        try {
            AssetsPositionResp res = null;

            try {
                res = accountFeignClient.assetsPosition(uid);
            } catch (Exception e) {
                log.warn("{} - 请求失败 - {}", datasourceName, uid, e);
                Preconditions.checkState(false, "%s - 请求失败", datasourceName);
            }

            Preconditions.checkState(res != null, "%s - 返回为空(null)", datasourceName);

            // 0 和 2 均作为无资产处理
            switch (res.getPosition()) {
                case "0":
                    auditReport.setAuditFlag(true);
                    auditReport.setAuditReason(POSITION_ZERO);
                    break;
                case "2":
                    auditReport.setAuditFlag(true);
                    auditReport.setAuditReason(POSITION_TWO);
                    break;

                case "1":
                    auditReport.setAuditFlag(false);
                    auditReport.setSkipAuditFlag(false);
                    auditReport.setAuditReason(POSITION_ONE);
                    auditReport.setNeedConfirm(true);
                    break;

                default:
                    Preconditions.checkState(false, "未知的持仓(position) - %s", res.getPosition());
            }
        } catch (Exception e) {
            log.warn("用户注销 - 失败 - uid: {} - 原因: {}", uid, e.getMessage(), e);
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(false);
            auditReport.setAuditReason(e.getMessage());
        }
        return auditReport;
    }
}
