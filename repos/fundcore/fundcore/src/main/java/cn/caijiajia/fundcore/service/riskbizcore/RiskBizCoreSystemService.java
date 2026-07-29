package cn.caijiajia.fundcore.service.riskbizcore;

import cn.caijiajia.fundcore.bo.riskbizcore.RiskLoanAuditResp;
import cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum;
import cn.caijiajia.fundcore.feign.riskbizcore.FundRiskBizCoreFeignClient;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.riskbizcore.common.resp.LimitChangeRecordResp;
import cn.caijiajia.riskbizcore.common.resp.RiskAuditStatusResp;
import cn.caijiajia.riskbizcore.feignclient.LimitBizcoreFeignClinet;
import cn.caijiajia.riskbizcore.feignclient.RiskbizcoreFeignClient;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * riskbizcore系统，调用服务类
 *
 * @author 黄士民
 * @date 2024/10/14 20:35
 */
@Service
public class RiskBizCoreSystemService {

    @Autowired
    private RiskbizcoreFeignClient riskbizcoreFeignClient;

    @Autowired
    private LimitBizcoreFeignClinet limitBizcoreFeignClinet;

    @Autowired
    private FundRiskBizCoreFeignClient fundRiskBizCoreFeignClient;

    /**
     * 调用风险系统获取还呗贷中重资产风控审核状态
     * <p>
     * 当lawId为订单号时，也可获取订单的基本信息
     *
     * @param uid   用户uid
     * @param lawId 案件号
     * @return 风险审核结果
     */
    public RiskAuditStatusResp getHbCreditAuditStatus(String uid, String lawId) {
        RiskAuditStatusResp hbRiskAuditStatus = riskbizcoreFeignClient.getHbRiskAuditStatus(uid, lawId);
        if (hbRiskAuditStatus == null || StringUtils.isBlank(hbRiskAuditStatus.getHeavyStatus())) {
            LogMonitorUtil.monitor(LogMonitorEnum.FOCUS_LOAN_XD_LOAN_FRONT, uid, lawId);
        }

        return hbRiskAuditStatus;
    }

    /**
     * 查询风控贷中审核结果，包含了订单的基本信息
     *
     * @param orderNo
     * @return
     */
    public RiskLoanAuditResp getLoanAuditResult(String orderNo) {
        return fundRiskBizCoreFeignClient.queryLoanParam(orderNo);
    }

    /**
     * 查询调额的基本参数，主要需要产品类型，用于判断是否已授信
     *
     * @param uid
     * @param bizSerial
     * @return
     */
    public List<LimitChangeRecordResp> getAdjustmentLimitRecordByBizSerialNo(String uid, String bizSerial) {
        return limitBizcoreFeignClinet.getAdjustmentLimitRecordByBizSerialNo(uid, bizSerial);
    }

    /**
     * 查询调额的产品类型
     *
     * @param uid
     * @param bizSerial
     * @return
     */
    public List<String> queryAdjustLimitBusinessType(String uid, String bizSerial) {
        List<LimitChangeRecordResp> adjustmentLimitRecordByBizSerialNo = getAdjustmentLimitRecordByBizSerialNo(uid, bizSerial);
        if (CollectionUtils.isNotEmpty(adjustmentLimitRecordByBizSerialNo)) {
            return adjustmentLimitRecordByBizSerialNo.stream().map(LimitChangeRecordResp::getBusinessType).collect(Collectors.toList());
        }
        return null;
    }
}
