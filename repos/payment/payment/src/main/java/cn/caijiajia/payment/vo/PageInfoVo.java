package cn.caijiajia.payment.vo;

import java.util.List;

/**
 * Created by LiLinZhi
 * Date: 17/9/28
 * Time: 下午12:12
 * Version: 1.0
 */
public class PageInfoVo<T> {

    private long total;
    private List<T> list;

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }
}
