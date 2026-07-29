package cn.caijiajia.hbloandeal.service.translog;

import cn.caijiajia.loanproduct.common.Req.TransLogExtendReq;
import cn.caijiajia.loanproduct.common.Req.TransLogReq;
import cn.caijiajia.loanproduct.common.Resp.TransLogLendExtendResp;
import cn.caijiajia.loanproduct.common.Resp.TransLogResp;
import cn.caijiajia.loanproduct.common.constant.TransType;
import cn.caijiajia.loanproduct.domain.TransLog;
import cn.caijiajia.loanproduct.domain.TransLogExample;
import cn.caijiajia.loanproduct.domain.TransLogExtend;
import cn.caijiajia.loanproduct.domain.TransLogExtendExample;
import cn.caijiajia.loanproduct.mapper.TransLogExtendMapper;
import cn.caijiajia.loanproduct.mapper.TransLogMapper;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Created by Terry on 2019/11/9.
 */
@Service
public class TransLogCoreService {

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private TransLogExtendMapper transLogExtendMapper;

    public TransLog getTransLog(TransLogReq transLogReq) {
        if (StringUtils.isEmpty(transLogReq.getOrderNo()) && StringUtils.isEmpty(transLogReq.getTransLogId())) {
            return null;
        }
        TransLogExample example = new TransLogExample();
        TransLogExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(transLogReq.getOrderNo())) {
            criteria.andOrderNoEqualTo(transLogReq.getOrderNo());
        }
        if (StringUtils.isNotBlank(transLogReq.getTransLogId())) {
            criteria.andTransLogIdEqualTo(transLogReq.getTransLogId());
        }
        if (StringUtils.isNotBlank(transLogReq.getTransType())) {
            criteria.andTransTypeEqualTo(transLogReq.getTransType());
        }
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        }

        return transLogs.get(0);
    }

    public TransLog getTransLogByTransLogId(String transLogId) {
        TransLogReq req = new TransLogReq();
        req.setTransLogId(transLogId);
        return getTransLog(req);
    }

    public TransLogExtend getTransLogExtend(TransLogExtendReq transLogExtendReq) {
        List<TransLogExtend> transLogExtends = listTransLogExtendByTransLogIdAndKeyWithBLOBs(transLogExtendReq.getTransLogId(), transLogExtendReq.getKey());
        if (CollectionUtils.isEmpty(transLogExtends)) {
            return null;
        }

        return transLogExtends.get(0);
    }

    public TransLogExtend getTransLogExtend(String transLogId, String key) {
        if (StringUtils.isEmpty(transLogId) || StringUtils.isEmpty(key)){
            return null;
        }
        TransLogExtendReq req = new TransLogExtendReq();
        req.setKey(key);
        req.setTransLogId(transLogId);
        return getTransLogExtend(req);
    }

    public List<TransLogResp> getTransLogInfoList(TransLogReq transLogReq) {
        if (transLogReq == null) {
            return null;
        }
        TransLogExample example = new TransLogExample();
        TransLogExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(transLogReq.getOrderNo())) {
            criteria.andOrderNoEqualTo(transLogReq.getOrderNo());
        }
        if (StringUtils.isNotBlank(transLogReq.getTransLogId())) {
            criteria.andTransLogIdEqualTo(transLogReq.getTransLogId());
        }
        if (StringUtils.isNotBlank(transLogReq.getTransType())) {
            criteria.andTransTypeEqualTo(transLogReq.getTransType());
        }
        if (StringUtils.isNotBlank(transLogReq.getUid())) {
            criteria.andUidEqualTo(transLogReq.getUid());
        }
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        }
        List<TransLogResp> transLogListResp = JSON.parseArray(JSON.toJSONString(transLogs), TransLogResp.class);
        return transLogListResp;
    }

    public List<TransLogLendExtendResp> getTransLogLendExtend(String orderNos) {
        if (StringUtils.isEmpty(orderNos)) {
            return null;
        }
        List<TransLogLendExtendResp> transLogLendExtendRespList = Lists.newArrayList();
        List<Map<String, String>> extendMapList = transLogMapper.getOrderLendExtend(Arrays.asList(orderNos.split(",")));
        for (Map<String, String> map : extendMapList) {
            transLogLendExtendRespList.add(TransLogLendExtendResp.builder()
                    .loanDetailUrl(map.get("detailUrl"))
                    .orderNo(map.get("orderNo"))
                    .combine(TransType.PARTIAL_MERCHANT_PAY.name().equals(map.get("transType")))
                    .build());
        }
        return transLogLendExtendRespList;
    }

    public List<TransLogExtend> listTransLogExtendByTransLogIdAndKeyWithBLOBs(String transLogId, String key) {
        if (transLogId == null || key == null) {
            return Lists.newArrayList();
        }
        TransLogExtendExample example = new TransLogExtendExample();
        example.createCriteria().andTransLogIdEqualTo(transLogId).andKeyEqualTo(key);
        return transLogExtendMapper.selectByExampleWithBLOBs(example);
    }

    public TransLog getLendTransLogByOrderNo(String orderNo,String transType) {
        TransLogReq transLogReq=new TransLogReq();
        transLogReq.setOrderNo(orderNo);
        transLogReq.setTransType(transType);
        return getTransLog(transLogReq);
    }

    public List<TransLog> listSubTransLogByParentTransLogId(String parentTransLogId) {
        if (parentTransLogId == null) {
            return Lists.newArrayList();
        }
        TransLogExample example = new TransLogExample();
        example.createCriteria().andParentLogIdEqualTo(parentTransLogId);
        return transLogMapper.selectByExample(example);
    }
}