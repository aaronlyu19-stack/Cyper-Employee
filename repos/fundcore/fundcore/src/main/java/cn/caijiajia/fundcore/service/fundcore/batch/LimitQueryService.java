package cn.caijiajia.fundcore.service.fundcore.batch;

import java.util.Date;

/**
 * Created by zhanghao on 2019/8/20.
 */
public abstract class LimitQueryService implements LimitQuery {
    protected void execute0(Date date) {
        Integer count = getCount(date);
        Integer begin = 0;
        Integer limit = limit();
        while (count > begin) {
            handle(date, begin, limit);
            begin += limit;
        }
    }

    protected void executeNew(Date date) {
        Integer count = getCount(date);
        Integer begin = 0;
        Integer limit = limit();
        Integer minId = 0;
        while (count > begin) {
            minId = handleById(date, limit, minId);
            begin += limit;
        }
    }

    /**
     * 根据id去查询
     */
    public Integer handleById(Date date, Integer limitQuery, Integer id) {
        return 0;
    }
}
