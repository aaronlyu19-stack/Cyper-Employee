package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.processor;

import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.domain.StageOrder;

/**
 * @author MJC
 * @create 2021/12/7 
 * @desc 二清还款成功 构建器
 **/
public interface ClearingRepaySuccessProcessor {


    void processor(ClearingRepaySuccessContext context);

    boolean support(StageOrder stageOrder);

}
