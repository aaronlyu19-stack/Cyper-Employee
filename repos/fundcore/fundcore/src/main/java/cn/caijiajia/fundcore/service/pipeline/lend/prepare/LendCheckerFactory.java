package cn.caijiajia.fundcore.service.pipeline.lend.prepare;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.ClearingRepaySuccessBuilder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.CommonRepaySuccessBuilder;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/13 
 * @desc 二清获取还款计划 工厂类
 **/
@Slf4j
@Component
public class LendCheckerFactory {

    @Autowired
    private List<ILendChecker> lendCheckers;

    @Autowired
    private DefaultLendChecker defaultLendChecker;

    /**
     * 获取 handler
     * @param lendTransBo
     * @return
     */
    public ILendChecker getChecker(LendTransBo lendTransBo) {

        List<ILendChecker> checkers =
                lendCheckers.stream().filter(checker -> checker.ifSupport(lendTransBo)).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(checkers)) {
            return defaultLendChecker;
        }
        if (checkers != null && checkers.size() > 1) {
            log.warn("ILendChecker 有{}个，请剔除多余的Checker,{}", JSON.toJSONString(checkers));
            return defaultLendChecker;
        }
        return checkers.get(0);
    }

    
}
