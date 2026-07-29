package cn.caijiajia.payment.form;

/**
 * Created by LiLinZhi
 * Date: 17/9/28
 * Time: 上午11:59
 * Version: 1.0
 */
public class PageInfoForm {
    private Integer pageNo = 1;
    private Integer pageSize = 10;

    public Integer getPageNo() {
        return pageNo;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNo = pageNo;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}
