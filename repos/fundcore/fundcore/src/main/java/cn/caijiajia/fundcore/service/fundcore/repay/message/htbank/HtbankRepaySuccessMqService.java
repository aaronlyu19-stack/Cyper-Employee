package cn.caijiajia.fundcore.service.fundcore.repay.message.htbank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 华通还款
 * @Author: zhanghua
 * @CreateDate: 2019/11/21 10:38 上午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/11/21 10:38 上午
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
@SupportBank(BankEnum.HTBANK)
public class HtbankRepaySuccessMqService extends AbstractRepaySuccessService {
    @Autowired
    private StagePlanMapper stagePlanMapper;


    @Override
    protected void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {
        log.info("华通还款消息参数:{}", JSONObject.toJSONString(repaySuccessInfo));
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andStageOrderNoEqualTo(repaySuccessInfo.getOrderNo())
                .andStageNoIn(repaySuccessInfo.getStageList())
                .andFundStatusNotEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andIsMarginIsNull()
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        if (CollectionUtils.isNotEmpty(stagePlans)) {
            stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
            String bizSerial = repaySuccessInfo.getOrderNo() + "_" + stagePlans.stream().findFirst().get().getStageNo() + "_repay";
            createRepayBizFlowTask(repaySuccessInfo, stagePlans, bizSerial, null, false);
        }
    }
}
