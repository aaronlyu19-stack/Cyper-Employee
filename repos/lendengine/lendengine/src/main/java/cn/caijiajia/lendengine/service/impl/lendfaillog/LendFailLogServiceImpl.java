package cn.caijiajia.lendengine.service.impl.lendfaillog;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.bo.LendFailReasonBo;
import cn.caijiajia.lendengine.common.req.QueryLendFailReasonReq;
import cn.caijiajia.lendengine.common.resp.LendFailReasonResp;
import cn.caijiajia.lendengine.domain.TLendFailLog;
import cn.caijiajia.lendengine.domain.TLendFailLogExample;
import cn.caijiajia.lendengine.mapper.TLendFailLogMapper;
import cn.caijiajia.lendengine.service.lendfaillog.ILendFailLogService;
import cn.caijiajia.lendengine.service.lendfaillog.LendFailLog;
import com.google.common.base.Predicate;
import com.google.common.collect.FluentIterable;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class LendFailLogServiceImpl implements ILendFailLogService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private TLendFailLogMapper lendFailLogMapper;

    @Override
    public void save(LendFailLog lendFailLog) throws CjjServerException {
        TLendFailLog tLendFailLog = new TLendFailLog();
        modelMapper.map(lendFailLog, tLendFailLog);
        lendFailLogMapper.insertSelective(tLendFailLog);
    }

    @Override
    public boolean isRepetitionLendFailLog(LendFailLog lendFailLog) throws CjjServerException {
        List<TLendFailLog> tLendFailLogs = getLendFailLog(lendFailLog);
        FluentIterable<TLendFailLog> lendFailLogs = FluentIterable.from(tLendFailLogs)
                .filter(new Predicate<TLendFailLog>() {
                    @Override
                    public boolean apply(TLendFailLog tLendFailLog) {
                        return StringUtils.equals(tLendFailLog.getContent(), lendFailLog.getContent());
                    }
                });
        if (!lendFailLogs.isEmpty()) {
            return true;
        }
        return false;
    }

    @Override
    public List<TLendFailLog> getLendFailLog(LendFailLog lendFailLog) throws CjjServerException {
        TLendFailLogExample tLendFailLogExample = new TLendFailLogExample();
        tLendFailLogExample.createCriteria()
                .andAssetBankEqualTo(lendFailLog.getAssetBank())
                .andUidEqualTo(lendFailLog.getUid())
                .andOrderNoEqualTo(lendFailLog.getOrderNo())
                .andFailedReasonEqualTo(lendFailLog.getFailedReason());
        return lendFailLogMapper.selectByExampleWithBLOBs(tLendFailLogExample);
    }

    @Override
    public LendFailReasonResp queryLendFailReasons(QueryLendFailReasonReq reasonReq) {

        List<String> orderNos = reasonReq.getOrderNos();
        TLendFailLogExample example = new TLendFailLogExample();
        example.createCriteria().andOrderNoIn(orderNos);

        List<TLendFailLog> tLendFailLogs = lendFailLogMapper.selectByExample(example);

        List<LendFailReasonBo> failReasonBos = tLendFailLogs.stream()
                .map(failLog -> {
                    LendFailReasonBo lendFailReasonBo = new LendFailReasonBo();
                    modelMapper.map(failLog, lendFailReasonBo);

                    return lendFailReasonBo;
                })
                .collect(Collectors.toList());

        return LendFailReasonResp.builder()
                .lendFailReasons(failReasonBos)
                .build();
    }
}
