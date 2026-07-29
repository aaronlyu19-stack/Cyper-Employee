package cn.caijiajia.fundcore.service.fundcore.repay.preRepay.imp;

import cn.caijiajia.fundcore.bo.fundcorebo.PreRepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.preRepay.IPreRepayApplyCustomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author machi
 */
@Slf4j
@Service
public class DefaultPreRepayApplyService implements IPreRepayApplyCustomService {

    @Override
    public PreRepayResult preRepayApply(RepayTransBo repayTransBo) {
        return PreRepayResult.builder()
                .status(StatusEnum.SUCCESS)
                .build();
    }
}
