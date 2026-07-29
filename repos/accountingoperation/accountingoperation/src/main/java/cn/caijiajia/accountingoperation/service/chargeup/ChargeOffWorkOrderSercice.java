package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.ConfirmChargeOffReq;
import cn.caijiajia.accountingoperation.domain.ChargeOffWorkOrder;
import cn.caijiajia.accountingoperation.domain.ChargeOffWorkOrderExample;
import cn.caijiajia.accountingoperation.domain.TChargeOffDetail;
import cn.caijiajia.accountingoperation.domain.TChargeOffDetailExample;
import cn.caijiajia.accountingoperation.mapper.ChargeOffWorkOrderMapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 销账工单处理
 * create date: 2021/2/23
 * @author yuzhimin
 */
@Slf4j
@Service
public class ChargeOffWorkOrderSercice {

    @Autowired
    ChargeOffWorkOrderMapper chargeOffWorkOrderMapper;

    /**
     * 销账工单发起初始化
     * @param req
     */
    public void initChargeOffWorkOrder(ConfirmChargeOffReq req) {
        ChargeOffWorkOrder chargeOffWorkOrder = new ChargeOffWorkOrder();
        chargeOffWorkOrder.setBankSerial(req.getBankSerial());
        chargeOffWorkOrder.setWorkNo(req.getWorkNo());
        chargeOffWorkOrder.setChargeOffType(req.getChargeOffType());
        chargeOffWorkOrder.setStatus(WorkOrderStatusEnum.APPROVING.name());
        chargeOffWorkOrder.setAmount(req.getChargeOffAmount());
        chargeOffWorkOrder.setOperator(ParameterThreadLocal.getName());
        chargeOffWorkOrder.setRemark(req.getRemark());
        chargeOffWorkOrder.setCreatedAt(new Date());
        chargeOffWorkOrder.setCreatedBy(ParameterThreadLocal.getName());
        chargeOffWorkOrder.setUpdatedAt(new Date());
        chargeOffWorkOrder.setUpdatedBy(ParameterThreadLocal.getName());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("attachmentNos", req.getAttachmentNos());
        chargeOffWorkOrder.setExtend(JSON.toJSONString(jsonObject));
        chargeOffWorkOrderMapper.insertSelective(chargeOffWorkOrder);
    }

    /**
     * 根据工单号获取工单数据
     * @param workOrderNo
     * @return
     */
    public List<ChargeOffWorkOrder> getChargeOffWorkOrderListByWorkOrderNo(String workOrderNo) {
        ChargeOffWorkOrderExample example = new ChargeOffWorkOrderExample();
        example.createCriteria().andWorkNoEqualTo(workOrderNo);
        return chargeOffWorkOrderMapper.selectByExample(example);
    }
}
