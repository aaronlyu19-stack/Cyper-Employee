package cn.caijiajia.lendengine.service.impl.lendenginelog;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.domain.TLendengineLog;
import cn.caijiajia.lendengine.mapper.TLendengineLogMapper;
import cn.caijiajia.lendengine.service.lendenginelog.ILendengineLogService;
import cn.caijiajia.lendengine.service.lendenginelog.LendengineLog;
import cn.caijiajia.lendengine.service.lendenginelog.constants.LogBizActionEnum;
import cn.caijiajia.lendengine.service.lendenginelog.constants.LogBizEnum;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Arrays;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 日志服务实现类
 */
@Service
@Slf4j
public class LendengineLogServiceImpl implements ILendengineLogService {

    @Autowired
    private TLendengineLogMapper tLendengineLogMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public LendengineLog buildLog(String bizNo, LogBizEnum logBiz, LogBizActionEnum action, String actionMsg, String extField) {
        Args.notNull(bizNo, "bizNo");
        Args.notNull(logBiz, "logBiz");
        Args.notNull(action, "action");

        LendengineLog log = new LendengineLog();
        log.setBizNo(bizNo);
        log.setBiz(logBiz.getKey());
        log.setAction(action.getKey());
        log.setActionMsg(TradeUtils.nvl(actionMsg, action.getCaption()));
        log.setExtField(extField);
        if (StringUtils.isBlank(log.getExtField())) {
            log.setExtField(new JSONObject().toJSONString());
        }
        return log;
    }

    @Override
    public void saveLog(LendengineLog log, String... operators) throws CjjServerException {
        TLendengineLog tlog = new TLendengineLog();
        modelMapper.map(log, tlog);
        tlog.setCreatedBy(Arrays.isNullOrEmpty(operators) ? LEConstants.SYSTEM : operators[0]);
        tlog.setExtField(StringUtils.left(tlog.getExtField(), 500));
        tLendengineLogMapper.insertSelective(tlog);
    }

    @Override
    public LendengineLog buildLog(String bizNo, String logBiz, String action, String actionMsg, String extField) {
        Args.notNull(bizNo, "bizNo");
        Args.notNull(logBiz, "logBiz");
        Args.notNull(action, "action");
        Args.notNull(actionMsg, "actionMsg");
        LendengineLog log = new LendengineLog();
        log.setBizNo(bizNo);
        log.setBiz(logBiz);
        log.setAction(action);
        log.setActionMsg(actionMsg);
        log.setExtField(extField);
        if (StringUtils.isBlank(log.getExtField())) {
            log.setExtField(new JSONObject().toJSONString());
        }
        return log;
    }

}
