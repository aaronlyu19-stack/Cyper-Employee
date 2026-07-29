package cn.caijiajia.payment.util;

import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.github.pagehelper.PageInfo;

/**
 * @version 1.0.0
 * @date 2021/11/6
 */
public class PagingUtil {
    public static <T> PagingResult<T> convertToPagingResult(PageInfo<T> pageInfo) {
        PagingResult<T> pagingResult = new PagingResult<>();
        pagingResult.setPage(pageInfo.getPageNum());
        pagingResult.setPageSize(pageInfo.getPageSize());
        pagingResult.setPageCount(pageInfo.getPages());
        pagingResult.setRecordCount(pageInfo.getTotal());
        pagingResult.setHasMore(pageInfo.isHasNextPage());
        pagingResult.setRecords(pageInfo.getList());
        return pagingResult;
    }
}
