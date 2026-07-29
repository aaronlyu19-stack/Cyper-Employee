package cn.caijiajia.paymentengine.service.pay.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.paymentengine.common.constant.PaymentengineConstant;
import cn.caijiajia.paymentengine.common.enums.PayResultEnum;
import cn.caijiajia.paymentengine.common.enums.PayTypeEnum;
import cn.caijiajia.paymentengine.common.enums.StatusEnum;
import cn.caijiajia.paymentengine.common.request.QueryPayTransLogReq;
import cn.caijiajia.paymentengine.common.vo.PayTransLogVo;
import cn.caijiajia.paymentengine.domain.bo.pay.ConfirmAndCancelPayBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTransLogPo;
import cn.caijiajia.paymentengine.domain.bo.pay.TryPayBo;
import cn.caijiajia.paymentengine.repository.dto.PayTransLog;
import cn.caijiajia.paymentengine.repository.dto.PayTransLogExample;
import cn.caijiajia.paymentengine.repository.master.PayTransLogMapper;
import cn.caijiajia.paymentengine.service.bo.PayTransLogBo;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.paymentengine.util.RepayPagingUtils;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.UUID;

/**
 * Date:2018/12/16
 * Time:下午10:49
 *
 * @author:lilongsheng
 */
@Service
@Slf4j
public class PayTransLogService {
    @Autowired
    private PayTransLogMapper payTransLogMapper;
    @Autowired
    private ModelMapper modelMapper;

    public void updatePayTransLogPo(PayTransLogPo payTransLogPo) {
        updatePayTransLog(payTransLogPo);
    }

    public void updatePayTransLog(PayTransLogPo payTransLogPo) {
        PayTransLogExample example = new PayTransLogExample();
        example.createCriteria().andBizSerialEqualTo(payTransLogPo.getBizSerial());
        PayTransLog payTransLog = new PayTransLog();
        payTransLog.setPayType(payTransLogPo.getPayType().name());
        payTransLog.setStatus(payTransLogPo.getStatus().name());
        payTransLog.setResult(payTransLogPo.getResult().name());
        payTransLog.setPayParameter(payTransLogPo.getPayParameter().toJSONString());
        payTransLogMapper.updateByExampleSelective(payTransLog, example);
    }

    public void checkAndSetPayTransLogWithBizSerialTry(TryPayBo tryPayBo) {
        List<PayTransLog> payTransLogs = getPayTransLogsWithBizSerial(tryPayBo.getBizSerial());
        if (CollectionUtils.isEmpty(payTransLogs)) {
            tryPayBo.setInsertFlag(true);
        } else {
            tryPayBo.setInsertFlag(false);
            tryPayBo.setPayId(payTransLogs.get(0).getPayId());
        }
    }

    public List<PayTransLog> getPayTransLogsWithBizSerial(String bizSerial) {
        PayTransLogExample example = new PayTransLogExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        return payTransLogMapper.selectByExample(example);
    }

    public void checkAndSetPayTransLogWithBizSeriaConfirm(ConfirmAndCancelPayBo confirmAndCancelPayBo) {
        List<PayTransLog> payTransLogs = getPayTransLogsWithBizSerial(confirmAndCancelPayBo.getBizSerial());
        if (CollectionUtils.isEmpty(payTransLogs)) {
            throw new CjjClientException(PaymentengineConstant.CONFIRM_NOT_BIZ_SERIAL_CODE, PaymentengineConstant.CONFIRM_NOT_BIZ_SERIAL_MSG);
        } else {
            confirmAndCancelPayBo.setPayId(payTransLogs.get(0).getPayId());
            confirmAndCancelPayBo.setPayType(PayTypeEnum.valueOf(payTransLogs.get(0).getPayType()));
            confirmAndCancelPayBo.setBizSerial(payTransLogs.get(0).getBizSerial());
        }
    }

    public void setPayTransLogWithBizSeriaCancel(PayTransLog payTransLog, ConfirmAndCancelPayBo confirmAndCancelPayBo) {
        confirmAndCancelPayBo.setPayId(payTransLog.getPayId());
        confirmAndCancelPayBo.setPayType(PayTypeEnum.valueOf(payTransLog.getPayType()));
        confirmAndCancelPayBo.setBizSerial(payTransLog.getBizSerial());
    }

