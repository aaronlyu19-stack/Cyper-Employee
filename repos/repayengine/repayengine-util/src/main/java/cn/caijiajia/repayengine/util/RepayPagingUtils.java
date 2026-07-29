package cn.caijiajia.repayengine.util;

/**
 * @desc：TODO
 * @date：2019-07-20 16:20
 * @author：lujie
 */

import cn.caijiajia.repayengine.domain.base.BasePagingWithTimeDef;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang.StringUtils;

import java.util.function.Consumer;

/**
 * 前端分页相关工具
 *
 * @author liMingLiang
 * @date 2019-04-14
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

    public static void calcOrder(Consumer<String> consumer, BasePagingWithTimeDef.Order order,String orderParam) {
        if(StringUtils.isBlank(orderParam)){
            orderParam = "create_at";
        }
        if (order == BasePagingWithTimeDef.Order.ASC) {
            consumer.accept(orderParam + " ASC");
        } else {
            consumer.accept(orderParam + " DESC");
        }
    }
}