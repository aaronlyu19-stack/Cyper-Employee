package cn.caijiajia.loancore.repository.dto;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;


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
@Accessors(chain = true)
public class LoanInfoQueryResult {

    /**
     * 总条数
     */
    private Integer totalCount;
    /**
     * 按条件查询分页数据
     */
    private LoanQueryDTO loanQueryDTO;

}
