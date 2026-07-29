package cn.caijiajia.fundcore.service.fundcore.obtaindata;

import cn.caijiajia.fundcore.bo.obtaindata.SparklingStrategyTransBo;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;

import java.util.List;

/**
 * @author liuchenglong
 * @date 2021/12/31 下午5:05
 */
public interface SparklingStrategyService {

    /**
     * 获取Sparkling策略配置
     *
     * @param sparklingStrategyTransBo Sparkling 策略获取请求业务流入参
     * @return 还款Sparkling策略配置
     */
    SparklingStrategyOutBo obtainSparklingStrategy(SparklingStrategyTransBo sparklingStrategyTransBo);

    /**
     * 获取还款校验项
     *
     * @param sparklingStrategyTransBo 策略获取请求业务流入参
     * @return 还款校验项
     */
    List<String> getRepayCheckItems(SparklingStrategyTransBo sparklingStrategyTransBo);

}
