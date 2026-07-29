package cn.caijiajia.fundcore.service.fundcore.batch;

import java.util.Date;

public class AbstractLimitQueryService extends LimitQueryService {
    @Override
    public Integer getCount(Date date) {
        return null;
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
    }

    @Override
    public Integer limit() {
        return 500;
    }
}
