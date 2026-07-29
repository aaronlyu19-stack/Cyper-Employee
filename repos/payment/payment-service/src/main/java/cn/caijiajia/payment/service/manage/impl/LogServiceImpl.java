package cn.caijiajia.payment.service.manage.impl;

import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.payment.domain.bo.manage.mgr.MgrLogBo;
import cn.caijiajia.payment.service.manage.LogService;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.payment.util.StringUtil;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLog;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLogParams;
import cn.caijiajia.tradecommon.tradelog.constant.ErrorRspCode;
import cn.caijiajia.tradecommon.tradelog.domain.UnifyOperationLogExample;
import cn.caijiajia.tradecommon.tradelog.domain.UnifyOperationLogWithBLOBs;
import cn.caijiajia.tradecommon.tradelog.mapper.UnifyOperationLogMapper;
import cn.caijiajia.tradecommon.tradelog.service.log.ITradeLogService;
import cn.caijiajia.tradecommon.tradelog.util.GetChangeData;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.vault.support.JsonMapFlattener;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

@Service
@Slf4j
public class LogServiceImpl implements LogService {
    @Autowired
    private ITradeLogService tradeLogService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private UnifyOperationLogMapper unifyOperationLogMapper;

    @Override
    public PageResp<MgrLogBo> getLogList(MgrLogBo logListBo) {
        validator.validate(logListBo);
        List<MgrLogBo> logListBoList = new ArrayList<>(logListBo.getPageSize());
        TradeLogParams tradeLogParams = modelMapper.map(logListBo,TradeLogParams.class);
        // 分页
        Page page = PageHelper.startPage(logListBo.getPageNum(),logListBo.getPageSize());
        List<TradeLog> tradeLogList= queryTradeLogs(tradeLogParams);
        if (CollectionUtil.isEmpty(tradeLogList)){
            return buildPageResp(page,logListBoList);
        }
        tradeLogList.forEach(tradeLog -> {
            MgrLogBo bo = new MgrLogBo();
            bo.setOperation(tradeLog.getAction());
            String remark = tradeLog.getRemark();
            if (!StringUtil.isNullOrEmpty(remark)){
                JSONObject remarkJson = JSONObject.parseObject(remark);
                JSONObject beforeJson = remarkJson.getJSONObject(GetChangeData.BEFORE);
                JSONObject afterJson = remarkJson.getJSONObject(GetChangeData.AFTER);
                if (beforeJson != null){
                    TreeMap beforeTreeMap = new TreeMap();
                    beforeTreeMap.putAll( JsonMapFlattener.flatten(beforeJson));
                    bo.setBefore(beforeTreeMap);
                }
                if (afterJson != null){
                    TreeMap afterTreeMap = new TreeMap();
                    afterTreeMap.putAll( JsonMapFlattener.flatten(afterJson));
                    bo.setAfter(afterTreeMap);
                }
                bo.setOrderNo(remarkJson.getString("orderNo"));
                bo.setManager(remarkJson.getString("manager"));
                bo.setReviewer(remarkJson.getString("reviewer"));
                bo.setFinshAt(remarkJson.getString("finshAt"));
            }
            logListBoList.add(bo);
        });
        return buildPageResp(page,logListBoList);
    }

    /**
     * 查询交易日志
     * 
     * @param tradeLogParams 交易日志查询参数
     * @return 交易日志列表
     */
    private List<TradeLog> queryTradeLogs(TradeLogParams tradeLogParams) {
        Args.notNull(tradeLogParams, "tradeLogParams");
        if (!Strings.isNullOrEmpty(tradeLogParams.getBizNo()) && !Strings.isNullOrEmpty(tradeLogParams.getBizType())) {
            UnifyOperationLogExample logExample = new UnifyOperationLogExample();
            logExample.createCriteria().andBizNoEqualTo(tradeLogParams.getBizNo()).andBizTypeEqualTo(tradeLogParams.getBizType());
            logExample.setOrderByClause("updated_at DESC");
            List<UnifyOperationLogWithBLOBs> list = unifyOperationLogMapper.selectByExampleWithBLOBs(logExample);
            return ConvertUtils.convert(list, source -> this.modelMapper.map(source, TradeLog.class));
        } else {
            throw ExceptionUtils.newClientException(ErrorRspCode.ILLEGAL_PARAMS);
        }
    }

    private PageResp<MgrLogBo> buildPageResp(Page page, List<MgrLogBo> logListBoList){
        return PageResp.<MgrLogBo>builder()
                .totalPage(page.getPages())
                .total(page.getTotal())
                .data(logListBoList)
                .pageNum(page.getPageNum())
                .build();
    }

}
