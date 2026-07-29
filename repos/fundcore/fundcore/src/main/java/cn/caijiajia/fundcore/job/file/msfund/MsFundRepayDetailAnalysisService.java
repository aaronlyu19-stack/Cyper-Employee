package cn.caijiajia.fundcore.job.file.msfund;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_1;
import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_SPEC;

/**
 * 中原分润还款明细
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.MSFUND)
public class MsFundRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Override
    public String analysis(String bank, String stagePlanInfo) {
        if(stagePlanInfo == null ){
            log.warn("MsFundRepayDetailAnalysisService蒙商还款通知明细为空");
        }
        String[] orderAndStage = stagePlanInfo.split(SPLIT_SYMBOL_SPEC);
        log.info("MsFundRepayDetailAnalysisService蒙商还款通知明细:{}", stagePlanInfo);
        if (orderAndStage.length==0) {
            return null;
        }

        return stagePlanInfo;
    }
}
