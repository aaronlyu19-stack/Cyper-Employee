package cn.caijiajia.paymentengine.util;

import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.github.pagehelper.PageInfo;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/08 15:14
 */
public class RepayPagingUtils {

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
