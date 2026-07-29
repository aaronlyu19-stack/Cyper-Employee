package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 影像资料获取及上传
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 12:32
 * @Version 1.0
 **/
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.IMAGEFILE)
public class ImageFileGenAndTransferService extends FileGenAndTransferFlowService {
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        List<StageOrder> orders;
        if (eSignConfigs.getEsignOrderbyHbStatus().contains(bank)) {
            orders = stageOrderService.getOrdersByBizDate(new DateTime(execDt).withTimeAtStartOfDay().toDate());
        } else {
            orders = stageOrderService.getOrdersByHbStatusAndBizDate(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                    StageOrderStatus.PAY_OFF.toString()), new DateTime(execDt).withTimeAtStartOfDay().toDate());
        }

        if (eSignConfigs.getEsignOrderbyHbStatus().contains(bank)) {
            List<StageOrder> newOrders = orders.stream().filter(stageOrder -> stageOrderByinsideReject(stageOrder.getBizSerial())).collect(toList());
            return newOrders.stream().map(StageOrder::getStageOrderNo).collect(toList());

        }
        return orders.stream().map(StageOrder::getStageOrderNo).collect(toList());
    }

    /***
     * 排除自身原因导致没有发起申请的订单
     * @param bizSerial
     * @return
     */
    public boolean stageOrderByinsideReject(String bizSerial) {
        TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
        if (transLog != null) {
            String respCode = transLog.getRespCode();
            //内部原因(影像缺失)导致没有发起申请
            if (String.valueOf(ErrorResponse.FILE_GET_ERR_CODE).equals(respCode)) {
                return false;
            }
        }
        BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(bizSerial,
                BizFlowStatus.SUCCESS);
        LendTransBo lendTrans = JSONObject.parseObject(JSONObject.parseObject(bfFlowInfo.getRequestParam()).getString("value"), LendTransBo.class);
        if (lendTrans.getInsideReject()) {
            return false;
        }
        return true;
    }
}
