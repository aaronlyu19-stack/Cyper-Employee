package cn.sunline.cls.own.facility.query.resp;

import cn.sunline.cls.own.facility.query.bo.ClsLoanInfo;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 通用订单查询响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/11
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanInfoQueryResp implements Serializable {

    private static final long serialVersionUID = 7322138553671246813L;
    /**
     * 订单条数
     */
    private long loanCount;
    /**
     * 订单数据
     */
    private List<ClsLoanInfo> clsLoanInfos;

}
