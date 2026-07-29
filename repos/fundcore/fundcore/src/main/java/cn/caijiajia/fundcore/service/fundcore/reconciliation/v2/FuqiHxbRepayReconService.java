package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class FuqiHxbRepayReconService extends RepayReconService {
    @Override
    protected TransLogExample getTransLogExample(JSONObject object, StageOrder stageOrder) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andSerialNoEqualTo(object.getString(ReconConstants.TRANS_ID));
        return transLogExample;
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
//        try {
//            TransLogExample transLogExample = new TransLogExample();
//            TransLogExample.Criteria criteria = transLogExample.createCriteria();
//            criteria.andResultEqualTo(TransResultStatus.SUCCESS.toString())
//                    .andReconStateEqualTo(ReconResultStatus.UNRECON.toString())
//                    .andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
//                    .andTransTypeEqualTo(TransType.REPAY.toString())
//                    .andCreatedAtBetween(orderDate, this.convertTime(orderDate, "end"));
//            List<TransLog> transLogList = this.transLogMapper.selectByExample(transLogExample);
//            if (!CollectionUtils.isEmpty(transLogList)) {
//                Set<String> set = Sets.newHashSet();
//                Iterator var10 = transLogList.iterator();
//                while (var10.hasNext()) {
//                    TransLog transLog = (TransLog) var10.next();
//                    set.add(transLog.getTransSerial());
//
//                    reconCounts.getHbRepayCount().getAndIncrement();
//                    reconCounts.getHbRepayAmt().getAndAdd(transLog.getAmount());
//                    reconCounts.getBankRepaySingleOutCount().getAndIncrement();
//                    Map<String, Object> map = Maps.newHashMap();
//                    map.put(ReconConstants.TRANS_LOG_LIST, transLog);
//                    map.put(ReconConstants.RECON_TYPE, ReconType.REPAY.toString());
//                    map.put(ReconConstants.RECON_STATUS, ReconResultStatus.UNRECON.toString());
//                    map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.BANK_SINGLE_OUT);
//                    this.saveDif2DB(map, orderDate);
//                }
//            }
//        } catch (Exception ex) {
//            log.warn("福琪华夏对账异常", ex);
//        }
    }

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        TransLogExample transLogExample = getTransLogExample(object, null);
        List<TransLog> transLogs = this.transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isEmpty(transLogs) && TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
            reconCounts.getBankRepayCount().getAndIncrement();
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.HB_SINGLE_OUT.toString());
            reconCounts.getHbRepaySingleOutCount().getAndIncrement();
            reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger(ReconConstants.TRANS_AMT));
            return true;
        } else if (CollectionUtils.isEmpty(transLogs)) {
            return true;
        } else {
            TransLog transLog = transLogs.get(0);
            if (transLogs.size() > 1) {
                log.info("订单号{}trans_Log存在多条记录", JSONObject.toJSONString(object));
                return true;
            }
            map.put(ReconConstants.TRANS_LOG_LIST, transLog);
            reconCounts.getHbRepayCount().getAndIncrement();
            if (transLog.getAmount() != null) {
                if (!this.isSingleRepay(transLog) && TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
                    reconCounts.getHbRepayAmt().getAndAdd((long) object.getInteger(ReconConstants.TRANS_AMT));
                } else {
                    reconCounts.getHbRepayAmt().getAndAdd((long) transLog.getAmount());
                }
            }
            if (TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
                reconCounts.getBankRepayCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger(ReconConstants.TRANS_AMT));
                this.saveActualAmount(transLog, object.getInteger(ReconConstants.TRANS_AMT), getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
            }

            return false;
        }
    }

    @Override
    protected Date getRepaidTime(String dateStr) {
        try {
            return (DateUtils.stringToDate(dateStr, DateStyle.YYYYMMDD));
        } catch (Exception var2) {
            return null;
        }
    }
}
