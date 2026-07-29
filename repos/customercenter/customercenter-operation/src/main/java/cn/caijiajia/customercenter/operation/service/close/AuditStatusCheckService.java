package cn.caijiajia.customercenter.operation.service.close;

import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.riskbizcore.feignclient.RiskbizcoreFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 功能描述：风险审核注销校验,需校验是否有未终态的审核流程
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
@Service
@Slf4j
public class AuditStatusCheckService implements CloseCheckServiceInterface {

    @Autowired
    private RiskbizcoreFeignClient riskbizcoreFeignClient;

    @Override
    public SystemCheckResult checkClose(String uid) {
        SystemCheckResult checkResult = SystemCheckResult.builder()
                .systemType(getSystemType())
                .build();
        try {
            // 查询未完成审核数
            Integer unfinishedNum = riskbizcoreFeignClient.unfinishedNum(uid);
            // 未完成审核数为0,可注销
            if (unfinishedNum.equals(0)) {
                checkResult.markAsPassed();
                return checkResult;
            }
            CloseCheckDetail detail = CloseCheckDetail.builder()
                    .unfinishedAuditNum(unfinishedNum)
                    .build();
            LogUtil.info("风险审核注销校验未通过", "checkClose", uid, detail);
            checkResult.markAsNotPassed(detail);
        } catch (Exception e) {
            LogUtil.warn("风险审核注销校验异常", "checkClose", e, uid);
            checkResult.markAsFailed(e);
        }
        return checkResult;
    }

    /**
     * 获取系统类型
     *
     * @return 系统枚举
     */
    @Override
    public InternalCheckSystemEnum getSystemType() {
        return InternalCheckSystemEnum.AUDIT_STATUS;
    }

}
