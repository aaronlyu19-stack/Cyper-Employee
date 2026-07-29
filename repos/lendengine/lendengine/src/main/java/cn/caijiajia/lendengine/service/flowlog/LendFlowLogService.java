package cn.caijiajia.lendengine.service.flowlog;

import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.domain.TLendFlowLog;
import cn.caijiajia.lendengine.domain.TLendFlowLogExample;
import cn.caijiajia.lendengine.mapper.TLendFlowLogMapper;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class LendFlowLogService {

    @Resource
    private TLendFlowLogMapper lendFlowLogMapper;

    /**
     * 插入t_lend_flow_log，落表借款全流程时间节点,异步入表
     *
     * @param json
     */
    @Async
    public void insertLendFlowLog(String step, JSONObject json) {
        if (MonitorStepEnum.USER_LEND_DATA.toString().equals(step) || MonitorStepEnum.LEND_SCHEME.toString().equals(step) || MonitorStepEnum.USER_CARDS.toString().equals(step)
                || MonitorStepEnum.LEND_SUBMIT.toString().equals(step) || MonitorStepEnum.SEND_VCODE.toString().equals(step) || MonitorStepEnum.ORDER_RESULT.toString().equals(step)) {
            return;
        }

        Integer lendAmount = json.getInteger("lendAmount") == null ?
                (json.getInteger("principal") == null ? json.getInteger("amount") : 0) : json.getInteger("lendAmount");

        String uid = json.getString("uid");
        String parentBizSerial = json.getString("parentBizSerial");
        String orderNo = StringUtils.isEmpty(json.getString("orderNo")) ? json.getString("stageOrderNo") : json.getString("orderNo");
        String bizSerial = StringUtils.isEmpty(json.getString("bizSerial")) ?
                (parentBizSerial == null ? uid : parentBizSerial) : json.getString("bizSerial");

        List<TLendFlowLog> flowLogList = getTLendFlowLog(step, json, parentBizSerial, bizSerial, orderNo);

        if (CollectionUtils.isNotEmpty(flowLogList)) {
            updateFlowLog(flowLogList);
        } else {
            insertFlowLog(parentBizSerial, bizSerial, orderNo, step, json, lendAmount);
        }

    }


    private List<TLendFlowLog> getTLendFlowLog(String step, JSONObject json, String parentBizSerial, String bizSerial, String orderNo) {
        TLendFlowLogExample example = new TLendFlowLogExample();
        TLendFlowLogExample.Criteria criteria = example.createCriteria();
        criteria.andUidEqualTo(json.getString("uid")).andBizSerialEqualTo(bizSerial).andActionEqualTo(step).andAssetBankEqualTo(json.getString("assetBank"));
        if (StringUtils.isNotEmpty(parentBizSerial)) {
            criteria.andParentBizSerialEqualTo(parentBizSerial);
        }
        if (StringUtils.isNotEmpty(orderNo)) {
            criteria.andOrderNoEqualTo(orderNo);
        }

        return lendFlowLogMapper.selectByExample(example);
    }

    private void insertFlowLog(String parentBizSerial, String bizSerial, String orderNo, String step, JSONObject json, Integer lendAmount) {
        TLendFlowLog lendFlowLog = new TLendFlowLog();
        lendFlowLog.setUid(json.getString("uid"));
        lendFlowLog.setBizSerial(bizSerial);
        lendFlowLog.setParentBizSerial(parentBizSerial);
        lendFlowLog.setOrderNo(orderNo);
        lendFlowLog.setAction(step);
        lendFlowLog.setAssetBank(json.getString("assetBank"));
        lendFlowLog.setAssetId(json.getString("assetProductId"));
        lendFlowLog.setLendAmount(lendAmount);
        lendFlowLog.setStage(json.getInteger("stage") != null ? json.getInteger("stage").byteValue() : 0);
        lendFlowLogMapper.insertSelective(lendFlowLog);
    }

    private void updateFlowLog(List<TLendFlowLog> flowLogs) {
        TLendFlowLogExample example = new TLendFlowLogExample();
        TLendFlowLogExample.Criteria criteria = example.createCriteria();
        criteria.andUidEqualTo(flowLogs.get(0).getUid());
        if (StringUtils.isNotEmpty(flowLogs.get(0).getBizSerial())) {
            criteria.andBizSerialEqualTo(flowLogs.get(0).getBizSerial());
        }
        if (StringUtils.isNotEmpty(flowLogs.get(0).getParentBizSerial())) {
            criteria.andParentBizSerialEqualTo(flowLogs.get(0).getParentBizSerial());
        }
        if (StringUtils.isNotEmpty(flowLogs.get(0).getOrderNo())) {
            criteria.andOrderNoEqualTo(flowLogs.get(0).getOrderNo());
        }
        criteria.andAssetBankEqualTo(flowLogs.get(0).getAssetBank()).andActionEqualTo(flowLogs.get(0).getAction());
        TLendFlowLog lendFlowLog = new TLendFlowLog();
        lendFlowLog.setUpdatedAt(new Date());
        lendFlowLogMapper.updateByExampleSelective(lendFlowLog, example);
    }
}
