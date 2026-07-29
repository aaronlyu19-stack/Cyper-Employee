package cn.caijiajia.fundcore.service.fundcore.batch;

import java.util.Date;

/**
 * Created by zhanghao on 2019/8/20.
 */
public interface LimitQuery {
    Integer getCount(Date date);

    void handle(Date date, Integer begin, Integer limit);

    Integer limit();
}
