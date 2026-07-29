package cn.sunline.cls.own.facility.query.req;


import cn.sunline.cls.own.facility.query.constant.QueryRange;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 通用订单查询请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/17
 */
@Getter
@Setter
public class LoanInfoQueryReq implements Serializable {

    private static final long serialVersionUID = -2638260762454756654L;
    /**
     * 客户编号
     */
    private String uid;
    /**
     * 借据编号
     */
    private List<String> billNos;

    /**
     * 对客订单编号
     */
    private List<String> cusOrderNos;
    /**
     * 订单路由银行
     */
    private List<String> banks;
    /**
     * 业务类型
     */
    private List<String> businessTypes;
    /**
     * 订单状态
     * 订单状态 N|正常 O|已逾期 C|代偿结清 T|已终止 W|已核销 S|已结清 R|撤单退汇|A|退货结清|F|失败P|处理中
     */
    private List<String> statuses;
    /**
     * 外部业务订单号
     */
    private String exBizOrderId;
    /**
     * 订单渠道
     */
    private String channel;
    /**
     * 产品组编码
     */
    private List<String> productGroupCd;
    /**
     * 查询范围
     */
    private QueryRange queryRange;
    /**
     * 扩展字段
     */
    private String extendField;

}
