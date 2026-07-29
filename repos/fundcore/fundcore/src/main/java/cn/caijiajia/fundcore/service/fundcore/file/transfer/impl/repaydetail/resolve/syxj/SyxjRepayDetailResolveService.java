package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.syxj;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 盛银还款文件（T+1,T+2,T+3,T日 21点后的）
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SYXJ)
public class SyxjRepayDetailResolveService implements IRepayDetailResolveService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private Configs configs;

    @Override
    public List<String> getStagePlans(Date execDt) {
        execDt=new DateTime(execDt).withTimeAtStartOfDay().toDate();
        log.info("SyxjRepayDetailResolveService execDt:{}",execDt);
        Integer repayGraceDay = configs.getFundcoreRepayGracePeriod().get(DbKeyThreadlocalStore.getBankThreadLocal());
        String startStr = DateUtils.dateToString(execDt, DateStyle.YYYY_MM_DD) + " " + getTime("begin","def");
        String startStr2 = DateUtils.dateToString(execDt, DateStyle.YYYY_MM_DD) + " " + getTime("begin","SYXJ.REPAY");
        String endStr = DateUtils.dateToString(execDt, DateStyle.YYYY_MM_DD) + " " + getTime("end","def");
        String endStr2 = DateUtils.dateToString(execDt, DateStyle.YYYY_MM_DD) + " " + getTime("end","SYXJ.REPAY");
        Date startDate = DateUtils.stringToDate(startStr, DateStyle.YYYY_MM_DD_HH_MM_SS);
        Date startDate2 = DateUtils.stringToDate(startStr2, DateStyle.YYYY_MM_DD_HH_MM_SS);
        Date endDate = DateUtils.stringToDate(endStr, DateStyle.YYYY_MM_DD_HH_MM_SS);
        Date endDate2 = DateUtils.stringToDate(endStr2, DateStyle.YYYY_MM_DD_HH_MM_SS);
        List<StagePlan> stagePlanList=new ArrayList<>();
        // 查询还款晚于应还款日的且在宽限期内的还款数据
        StagePlanExample exampleOverDue = new StagePlanExample();
        exampleOverDue.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                //.andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andRepayDateBetween(new DateTime(execDt).minusDays(repayGraceDay).toDate(), new DateTime(execDt).minusDays(1).toDate())
                // 还呗还款日属于当天
                .andHbRepaidTimeBetween(startDate, endDate)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlansOverDue = stagePlanMapper.selectByExample(exampleOverDue);
        stagePlanList.addAll(stagePlansOverDue);

        // 查询当日的在黑暗期内的还款数据
        StagePlanExample exampleDarkness = new StagePlanExample();
        exampleDarkness.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                //.andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andRepayDateEqualTo(execDt)
                // 还呗还款日属于当天
                .andHbRepaidTimeBetween(startDate2, endDate2)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());

        List<StagePlan> stagePlansDarkness = stagePlanMapper.selectByExample(exampleDarkness);
        stagePlanList.addAll(stagePlansDarkness);

        log.info("syxj 代偿明细文件分期明细：{}", JSONObject.toJSONString(stagePlanList));
        return stagePlanList.stream().map(stagePlan -> new StringBuilder(stagePlan.getStageOrderNo()).append("#").append(stagePlan.getStageNo()).toString()).collect(toList());
    }
    //type:begin,end
    private String getTime(String type,String key){
        if (configs.getFundTimeFrameDarkness().containsKey(key)) {
            JSONObject jsonObject = configs.getFundTimeFrameDarkness().getJSONObject(key);
            return jsonObject.getJSONArray(type).getString(0);
        }else{
            if(type.equals("begin")){
                return "01:00:00";
            }else{
                return "23:59:59";
            }
        }
    }
}