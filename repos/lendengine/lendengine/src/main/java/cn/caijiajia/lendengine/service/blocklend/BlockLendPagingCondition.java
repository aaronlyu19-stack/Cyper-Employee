package cn.caijiajia.lendengine.service.blocklend;

import cn.caijiajia.lendengine.common.bo.paging.PagingCond;
import cn.caijiajia.lendengine.constant.BlockHandleType;
import lombok.Data;
import org.joda.time.DateTime;

import java.util.Date;

/**
 * @author : wangtingting
 * @version V1.0
 * @Project: lendengine-parent
 * @Package cn.caijiajia.lendengine.service.blocklend
 * @Description: 异常订单查询条件
 * @date Date : 2018年07月12日 下午5:01
 */

@Data
public class BlockLendPagingCondition extends PagingCond {
    /**
     * 放款方
     */
    private String assetBank;

    /**
     * 放款渠道来源
     */
    private String lendSource;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 创建起始日期
     */
    private Date createBegin;

    /**
     * 创建起止日期
     */
    private Date createEnd;

    /**
     * 异常借款处理类型
     */
    private String handleType;
}
