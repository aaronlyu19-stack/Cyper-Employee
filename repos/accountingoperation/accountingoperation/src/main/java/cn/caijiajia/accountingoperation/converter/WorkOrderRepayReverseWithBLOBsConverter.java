package cn.caijiajia.accountingoperation.converter;

import cn.caijiajia.accountingoperation.common.bo.workorder.AttachmentBo;
import cn.caijiajia.accountingoperation.common.resp.IncomeTradeResp;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseWithBLOBs;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Name: WorkOrderRepayReverseWithBLOBsConverter<br>
 * Date: 2018/5/11<br>
 * Time: 下午6:33<br>
 *
 * @author yaocheng
 */
@Component
public class WorkOrderRepayReverseWithBLOBsConverter extends AbstractIncomeTradeRespConverter<WorkOrderRepayReverseWithBLOBs> {

    @Override
    protected void processSub(WorkOrderRepayReverseWithBLOBs it, IncomeTradeResp subTrade) {
        subTrade.setTradeDate(it.getTradeDate());
        subTrade.setIncomeDate(it.getIncomeDate());
        subTrade.setTcCode(it.getTcCode());
        subTrade.setTradeType(it.getTradeType());
        subTrade.setAmount(it.getAmount());
        subTrade.setMobile(it.getMobile());
        subTrade.setCustomerNo(it.getCustomerNo());
        subTrade.setCustomerName(it.getCustomerName());
        subTrade.setStagePlanNo(it.getStagePlanNo());
        subTrade.setStageOrderNo(it.getStageOrderNo());
        subTrade.setBank(it.getBank());
        subTrade.setDeductType(it.getDeductType());
        subTrade.setIncomeSerial(it.getIncomeSerial());
        subTrade.setWorkOrderNo(it.getWorkOrderNo());
        subTrade.setWorkOrderType(it.getWorkOrderType());
        subTrade.setStatus(it.getStatus());
        subTrade.setClearingStatus(it.getClearingStatus());
        subTrade.setPayChannel(it.getPayChannel());
        subTrade.setDirection(it.getDirection());
        subTrade.setReverseReason(it.getReverseReason());
        subTrade.setReverseRemark(it.getReverseRemark());
        subTrade.setRejectReason(it.getRejectReason());
        subTrade.setOperator(it.getOperator());
        subTrade.setAuditor(it.getAuditor());
        if (StringUtils.isNotBlank(it.getAttachment())) {
            List<AttachmentBo> attachmentBos = JSON.parseObject(it.getAttachment(), new TypeReference<List<AttachmentBo>>() {
            });
            subTrade.setAttachmentBos(attachmentBos);
        }
    }

    @Override
    protected String getTcCodeFrom(WorkOrderRepayReverseWithBLOBs it) {
        return it.getTcCode();
    }

    @Override
    protected String getUniqueKeyFrom(WorkOrderRepayReverseWithBLOBs it) {
        return it.getStagePlanNo() + it.getIncomeSerial();
    }
}