    public void insertPayTransLog(TryPayBo tryPayBo) {
        if (tryPayBo.getInsertFlag()) {
            PayTransLog payTransLog = new PayTransLog();
            BeanUtils.copyProperties(tryPayBo, payTransLog);
            payTransLog.setPayType(tryPayBo.getPayType().name());
            payTransLog.setStatus(StatusEnum.INIT.name());
            payTransLog.setPayId(UUID.randomUUID().toString());
            switch (tryPayBo.getPayType()) {
                case BALANCE_PAY:
                    payTransLog.setPayParameter(JSON.toJSONString(tryPayBo.getBalancePayReq()));
                    break;
                case POINT_PAY:
                    payTransLog.setPayParameter(JSON.toJSONString(tryPayBo.getPointCorePayReq()));
                    break;
                default:
                    break;
            }
            payTransLogMapper.insertSelective(payTransLog);
        }
    }


    public PayTransLog getPayTransLogsByBizSerial(String bizSerial) {
        PayTransLogExample example = new PayTransLogExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        List<PayTransLog> payTransLogList = payTransLogMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(payTransLogList)){
            return null;
        }
        return payTransLogList.get(0);
    }

    public boolean insert(PayTransLogBo payTransLogBo) {
        PayTransLog payTransLog = new PayTransLog();
        modelMapper.map(payTransLogBo,payTransLog);
        if(StringUtils.isBlank(payTransLog.getPayId())){
            payTransLog.setPayId(payTransLogBo.getBizSerial());
        }
        payTransLog.setStatus(StatusEnum.INIT.name());
        payTransLog.setResult(PayResultEnum.INIT.name());
        payTransLog.setMessage(PayResultEnum.INIT.getCaption());
        int count = payTransLogMapper.insertSelective(payTransLog);
        return count > 0;
    }

    public boolean updByBizSerial(PayTransLogBo payTransLogBo) {
        PayTransLogExample example = new PayTransLogExample();
        example.createCriteria().andBizSerialEqualTo(payTransLogBo.getBizSerial());
        PayTransLog payTransLog = new PayTransLog();
        modelMapper.map(payTransLogBo,payTransLog);
        if(StringUtils.isNotBlank(payTransLogBo.getMessage())){
            payTransLog.setMessage(payTransLogBo.getMessage().substring(0, Math.min(payTransLogBo.getMessage().length(), 64)));
        }
        payTransLog.setBizSerial(null);
        int count = payTransLogMapper.updateByExampleSelective(payTransLog, example);
        return count > 0;
    }

    public List<PayTransLog> queryForResultJob(String payType,List<String> resultStatusList,String startUpdDate,Integer limitSize) {
        PayTransLogExample example = new PayTransLogExample();
        example.createCriteria().andPayTypeEqualTo(payType).andResultIn(resultStatusList).andUpdatedAtGreaterThanOrEqualTo(DateUtil.parseStr2Date(startUpdDate));
        example.setOrderByClause("updated_at ASC limit " + limitSize);
        return payTransLogMapper.selectByExample(example);
    }


    /**
     * 分页获取交易记录
     * 支持自定义页数
     * 支持自定义每页条数
     * @param req 请求对象
     * @return 记录
     */
    public PagingResult<PayTransLogVo> queryPayTransLog(QueryPayTransLogReq req) {
        PayTransLogExample example = new PayTransLogExample();
        //设置默认排序规则
        example.setOrderByClause("created_at DESC");
        //条件
        PayTransLogExample.Criteria criteria = example.createCriteria().andUidEqualTo(req.getUid()).andPayTypeEqualTo(req.getPayType().name());
        //开始时间
        if(StringUtils.isNotBlank(req.getStartDatetime())){
            criteria.andCreatedAtGreaterThanOrEqualTo(DateUtil.parseStr2Date(req.getStartDatetime()));
        }
        //结束时间
        if(StringUtils.isNotBlank(req.getEndDatetime())){
            criteria.andCreatedAtLessThanOrEqualTo(DateUtil.parseStr2Date(req.getEndDatetime()));
        }
        //交易结果
        if(req.getPayResult() != null){
            criteria.andResultEqualTo(req.getPayResult().name());
        }
        //分页查询数据库
        PageInfo<PayTransLog> pageInfo = PageHelper.startPage(req.getPageNum(), req.getPageSize())
                .doSelectPageInfo(() -> payTransLogMapper.selectByExample(example));
        PagingResult<PayTransLog> rawResult = RepayPagingUtils.convertToPagingResult(pageInfo);
        //对象转换
        return PagingUtils.typedQueryResult(rawResult, paytranLog -> {
            PayTransLogVo vo = modelMapper.map(paytranLog, PayTransLogVo.class);
            vo.setPayInfo(JSON.parseObject(paytranLog.getPayParameter()));
            return vo;
        });
    }
}
