package cn.caijiajia.payment.common.bo.input;

import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.req.paging.BasePagingWithTimeReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wuxiaoxing
 * @date 2019-05-08 10:44
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SignLogInput extends BasePagingWithTimeReq {
    /**
     * uid
     */
    private String uid;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 协议验卡类型
     */
    private SignCardTypeEnum type;

    /**
     * 排序字段
     */
    private String orderColumn;

    /**
     * 排序顺序
     */
    private String sort;

}
