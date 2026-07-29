package cn.sunline.cls.own.batch.syncloanlog.bo;

/**
 * 账务流水同步外部参数
 *
 * @author wangzhicheng
 **/
public class LoanLogSyncExternalParam {

    private int limit = 1000;

    private int threadNum = 3;

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public int getThreadNum() {
        return threadNum;
    }

    public void setThreadNum(int threadNum) {
        this.threadNum = threadNum;
    }
}
