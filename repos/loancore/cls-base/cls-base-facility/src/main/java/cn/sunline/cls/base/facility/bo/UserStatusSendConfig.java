package cn.sunline.cls.base.facility.bo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2020/12/29 17:01
 */

@Data
public class UserStatusSendConfig {
    private Integer nThreadPool = 10;

    private Integer fetchCount = 500;

    private Integer sendGroupSize = 50;

    private List<String> skipUidList = new ArrayList<>();

    private Integer loopSize = 1;

    public Integer getnThreadPool() {
        return nThreadPool;
    }

    public void setnThreadPool(Integer nThreadPool) {
        this.nThreadPool = nThreadPool;
    }

    public Integer getFetchCount() {
        return fetchCount;
    }
    public void setFetchCount(Integer fetchCount) {
        this.fetchCount = fetchCount;
    }

    public Integer getSendGroupSize() {
        return sendGroupSize;
    }

    public void setSendGroupSize(Integer sendGroupSize) {
        this.sendGroupSize = sendGroupSize;
    }

    public List<String> getSkipUidList() {
        return skipUidList;
    }

    public void setSkipUidList(List<String> skipUidList) {
        this.skipUidList = skipUidList;
    }

    public Integer getLoopSize() {
        return loopSize;
    }

    public void setLoopSize(Integer loopSize) {
        this.loopSize = loopSize;
    }
}
