package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 青岛银行新系统代偿对账Service
 *
 * @author wangyue
 */
@Slf4j
@Service
public class BqdBankCompensatoryReconService extends CompensatoryReconService {

    @Resource
    private Configs configs;

    /**
     * 默认宽限期3天
     */
    private static final Integer DEFAULT_FREE_FEE_DAYS = 2;

    @Resource
    private StagePlanMapper stagePlanMapper;

    @Override
    protected BankEnum getBank() {
        return BankEnum.BQDBANK;
    }

    @Override
    protected Integer getFreeFeeDays() {
        return DEFAULT_FREE_FEE_DAYS;
    }

    /**
     * 根据bizSerial捞出最近一笔hb_status=lending&fund_status=lending&recon_state=unrecon的stagePlan作为代偿账单
     * @param map  map包含的transId ==> 对应bizSerial
     */
    @Override
    protected StagePlan getStagePlan(Map<String, Object> map) {
        List<StagePlan> stagePlanList = stagePlanMapper.selectRecentStagePlan(map, StagePlanStatusEnum.LENDING.name(), ReconResultStatus.UNRECON.name());
        if(CollectionUtils.isEmpty(stagePlanList)){
            return null;
        }
        for(StagePlan stagePlan : stagePlanList){
            Date startNow = DateUtils.getStartTimeOfDay(new Date());
            //判断当前stagePlan是否为代偿账单
            boolean isNeedMargin = new DateTime(stagePlan.getRepayDate()).plusDays(getFreeFeeDays()).plusDays(1).compareTo(new DateTime(startNow)) <= 0;
            log.info("BqdBankCompensatoryReconService#isNeedMargin=[{}] getStagePlan=[{}]", isNeedMargin, JSON.toJSONString(stagePlan));
            if(Boolean.TRUE.equals(isNeedMargin)){
                return stagePlan;
            }
        }
        return null;
    }
}
