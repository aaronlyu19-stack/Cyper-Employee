package cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @description: 还享花人工扣款查询-返回对象
 * @author: xiajiyun
 * @createDate: 2021-12-06 5:23 下午
 */
@Data
public class EnjoyQueryAllResp implements Serializable {

    private static final long serialVersionUID = -1621063411967266865L;

    private String uid;

    /**
     * 查询结果
     */
    private List<EnjoyQueryResp> list;

}
