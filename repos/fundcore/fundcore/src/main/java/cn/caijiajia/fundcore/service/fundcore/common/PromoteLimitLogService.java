package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.PromoteTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.PromoteLimitLog;
import cn.caijiajia.fundcore.domain.PromoteLimitLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.PromoteLimitLogMapper;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2020-05-15.
 */
@Slf4j
@Service
public class PromoteLimitLogService extends BaseDbService {

    @Autowired
    private PromoteLimitLogMapper promoteLimitLogMapper;
    @Autowired
    private Configs configs;

    /**
     * 提额成功，添加记录表
     *
     * @param creditResult
     */
    public Integer updatePromoteLogSuccess(CreditApplyResult creditResult) {
        PromoteLimitLog promoteLimitLog = queryPromoteLimitLog(creditResult.getApplyNo());
        PromoteLimitLog limitLog = new PromoteLimitLog();
        limitLog.setId(promoteLimitLog.getId());
        limitLog.setTarCreditLimit(creditResult.getLimitAmt());
        limitLog.setResponseInfo(JSONObject.toJSONString(creditResult));
        limitLog.setStatus(StatusEnum.SUCCESS.name());
        limitLog.setCreditEndDate(creditResult.getCreditEndDt() == null ? configs.getSingleCreditEffectiveDay().get(creditResult.getBank()) != null ?
                DateUtils.addDay(creditResult.getCreditDate(), configs.getSingleCreditEffectiveDay().get(creditResult.getBank()).intValue())
                : null :
                creditResult.getCreditEndDt());
        return promoteLimitLogMapper.updateByPrimaryKeySelective(limitLog);
    }

    /**
     * 查询提额记录
     *
     * @param creditNo
     * @return
     */
    public PromoteLimitLog queryPromoteLimitLog(String creditNo) {
        PromoteLimitLogExample logExample = new PromoteLimitLogExample();
        initPromoteLimitLogExampleCriteria().apply(logExample).andApplyNoEqualTo(creditNo);
        List<PromoteLimitLog> promoteLimitLogs = promoteLimitLogMapper.selectByExample(logExample);
        if (CollectionUtils.isEmpty(promoteLimitLogs)) {
            return null;
        }
        return promoteLimitLogs.get(0);
    }

    /**
     * 提额失败，添加记录表
     *
     * @param creditResult
     */
    public void updatePromoteLogFail(CreditApplyResult creditResult) {
        PromoteLimitLog promoteLimitLog = queryPromoteLimitLog(creditResult.getApplyNo());
        if (promoteLimitLog != null) {
            PromoteLimitLog limitLog = new PromoteLimitLog();
            limitLog.setId(promoteLimitLog.getId());
            limitLog.setResponseInfo(JSONObject.toJSONString(creditResult));
            limitLog.setStatus(StatusEnum.FAIL.name());
            promoteLimitLogMapper.updateByPrimaryKeySelective(limitLog);
        }
    }

    /**
     * 插入新的提额记录
     *
     * @param promoteTransBo
     * @param promoteApplyNo
     * @param bizSerial
     * @param promoteAtDate
     */
    public void insertPromoteLimitLog(PromoteTransBo promoteTransBo, String promoteApplyNo, String bizSerial, Date promoteAtDate) {
        PromoteLimitLog promoteLimitLog = new PromoteLimitLog();
        promoteLimitLog.setUid(promoteTransBo.getUid());
        promoteLimitLog.setBank(promoteTransBo.getBank());
        promoteLimitLog.setCurCreditLimit(promoteTransBo.getCurCreditLimit());
        promoteLimitLog.setTarCreditLimit(promoteTransBo.getTarCreditLimit());
        promoteLimitLog.setApplyNo(promoteApplyNo);
        promoteLimitLog.setApplyDate(promoteAtDate);
        promoteLimitLog.setStatus(StagePlanStatusEnum.UNKNOWN.name());
        promoteLimitLog.setBizSerial(bizSerial);
        promoteLimitLogMapper.insertSelective(promoteLimitLog);
    }
}
