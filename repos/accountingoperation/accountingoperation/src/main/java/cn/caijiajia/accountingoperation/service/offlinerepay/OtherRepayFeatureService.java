package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.bo.OtherRepayFeatureConfig;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineProcessExt;
import cn.caijiajia.accountingoperation.bo.offlinerepay.SelectedBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.OfflineOtherRepayFeature;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.mapper.OfflineOtherRepayFeatureMapper;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * desc: 线下还款他人代还相关特征处理
 * 【处理线下还款他人特征迁移相关事项，后续场景勿用】
 *
 * @author 1+7
 * @date 2024/9/12 10:44 AM
 */
@Slf4j
@Service
public class OtherRepayFeatureService {

    @Autowired
    private Configs configs;

    @Autowired
    private OfflineOtherRepayFeatureMapper offlineOtherRepayFeatureMapper;

    /**
     * 保存线下还款他人代还特征信息
     * @param repayReserveProcess 线下还款他人代还特征信息
     */
    public void saveOtherRepayFeature(OfflineRepayReserveProcess repayReserveProcess) {
        OtherRepayFeatureConfig featureConfig = ObjectUtils.defaultIfNull(configs.getReserveRepayControlConfig().getOtherRepayFeatureConfig(),new OtherRepayFeatureConfig());
        OfflineOtherRepayFeature repayFeature = transferOfflineSelfData(repayReserveProcess,featureConfig);
        if (repayFeature != null) {
            offlineOtherRepayFeatureMapper.insertSelective(repayFeature);
        }
    }

    /**
     * 转换线下还款他人代还特征信息
     * @param reserveProcess 预约信息
     * @param featureConfig 特征
     * @return OfflineOtherRepayFeature
     */
    public static OfflineOtherRepayFeature transferOfflineSelfData(OfflineRepayReserveProcess reserveProcess, OtherRepayFeatureConfig featureConfig) {
        String uid = reserveProcess.getUid();
        String reserveNo = reserveProcess.getReserveNo();
        String reserveStatus = reserveProcess.getReserveStatus();
        String matchBankSerialInfo = reserveProcess.getMatchBankSerialInfo();
        String extend = reserveProcess.getExtend();
        if (!ReserveStatusEnum.SUCCESS.name().equals(reserveStatus) || StringUtils.isBlank(matchBankSerialInfo) || StringUtils.isBlank(extend)) {
            return null;
        }
        DateTime now = DateTime.now();
        List<OfflineProcessExt.RepayOrderInfo> settleOrderInfos = filterOrders(featureConfig.getOrderLendDate(), featureConfig.getOrderSettleDate(), extend, now);
        if (CollectionUtils.isEmpty(settleOrderInfos)) {
            return null;
        }
        List<SelectedBo> otherRepayFlows = filterOverFlowInfos(featureConfig.getTransDays(), matchBankSerialInfo, now);

        if (CollectionUtils.isEmpty(otherRepayFlows)) {
            return null;
        }
        SelectedBo overFlowInfo = otherRepayFlows.get(otherRepayFlows.size() - 1);
        OfflineOtherRepayFeature offlineSelfData = new OfflineOtherRepayFeature();
        offlineSelfData.setUid(uid);
        offlineSelfData.setReserveNo(reserveNo);
        offlineSelfData.setIncomeTime(new Date());// process表中entry_time字段在通知loancore节点中才会更新，此处直接取当前时间
        offlineSelfData.setLastOrderNo(settleOrderInfos.get(settleOrderInfos.size() - 1).getOrderNo());
        offlineSelfData.setLastBankSerial(overFlowInfo.getBankSerial());
        offlineSelfData.setLastPaymentAccount(overFlowInfo.getPaymentNo());
        offlineSelfData.setLastPaymentName(overFlowInfo.getPaymentName());
        offlineSelfData.setLastTransDate(overFlowInfo.getTransDate());
        offlineSelfData.setOrderRepayCount(settleOrderInfos.size());
        log.info("他人代还数据结果：{}", JSONObject.toJSONString(offlineSelfData));
        return offlineSelfData;
    }

    private static List<OfflineProcessExt.RepayOrderInfo> filterOrders(Integer orderLendDate, Integer orderSettleDate, String extend, DateTime now) {
        OfflineProcessExt repayOrderInfo = JSONObject.parseObject(extend, OfflineProcessExt.class);
        if (CollectionUtils.isEmpty(repayOrderInfo.getRepayOrderLists())) {
            return null;
        }
        return repayOrderInfo.getRepayOrderLists().stream()
                .filter(e -> "S".equals(e.getLoanStatus()) && e.getPaidOutDate() != null && e.getWithDrowDate() != null)// 订单结清
                .filter(e -> Days.daysBetween(new DateTime(e.getWithDrowDate()), now).getDays() <= orderLendDate)// 借款时间判断
                .filter(e -> Days.daysBetween(new DateTime(e.getPaidOutDate()), now).getDays() <= orderSettleDate)// 结清时间判断
                .sorted(Comparator.comparing(OfflineProcessExt.RepayOrderInfo::getWithDrowDate))
                .collect(Collectors.toList());
    }

    private static List<SelectedBo> filterOverFlowInfos(Integer transDays, String matchBankSerialInfo, DateTime now) {
        List<SelectedBo> overFlowInfoList = JSONObject.parseArray(matchBankSerialInfo, SelectedBo.class);
        return overFlowInfoList.stream()
                .filter(overFlowInfo -> overFlowInfo.getSelfPay() != null && !overFlowInfo.getSelfPay())// 是否他人代还
                .filter(e -> Days.daysBetween(new DateTime(e.getTransDate()), now).getDays() <= transDays)// 转账日期判断
                .sorted(Comparator.comparing(SelectedBo::getTransDate))
                .collect(Collectors.toList());
    }
}
