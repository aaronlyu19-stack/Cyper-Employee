package cn.caijiajia.loancore.repository.dto;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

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
@ToString
public class LoanInfoQueryParam {

    /**
     * 客户编号
     */
    private String uid;
    /**
     * 借据编号
     */
    private List<String> billNoList;
    /**
     * 订单状态
     * 订单状态 N|正常 O|已逾期 C|代偿结清 T|已终止 W|已核销 S|已结清 R|撤单退汇 A|退货结清 F|失败 P|处理中
     */
    private List<String> loanStatusList;
    /**
     * 外部业务订单号
     */
    private String exBizOrderId;
    /**
     * 当前页
     */
    private Integer pageNo = 1;
    /**
     * 每页条数
     */
    private Integer pageSize = 10;

}
