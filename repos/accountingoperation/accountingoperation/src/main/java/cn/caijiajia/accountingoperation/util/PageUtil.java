package cn.caijiajia.accountingoperation.util;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * @author : wangzhicheng
 * @create 2023/2/21 4:59 PM
 */
public class PageUtil {
    public PageUtil() {
    }

    public static <T> PageInfo<T> getPageInfo(int currentPage, int pageSize, List<T> list) {
        int total = list.size();
        if (total > pageSize) {
            int toIndex = pageSize * currentPage;
            if (toIndex > total) {
                toIndex = total;
            }

            list = list.subList(pageSize * (currentPage - 1), toIndex);
        }

        Page<T> page = new Page(currentPage, pageSize);
        page.addAll(list);
        page.setPages((total + pageSize - 1) / pageSize);
        page.setTotal((long)total);
        PageInfo<T> pageInfo = new PageInfo(page);
        return pageInfo;
    }
}
