package cn.caijiajia.loancore.repository.dto;

import cn.caijiajia.loancore.dal.dao.domain.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 订单查询相关业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/22
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LoanQueryDTO {

    /**
     * 借据定义
     */
    private Map<String, LoanDefDO> loanDefMap;

    /**
     * 借据注册
     */
    private List<LoanRegDO> loanRegList;

    /**
     * 借据扩展
     */
    private Map<String, LoanExtDO> loanExtMap;

    /**
     * 借据标签
     */
    private Map<String, LoanTagDO> loanTagMap;

    /**
     * 借据信息
     */
    private Map<String, LoanDO> loanMap;

    /**
     * 借据分期列表
     */
    private Map<String, List<TermDO>> termListMap;

    /**
     * 借据分期扩展列表
     */
    private Map<String, List<TermExtDO>> termExtListMap;

    /**
     * 借据分期标签列表
     */
    private Map<String, List<TermTagDO>> termTagListMap;
    /**
     * 子借据信息
     */
    private Map<String, List<SubLoanDO>> subLoanMap;
    /**
     * 子分期信息
     */
    private Map<String, List<SubTermDO>> subTermMap;

}
