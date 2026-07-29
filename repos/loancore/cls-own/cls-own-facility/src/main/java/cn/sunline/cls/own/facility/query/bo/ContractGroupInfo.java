package cn.sunline.cls.own.facility.query.bo;

import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.param.def.Product;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 合同数据构建对象
 * 按合同分组订单数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/14
 */
@Getter
@Setter
public class ContractGroupInfo {

    /**
     * 查询范围
     */
    private QueryRange range;
    /**
     * 业务时间
     */
    private Date processDate;
    /**
     * 产品数据
     */
    private Map<String, Product> productAll;
    /**
     * 合同
     */
    private ClsLoanAcct contr;
    /**
     * 合同下订单
     */
    private List<ClsLoan> clsLoanList;
    /**
     * 合同下订单标签
     */
    private Map<String, ClsLoanTag> loanTagMap;
    /**
     * 合同下订单扩展数据
     */
    private Map<String, ClsLoanExt> loanExtMap;
    /**
     * 合同下订单费用明细
     */
    private Map<String, List<ClsLoanFeeDef>> loanFeeDefMap;
    /**
     * 合同下订单分期
     */
    private Map<String, List<ClsTerm>> termMap;
    /**
     * 合同下订单分期标签
     */
    private Map<String, ClsTermTag> termTagMap;
    /**
     * 合同下订单分期费用信息
     */
    private Map<String, List<ClsTermFee>> termFeeMap;
    /**
     * 合同下订单分期扩展数据
     */
    private Map<String, ClsTermExt> termExtMap;
    /**
     * 是否可还款
     */
    private String canRepay;
    /**
     * 协商还款流水数据
     */
    private Map<String, List<ClsNegotiateFlow>> negotiateFlowMap;
}
