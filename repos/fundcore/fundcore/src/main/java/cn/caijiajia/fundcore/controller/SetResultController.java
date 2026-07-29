package cn.caijiajia.fundcore.controller;

import cn.caijiajia.fundcore.bo.req.StageOrderListReq;
import cn.caijiajia.fundcore.bo.setResult.SetResultReq;
import cn.caijiajia.fundcore.bo.setResult.SetResultResp;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.OrderManualHandlerService;
import cn.caijiajia.fundcore.service.SetResultService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
public class SetResultController {

    @Autowired
    private SetResultService service;

    @Resource
    private OrderManualHandlerService orderManualHandlerService;

    @Resource
    private TransLogService transLogService;

    /**
     * 获取订单借款列表
     * @return
     */
    @PostMapping(value = "/getOrderList")
    public SetResultResp getOrderList(@RequestBody StageOrderListReq req){
        return service.getOrderList(req);
    }

    /**
     * 获取借款单详情（还款记录、还款计划）
     * @param req {"bank":"hrbbcf","orderNo":"123"}
     * @return
     */
    @PostMapping(value = "/getOrderDetail")
    public SetResultResp getOrderDetail(@RequestBody StageOrderListReq req){
        return service.getOrderDetail(req.getBank(), req.getOrderNo());
    }

    /**
     * 获取还款记录详情
     * @param req {"bank":"hrbbcf","orderNo":"123"}
     * @return
     */
    @PostMapping(value = "/getTransLog")
    public SetResultResp getTransLog(@RequestBody StageOrderListReq req){
        return service.getTransLog(req);
    }

    /**
     * 放款卡单置失败
     * @author bazhandao
     * @date 2023-11-23
     * @param req
     * @return
     */
    @PostMapping(value = "/setResult")
    public SetResultResp setResult(@RequestBody SetResultReq req){
        if (req.isForce()) {
            return service.forceFixOrderFailed(req);
        }
        return service.setResult(req);
    }

    /**
     * 轻资产授信卡单置失败
     * @author bazhandao
     * @date 2023-11-23
     * @param req
     * @return
     */
    @PostMapping(value = "/setLightCreditFailed")
    public SetResultResp setLightCreditFailed(@RequestBody SetResultReq req) {
        SetResultResp resp = SetResultResp.builder().code(200).message("订单状态修改成功").build();
        if (req.getUidList() == null || req.getUidList().isEmpty()) {
            return SetResultResp.builder().code(ErrorResponse.STATUS_ILLEGAL_CODE).message(ErrorResponse.STATUS_ILLEGAL_MSG).build();
        }
        List<String> failedUids = Lists.newArrayList();
        for (String uid : req.getUidList()) {
            // 目前轻资产bank = assetId
            if (!service.fixLightCreditFailed(uid, req.getBank(), req.isForce(), req.getAssetId())) {
                failedUids.add(uid);
            }
        }
        if (failedUids.size() == req.getUidList().size()) {
            resp.setCode(ErrorResponse.ALL_ORDER_PROCESSING_FAILED_CODE);
            resp.setMessage(ErrorResponse.ALL_ORDER_PROCESSING_FAILED_MSG);
        } else if (!failedUids.isEmpty()) {
            resp.setCode(ErrorResponse.SOME_ORDER_PROCESSING_FAILED_CODE);
            resp.setMessage(ErrorResponse.SOME_ORDER_PROCESSING_FAILED_MSG);
        }
        JSONObject data = new JSONObject();
        data.put("successNum", req.getUidList().size() - failedUids.size());
        data.put("failedNum", failedUids.size());
        data.put("failedUids", failedUids);
        resp.setData(data);
        return resp;
    }

    /**
     * 手动设置还款失败
     * @author bazhandao
     * @date 2023-06-26
     * @param req
     */
    @PostMapping(value = "/setRepayResultFailed")
    public SetResultResp setRepayResultFailed(@RequestBody SetResultReq req) {
        log.info("手动设置还款结果为失败,req={}", JSONObject.toJSONString(req));
        if (req.isForce()) {
            return service.forceFixRepayOrderFailed(req);
        }
        SetResultResp resp = SetResultResp.builder().code(200).message("订单状态修改成功").build();
        List<String> failedBizSerial = new ArrayList<>();
        try {
            if (StringUtils.isBlank(req.getMessage())) {
                req.setMessage("手动置失败(" + req.getOperator() + ")");
            }
            DbKeyThreadlocalStore.setBankThreadLocal(req.getBank());
            for (String bizSerial : req.getBizSerialList()) {
                TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
                if (transLog == null || !TransResultStatus.UNKNOWN.name().equals(transLog.getResult())) {
                    failedBizSerial.add(bizSerial);
                    log.warn("手动还款置失败出错,transLog不存在或不是UNKNOWN状态,bank={},bizSerial={},transType={},operator={},message={}", req.getBank(), bizSerial, transLog == null ? transLog : transLog.getTransType(), req.getOperator(), req.getMessage());
                    continue;
                }
                log.info("手动还款置失败执行,bank={},bizSerial={},transType={},operator={},message={}", req.getBank(), bizSerial, transLog.getTransType(), req.getOperator(), req.getMessage());
                orderManualHandlerService.setRepayResultFailed(bizSerial, req.getMessage());
            }
        } catch (Exception e) {
            log.error("手动设置还款失败异常,req={}", JSONObject.toJSONString(req), e);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
        if (failedBizSerial.size() == req.getBizSerialList().size()) {
            resp.setCode(ErrorResponse.ALL_ORDER_PROCESSING_FAILED_CODE);
            resp.setMessage(ErrorResponse.ALL_ORDER_PROCESSING_FAILED_MSG);
        } else if (!failedBizSerial.isEmpty()) {
            resp.setCode(ErrorResponse.SOME_ORDER_PROCESSING_FAILED_CODE);
            resp.setMessage(ErrorResponse.SOME_ORDER_PROCESSING_FAILED_MSG);
        }
        JSONObject data = new JSONObject();
        data.put("successNum", req.getBizSerialList().size() - failedBizSerial.size());
        data.put("failedNum", failedBizSerial.size());
        data.put("failedBizSerial", failedBizSerial);
        resp.setData(data);
        return resp;
    }

}
