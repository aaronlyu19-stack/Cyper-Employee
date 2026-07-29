package cn.caijiajia.customercenter.operation.service.closecheck;

import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.lendengine.common.preloan.PreLoanInfoResp;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 功能描述：预借款校验
 *
 * @author 刘豪
 * @date 2024/5/24 15:18
 */
@Service
@Slf4j
public class PreLoanCheckService extends CheckService {


    @Resource
    private LendEngineRouteFeignClient lendEngineRouteFeignClient;

    /**
     * 预借款校验
     * @param uid 用户id
     * @return 预借款校验报告
     */
    @Override
    public CustomerCloseAuditReport checkClose(String uid) {

        CustomerCloseAuditReport auditReport = CustomerCloseAuditReport.builder()
                .stepName(CloseCheckTypeEnum.PRE_LOAN.getDesc())
                .stepType(CloseCheckTypeEnum.PRE_LOAN.name())
                .customerUid(uid)
                .dataSource("/lendengine/openapi/getPreLoanInfo/{uid}")
                .build();

        try {
            PreLoanInfoResp preLoanInfoResp = null;
            String datasourceName = "获取预借款用户状态";
            try {
                preLoanInfoResp = lendEngineRouteFeignClient.queryPreLoanInfo(uid);
            } catch (Exception e) {
                log.warn("{} - 请求失败 - {}", datasourceName, uid, e);
                Preconditions.checkState(false, "%s - 请求失败", datasourceName);
            }

            if (preLoanInfoResp != null
                    && CollectionUtils.isNotEmpty(preLoanInfoResp.getPreLoanInfoList())) {
                List<PreLoanInfoResp.PreLoanInfo> preLoanInfoList = preLoanInfoResp.getPreLoanInfoList();
                Optional<PreLoanInfoResp.PreLoanInfo> first =
                        preLoanInfoList.stream().max(Comparator.comparing(PreLoanInfoResp.PreLoanInfo::getCreatedAt));
                // "预借款状态(INIT,PROCESSING,LEND_FAILED,LEND_SUCCESS)")
                boolean hasPreloanOrder =
                        StringUtils.equalsAnyIgnoreCase(first.orElse(new PreLoanInfoResp.PreLoanInfo()).getStatus()
                        , "INIT", "PROCESSING");
                if (hasPreloanOrder) {
                    auditReport.setAuditFlag(false);
                    auditReport.setSkipAuditFlag(false);
                    auditReport.setAuditReason("存在预借款订单");
                } else {
                    auditReport.setAuditFlag(true);
                    auditReport.setAuditReason("无预借款订单");
                }
            } else {
                auditReport.setAuditFlag(true);
                auditReport.setAuditReason("无预借款订单");
            }
        } catch (Exception e) {
            log.warn("用户注销 - 失败 - uid: {} - 原因: {}", uid, e.getMessage(), e);
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(false);
            auditReport.setAuditReason("预借款订单检查失败");
        }

        return auditReport;
    }
}
