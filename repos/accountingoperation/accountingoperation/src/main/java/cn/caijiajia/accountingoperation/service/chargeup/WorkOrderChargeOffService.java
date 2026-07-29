package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.common.req.ConfirmChargeOffReq;
import cn.caijiajia.accountingoperation.common.resp.GetWorkOrderResp;
import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.accountingoperation.domain.WorkOrderChargeOff;
import cn.caijiajia.accountingoperation.domain.WorkOrderChargeOffExample;
import cn.caijiajia.accountingoperation.mapper.WorkOrderChargeOffMapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Date:2018/11/21
 * Time:下午2:40
 *
 * @author:lilongsheng
 */
@Service
public class WorkOrderChargeOffService {
    @Autowired
    private WorkOrderChargeOffMapper workOrderChargeOffMapper;

    public void getWorkOrderAmount(String workNo, GetWorkOrderResp resp) {
        WorkOrderChargeOffExample example = new WorkOrderChargeOffExample();
        example.createCriteria().andWorkNoEqualTo(workNo);
        List<WorkOrderChargeOff> workOrderChargeOffs = workOrderChargeOffMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(workOrderChargeOffs)) {
            resp.setWorkAmount((workOrderChargeOffs.get(0).getAvailableAmount()));
            resp.setAmount(workOrderChargeOffs.get(0).getWorkAmount());
        }
    }

    public void saveOrUpdateWorkOrdeChargeOff(ConfirmChargeOffReq req) {
        List<WorkOrderChargeOff> workOrderChargeOffs = getWorkOrderChargeOffByWorkNo(req);
        if (CollectionUtils.isNotEmpty(workOrderChargeOffs)) {
            WorkOrderChargeOff workOrderChargeOff = workOrderChargeOffs.get(0);
            if (workOrderChargeOff.getAvailableAmount() == 0) {
                throw new CjjClientException(ChargeUpConstants.OVER_FLOW_AMOUNT_NOT_NULL_CODE, ChargeUpConstants.OVER_FLOW_AMOUNT_NOT_NULL_MESSAGE);
            }
            updateWorkOrderChargeOff(req, workOrderChargeOff);
        } else {
            saveWorkOrderChargeOff(req);
        }
    }

    private void saveWorkOrderChargeOff(ConfirmChargeOffReq req) {
        checkWorkAmount(req.getAmount());
        WorkOrderChargeOff workOrderChargeOff = new WorkOrderChargeOff();
        workOrderChargeOff.setWorkNo(req.getWorkNo());
        workOrderChargeOff.setBankSerial(req.getBankSerial());
        workOrderChargeOff.setWorkAmount(req.getAmount());
        workOrderChargeOff.setAvailableAmount(req.getAmount() - req.getChargeOffAmount());
        workOrderChargeOff.setChargeOffAmount(req.getChargeOffAmount());
        workOrderChargeOff.setChargeOffId(ParameterThreadLocal.getUid());
        workOrderChargeOffMapper.insertSelective(workOrderChargeOff);
    }

    private void checkWorkAmount(Integer amount) {
        if (amount == null || amount == 0) {
            throw new CjjClientException(ChargeUpConstants.FIRST_GET_WORD_AMOUNT_CODE, ChargeUpConstants.FIRST_GET_WORD_AMOUNT_MESSAGE);
        }
    }

    private List<WorkOrderChargeOff> getWorkOrderChargeOffByWorkNo(ConfirmChargeOffReq req) {
        WorkOrderChargeOffExample example = new WorkOrderChargeOffExample();
        example.createCriteria().andWorkNoEqualTo(req.getWorkNo());
        return workOrderChargeOffMapper.selectByExample(example);
    }

    private void updateWorkOrderChargeOff(ConfirmChargeOffReq req, WorkOrderChargeOff workOrderChargeOff) {
        WorkOrderChargeOff updateLog = new WorkOrderChargeOff();
        updateLog.setChargeOffId(ParameterThreadLocal.getUid());
        updateLog.setChargeOffAmount(workOrderChargeOff.getChargeOffAmount() + req.getChargeOffAmount());
        updateLog.setAvailableAmount(workOrderChargeOff.getAvailableAmount() - req.getChargeOffAmount());
        StringBuilder sb = new StringBuilder();
        sb.append(workOrderChargeOff.getBankSerial()).append("::").append(req.getBankSerial());
        updateLog.setBankSerial(sb.toString());
        updateLog.setId(workOrderChargeOff.getId());
        workOrderChargeOffMapper.updateByPrimaryKeySelective(updateLog);
    }

}
