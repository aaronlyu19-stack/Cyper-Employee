package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.bobank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * Created by huangshimin on 2019-08-28.
 */
@Slf4j
@Service
@SupportBank(BankEnum.BOBANK)
public class BobankRepayDetailResolveService implements IRepayDetailResolveService {

    private static final String SPLIT_SYMBOL = "#";

    @Autowired
    private StagePlanMapper stagePlanMapper;

    @Autowired
    private Configs configs;


    /**
     * 蓝海获取代偿分期数据
     * 代偿条件：超过宽限期（3天）未还的分期
     * @param execDt
     * @return
     */
    @Override
    public List<String> getStagePlans(Date execDt) {
        List<StagePlan> stagePlans = getCompensationStagePlans(execDt, BankEnum.BOBANK);
        log.info("bobank获取的代偿分期数据为:{}", JSON.toJSONString(stagePlans));

        return stagePlans.stream().map(stagePlan ->
                new StringBuilder(stagePlan.getStageOrderNo()).append(SPLIT_SYMBOL).append(stagePlan.getStageNo()).toString())
                .collect(toList());
    }

    /**
     * 获取代偿，分期信息
     * 1.repayDt = execDt-宽限期
     * 2.hb_status == LENDING
     * 3.fund_status == LENDING
     * 4.is_margin == null
     *
     * @param execDt
     * @returnS
     */
    public List<StagePlan> getCompensationStagePlans(Date execDt, BankEnum bank) {
        // 获取代偿的分期 T+3代偿，T+4传输文件
        Integer compensateDays = configs.getFundcoreRepayGracePeriod().get(bank.toString());
        //查询出所有资方未还状态的订单
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andRepayDateLessThanOrEqualTo(new DateTime(execDt).minusDays(compensateDays).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);

        //内存过滤出待代偿数据
        if (!CollectionUtils.isEmpty(stagePlans)) {
            stagePlans = stagePlans.stream()
                    .filter(stagePlan -> StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getHbStatus())
                            || (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getHbStatus()) && checkOverdue(stagePlan.getHbRepaidTime(), stagePlan.getRepayDate(), compensateDays)))
                    .collect(Collectors.toList());
        }

        return stagePlans;
    }

    private boolean checkOverdue(Date hbRepaidTime, Date repayDate, int compensateDays) {

        int flag = DateUtils.compareDate(new DateTime(hbRepaidTime).minusDays(compensateDays).toDate(), repayDate);
        return flag > 0;

    }
}
