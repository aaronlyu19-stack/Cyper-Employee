package cn.caijiajia.payment.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageInfoResp {

    /**
     * 当前页
     */
    private int currentPage;

    /**
     * 每页数据量
     */
    private int pageSize;

    /**
     * 总页数
     */
    private int pages;

    /**
     * 总记录数
     */
    private long total;

    /**
     * 是否有下一页
     */
    private boolean hasNextPage;

}
