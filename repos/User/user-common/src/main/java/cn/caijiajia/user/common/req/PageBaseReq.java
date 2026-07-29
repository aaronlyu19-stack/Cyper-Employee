package cn.caijiajia.user.common.req;

import lombok.Data;

/**
 * @author gaolong
 * @date 2020/2/26
 */
@Data
public class PageBaseReq {

    private int pageNum = 1;

    private int pageSize = 10;

}
