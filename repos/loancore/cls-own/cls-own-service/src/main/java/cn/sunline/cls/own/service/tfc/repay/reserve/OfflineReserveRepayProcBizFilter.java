package cn.sunline.cls.own.service.tfc.repay.reserve;

import cn.caijiajia.sequence.client.SequenceClient;
import cn.sunline.cls.base.facility.repay.reserve.OfflineReserveRepayManager;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.OfflineRepayReserveDetail;
import cn.sunline.cls.infrastructure.shared.model.OfflineRepayReserveInfo;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 线下预约还款
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
public class OfflineReserveRepayProcBizFilter extends AbstractProcessFilter<ClsTxnContext<OfflineReserveRepayReq, OfflineReserveRepayResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 预约号前缀
     */
    private static String RESERVE_NO_PREFIX = "HKYY";
    /**
     * 序列号名称
     */
    private static String RESERVE_NO_SEQ_NAME = "OFFLINE_RESERVE_NO";
    /**
     * 序列号值
     */
    private static String RESERVE_NO_SEQ_VALUE = "value";

    @Autowired
    private OfflineReserveRepayManager offlineReserveRepayManager;
    @Autowired
    private SequenceClient sequenceClient;

    @Override
    public ExecuteStatus process(ClsTxnContext<OfflineReserveRepayReq, OfflineReserveRepayResp> context) {
        OfflineReserveRepayReq req = context.getReqInfo();

        OfflineRepayReserveInfo offlineRepayReserveInfo = context.getOfflineRepayReserveInfo();
        try {
            if (offlineRepayReserveInfo != null) {
                // 更新预约状态
                offlineReserveRepayManager.updateReverseInfo(offlineRepayReserveInfo, req);
                context.getRespInfo().setReserveNo(req.getReserveNo());
            } else {
                // 新增预约信息
                String reserveNo = geneReserveNo();
                OfflineRepayReserveInfo reserveInfo = buildReserveInfo(reserveNo, req);
                List<OfflineRepayReserveDetail> reserveDetails = buildReserveDetail(req.getUid(), reserveNo, req.getReserveTerms());
                offlineReserveRepayManager.saveReverseInfo(reserveInfo, reserveDetails);
                context.getRespInfo().setReserveNo(reserveNo);
            }
        } catch (Exception e) {
            logger.warn("OfflineReserveRepayProcBizFilter occur Exception", e);
            throw e;
        }

        return ExecuteStatus.CONTINUE;
    }

    /**
     * 构建预约明细信息
     *
     *
     * @param uid
     * @param reserveNo
     * @param reserveTerms
     * @return
     */
    private List<OfflineRepayReserveDetail> buildReserveDetail(String uid, String reserveNo, List<OfflineReserveRepayReq.ReserveTerm> reserveTerms) {
        List<OfflineRepayReserveDetail> repayReserveDetails = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(reserveTerms)) {
            reserveTerms.forEach(reserveTerm -> {
                OfflineRepayReserveDetail offlineRepayReserveDetail = new OfflineRepayReserveDetail();
                offlineRepayReserveDetail.setUid(uid);
                offlineRepayReserveDetail.setReserveNo(reserveNo);
                offlineRepayReserveDetail.setBillNo(reserveTerm.getOrderNo());
                offlineRepayReserveDetail.setTermId(reserveTerm.getStagePlanNo());
                offlineRepayReserveDetail.setTermNo(reserveTerm.getStageNo());
                offlineRepayReserveDetail.setAmount(reserveTerm.getAmount());
                offlineRepayReserveDetail.setRepayAmount(reserveTerm.getRepayAmount());
                offlineRepayReserveDetail.setRepayDate(reserveTerm.getRepayDate());
                offlineRepayReserveDetail.setExtend(reserveTerm.getExtend());
                offlineRepayReserveDetail.setStmtNo(reserveTerm.getStmtNo());
                repayReserveDetails.add(offlineRepayReserveDetail);
            });
        }
        return repayReserveDetails;
    }

    /**
     * 构建预约信息
     *
     * @param reserveNo
     * @param req
     * @return
     */
    private OfflineRepayReserveInfo buildReserveInfo(String reserveNo, OfflineReserveRepayReq req) {
        OfflineRepayReserveInfo offlineRepayReserveInfo = new OfflineRepayReserveInfo();
        offlineRepayReserveInfo.setUid(req.getUid());
        offlineRepayReserveInfo.setName(req.getName());
        offlineRepayReserveInfo.setMobile(req.getMobile());
        offlineRepayReserveInfo.setReserveNo(reserveNo);
        offlineRepayReserveInfo.setReserveChannel(req.getReserveChannel());
        offlineRepayReserveInfo.setReserveDate(req.getReserveDate());
        offlineRepayReserveInfo.setReserveStatus(req.getReserveStatus());
        offlineRepayReserveInfo.setAmount(req.getAmount());
        offlineRepayReserveInfo.setRepayAmount(req.getRepayAmount());
        offlineRepayReserveInfo.setIsAccountAdjust(req.getIsAccountAdjust());
        offlineRepayReserveInfo.setAccountAdjustType(req.getAccountAdjustType());
        offlineRepayReserveInfo.setAccountAdjustAmount(req.getAccountAdjustAmount());
        offlineRepayReserveInfo.setAccountAdjustReason(req.getAccountAdjustReason());
        offlineRepayReserveInfo.setAdjustGroup(req.getAdjustGroup());
        offlineRepayReserveInfo.setRemark(req.getRemark());
        offlineRepayReserveInfo.setExtend(req.getExtend());
        offlineRepayReserveInfo.setCreatedId(req.getCreatedId());
        offlineRepayReserveInfo.setOperator(req.getOperator());
        offlineRepayReserveInfo.setErrorCode(req.getErrorCode());
        offlineRepayReserveInfo.setErrorMsg(req.getErrorMsg());
        offlineRepayReserveInfo.setErrorMsg(req.getErrorMsg());
        offlineRepayReserveInfo.setParRepaymentFlag(req.getParRepaymentFlag());
        offlineRepayReserveInfo.setSuperiorReserveNo(req.getSuperiorReserveNo());
        offlineRepayReserveInfo.setSubmitAmount(req.getSubmitAmount());
        offlineRepayReserveInfo.setTradeType(req.getTradeType());
        return offlineRepayReserveInfo;
    }

    /**
     * 构建预约号
     *
     * @return
     */
    private String geneReserveNo() {
        String date = DateUtils.format(new Date(), DateUtils.YYYYMMDD);
        String sequenceNo = getSequenceNo();
        if (StringUtils.isBlank(sequenceNo)) {
            sequenceNo = String.valueOf((int) ((Math.random() * 9 + 1) * 10000));
        }
        return RESERVE_NO_PREFIX + date + sequenceNo;
    }

    /**
     * 从序列号服务获取序列号,并补齐到五位数字
     *
     * @return
     */
    private String getSequenceNo() {
        try {
            Map<String, Object> batchSeqNumMap = sequenceClient.getBatchSeqNum(RESERVE_NO_SEQ_NAME);
            if (batchSeqNumMap != null && batchSeqNumMap.containsKey(RESERVE_NO_SEQ_VALUE)) {
                long value = (long) batchSeqNumMap.get(RESERVE_NO_SEQ_VALUE);
                return String.format("%05d", value);
            }
        } catch (Exception e) {
            logger.warn("getSequenceNo error by seqName {}", RESERVE_NO_SEQ_NAME);
        }
        return null;
    }

}
