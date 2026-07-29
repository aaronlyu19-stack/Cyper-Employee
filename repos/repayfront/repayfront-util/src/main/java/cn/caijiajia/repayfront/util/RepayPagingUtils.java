package cn.caijiajia.repayfront.util;

/**
 * @desc：TODO
 * @date：2019-07-20 16:20
 * @author：lujie
 */

import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;

/**
 * 前端分页相关工具
 *
 * @author liMingLiang
 * @date 2019-04-14
 */
public class RepayPagingUtils {

    private RepayPagingUtils() {
    }

    /**
     * 将PageInfo对象泛型中的Po对象转化为Vo对象
     *
     * @param pageInfoPo PageInfo<Po>对象</>
     * @param <P>        Po类型
     * @param <V>        Vo类型
     */
    public static <P, V> PageInfo<V> convert(PageInfo<P> pageInfoPo) {
        Page<V> page = new Page<>(pageInfoPo.getPageNum(), pageInfoPo.getPageSize());
        page.setTotal(pageInfoPo.getTotal());
        return new PageInfo<>(page);
    }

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
