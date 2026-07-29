package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.scene;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.CommonRepaySuccessBuilder;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @author MJC
 * @create 2021/12/22
 * @desc 期数扩展 ，请求参数中只有一期，提前结清，但是处理时需要扩展为多期还款推送
 **/
@Slf4j
@Service
public class ExtendStageRepaySuccessBuilder extends CommonRepaySuccessBuilder {

    @Override
    public boolean supportBuild(StageOrder stageOrder) {
        return BankEnum.HTBANK.name().equals(stageOrder.getFund());
    }

    /**
     * 获取本次还款的期数集
     *
     * @param repayTransBo
     * @return
     */
    @Override
    protected List<Integer> stageList(RepayTransBo repayTransBo) {
        return repayTransBo.getStageNoList();
    }
}
