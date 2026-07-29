package cn.caijiajia.fundcore.service.fundcore.clearing;

import java.util.List;

/**
 * @author MJC
 * @create 2021/7/15
 * @desc 区分实现类所属资方
 **/
public interface ClearingSupportBank {

    String COMMON = "COMMON";

    String FETCH_LOCAL = "LOCAL";

    /**
     * 支持的资方列表
     * @return
     */
    List<String> supportBanks();

    /**
     * 执行器 排序 默认 0
     * @return
     */
    default int handlerOrder(){
        return 0;
    }
}
