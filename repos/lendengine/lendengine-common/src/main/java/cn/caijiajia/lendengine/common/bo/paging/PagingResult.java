package cn.caijiajia.lendengine.common.bo.paging;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/7/11 15:13
 * @Description:
 */
@Data
public class PagingResult<T> extends Paging {
    private int pageCount = 0;
    private long recordCount = 0;
    private boolean hasMore = false;
    private List<T> records = new ArrayList();
}
