package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveDetailReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayPageQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveDetailResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayPageQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveInfoService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.OfflineReserveRepayClient;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <pre>
 * loancore相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/29
 */
@Slf4j
@Service
public class OfflineReserveRepayClientProxy {

    @Autowired
    private OfflineReserveRepayClient offlineReserveRepayClient;
    @Autowired
    private OfflineRepayReserveInfoService repayReserveInfoService;

    /**
     * 保存或更新预约信息
     *
     * @param offlineReserveRepayReq
     * @return
     */
    public OfflineReserveRepayResp saveOfflineRepayReserveInfo(OfflineReserveRepayReq offlineReserveRepayReq, String invokeFlag) {
        try {
            log.info("reserve-saveOfflineRepayReserveInfo->invokeFlag:{},uid:{},reserveNo:{}", invokeFlag, offlineReserveRepayReq.getUid(), offlineReserveRepayReq.getReserveNo());
            return repayReserveInfoService.invokeSave(offlineReserveRepayReq, invokeFlag);
            //return offlineReserveRepayClient.offlineReserveRepay(offlineReserveRepayReq);
        } catch (Exception e) {
            log.warn("call loancore error", e);
            throw e;
        }
    }

    /**
     * 保存或更新预约信息
     * @param uid
     * @param reserveNo
     * @param currentReserveStatus
     * @param reserveStatus
     * @param errMsg
     * @return
     */
    /*public OfflineReserveRepayResp saveOfflineRepayReserveInfo(String uid, String reserveNo, String currentReserveStatus, String reserveStatus, String errMsg) {
        try {
            OfflineReserveRepayReq offlineReserveRepayReq = new OfflineReserveRepayReq();
            offlineReserveRepayReq.setUid(uid);
            offlineReserveRepayReq.setReserveNo(reserveNo);
            offlineReserveRepayReq.setCurrentReserveStatus(currentReserveStatus);
            offlineReserveRepayReq.setReserveStatus(reserveStatus);
            if (StringUtils.isNotBlank(errMsg)){
                offlineReserveRepayReq.setErrorMsg(errMsg);
            }
            return offlineReserveRepayClient.offlineReserveRepay(offlineReserveRepayReq);
        } catch (Exception e) {
            log.warn("call loancore error", e);
            throw e;
        }
    }*/

    /**
     * 查询预约信息
     *
     * @param repayPageQueryReq
     * @return
     */
    public OfflineReserveRepayQueryResp queryOfflineRepayReserveInfo(OfflineReserveRepayQueryReq repayPageQueryReq) {
        try {
            return repayReserveInfoService.grayQuery(repayPageQueryReq);
            //return offlineReserveRepayClient.queryOfflineRepayReserveInfo(repayPageQueryReq);
        } catch (Exception e) {
            log.warn("call loancore error", e);
            throw e;
        }
    }

    /**
     * 分页查询预约信息
     *
     * @param repayPageQueryReq
     * @return
     */
    public OfflineReserveRepayPageQueryResp reserveRepayPageQuery(OfflineReserveRepayPageQueryReq repayPageQueryReq) {
        try {
            return repayReserveInfoService.grayPageQuery(repayPageQueryReq);
            //return offlineReserveRepayClient.queryPageOfflineRepayReserveInfo(repayPageQueryReq);
        } catch (Exception e) {
            log.warn("call loancore error", e);
            throw e;
        }
    }

    /**
     * 获取核心预约信息
     *
     * @param reserveNo
     * @return
     */
    public OfflineReserveRepayQueryResp.ReserveRepayDetail queryOfflineRepayReserveInfo(String reserveNo) {
        // 获取预约信息
        OfflineReserveRepayQueryReq req = new OfflineReserveRepayQueryReq();
        req.setReserveNo(reserveNo);
        OfflineReserveRepayQueryResp resp = queryOfflineRepayReserveInfo(req);
        if (Objects.nonNull(resp) && CollectionUtils.isNotEmpty(resp.getDetails())) {
            return resp.getDetails().get(0);
        }
        return null;
    }

    /**
     * 获取核心预约信息
     *
     * @param reserveNo
     * @return
     */
/*    public OfflineReserveRepayQueryResp.ReserveRepayDetail getOfflineRepayReserveInfo(String reserveNo) {
        OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail = queryOfflineRepayReserveInfo(reserveNo);
        Checker.checkAndThrowException(Objects.isNull(reserveRepayDetail), "未找到预约单信息");
        return reserveRepayDetail;
    }*/


    /**
     * 更新核心分期明细金额
     */
    public void updateReserveDetailRepayAmount(OfflineReserveDetailReq offlineReserveDetailReq, String uid) {
        OfflineReserveDetailResp resp = repayReserveInfoService.innerGrayUpdate(offlineReserveDetailReq, uid);
        //OfflineReserveDetailResp offlineReserveDetailResp = offlineReserveRepayClient.updateReserveDetail(offlineReserveDetailReq);
        if (Objects.isNull(resp) || !RespCode.isSuccess(resp.getRespCode())) {
            log.warn("更新核心明细失败 = {}", JSON.toJSONString(resp));
            throw new CjjClientException(9999, "更新核心明细失败");
        }
    }


}
