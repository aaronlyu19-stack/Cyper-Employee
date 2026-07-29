package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

/**
 * @author MJC
 * @create 2021/7/20
 * @desc 二清 业务流程
 **/
public interface IClearingBizType {

    /**
     * 当前处理的业务流程
     * @return
     */
    String bizType();
}
