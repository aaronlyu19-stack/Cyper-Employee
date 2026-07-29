package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.loancore.common.type.GuaranteeModelEnum;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.PaidOutType;
import cn.caijiajia.loancore.component.bo.common.GuaranteeModelMappingBO;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.dal.dao.IGuaranteeBankInfoDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 借据管理员
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/27
 */
@Component
public class LoanFundManager {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private ConfigsProxy configs;
    /**
     * 设置担保相关信息
     *
     * @param loanBO     借据业务对象
     * @param lendConfig 借款配置
     * @param loan       借据对象
     */
    public void fillGuaranteeInfo(LoanBO loanBO, LendConfig lendConfig, LoanFundDO loan) {
        // 主担保公司
        loan.setGuaranteeCompanyCode(loanBO.getGuaranteeCompany());
        final IGuaranteeBankInfoDao guaranteeBankInfoDao = daoFactory.getDao(IGuaranteeBankInfoDao.class);
        final GuaranteeModelEnum guaranteeModelEnum = GuaranteeModelEnum.valueFrom(lendConfig.getGuaranteeType());
        if (guaranteeModelEnum != null) {
            // 担保模式
            loan.setGuaranteeModel(guaranteeModelEnum);
            final GuaranteeBankInfoDO guaranteeBankInfo = guaranteeBankInfoDao.findGuaranteeBankInfo(loanBO.getBank(), loanBO.getAssetId(), guaranteeModelEnum);
            if (guaranteeBankInfo != null) {
                // 担保类型编码
                loan.setGuaranteeCode(guaranteeBankInfo.getGuaranteeCode());
                // 反担保
                loan.setReverseGuarantee(guaranteeBankInfo.getReverseGuarantee());
                loan.setReverseGuaranteeCompany(guaranteeBankInfo.getReverseGuaranteeCompany());
                // 再担保
                loan.setAgainGuarantee(guaranteeBankInfo.getAgainGuarantee());
                loan.setAgainGuaranteeCompany(guaranteeBankInfo.getAgainGuaranteeCompany());
                // 再反担保
                loan.setAgainReverseGuarantee(guaranteeBankInfo.getAgainReverseGuarantee());
                loan.setAgainReverseGuaranteeCompany(guaranteeBankInfo.getAgainReverseGuaranteeCompany());
                // 助贷主体,上游没传从担保信息中取
                if (StringUtils.isBlank(loan.getCollaborativeEntity())) {
                    loan.setCollaborativeEntity(guaranteeBankInfo.getCollaborativeEntity());
                }
            }
        }
    }


    /**
     * 新建订单
     *
     * @param fundOrder  资金借据交易管理
     * @param loan       借款对象
     * @param lendConfig 借款配置
     * @return 借据对象
     */
    public LoanFundDO newLoanFund(OrderFundDO fundOrder, LoanBO loan, LendConfig lendConfig) {
        return new LoanFundDO()
                .setOrg(fundOrder.getOrg())
                .setBillNo(fundOrder.getBillNo())
                .setOutBillNo(loan.getOutBillNo())
                .setLoanReceiptNo(loan.getFundBillNo())
                .setUid(fundOrder.getUid())
                .setExBizOrderId(fundOrder.getExtBizOrderId())
                .setProductCd(fundOrder.getProductCd())
                .setBank(loan.getBank())
                .setAssetId(loan.getAssetId())
                .setChannel(loan.getChannel())
                .setLoanTerm(loan.getLoanTerm())
                .setLoanPrin(loan.getWithdrawAmt())
                .setWithdrawDate(loan.getWithdrawDate())
                .setLoanStatus(LoanStatus.N)
                .setCollaborativeEntity(loan.getCollaborativeEntity())
                .setIntRate(loan.getRiskIntRate())
                .setFundCostIntRate(lendConfig.getGuaranteeFeeTangent())
                .setRealFundCostIntRate(loan.getRealFundCostIntRate())
                .setPurpose(loan.getLendPurpose())
                .setIsJointLoan(ObjectUtils.defaultIfNull(loan.getJointLoan(), Indicator.N))
                .setBankCardId(loan.getBankCardId())
                .setRepayMethodParameterNo(lendConfig.getRepayMethodParameterNo())
                .setStmtRepayDateParameterNo(lendConfig.getStmtRepayDateParameterNo())
                .setMappingRepayDateParameterNo(lendConfig.getMappingRepayDateParameterNo())
                .setAdjustRepayDateParameterNo(lendConfig.getAdjustRepayDateParameterNo())
                .setGuaranteeParameterNo(lendConfig.getGuaranteeParameterNo())
                .setDoubleGuaranteeParameterNo(lendConfig.getDoubleGuaranteeParameterNo())
                .setPenParameterNo(lendConfig.getPenParameterNo())
                .setRateParameterNo(lendConfig.getRateParameterNo())
                .setFreeRepayParameterNo(lendConfig.getFreeRepayParameterNo())
                ;

    }

    /**
     * 订单统计
     *
     * @param loanFund     资金借据
     * @param termFundList 资金分期列表
     */
    public void statLoanFund(LoanFundDO loanFund, List<TermFundDO> termFundList) {
        // 逾期统计
        this.statLoanFundOverdue(loanFund, termFundList);
        // 结清统计
        this.statLoanFundPayoff(loanFund, termFundList);
    }

    /**
     * 订单结清统计
     *
     * @param loanFund     资金借据
     * @param termFundList 资金分期列表
     */
    public void statLoanFundPayoff(LoanFundDO loanFund, List<TermFundDO> termFundList) {
        // 订单结清
        final boolean anyMatch = termFundList.stream().anyMatch(term -> !term.getTermStatus().isEnd());
        if (!anyMatch) {
            loanFund.setLoanStatus(LoanStatus.S);
            // 订单结清时间
            if (loanFund.getPaidOutTime() == null) {
                termFundList.stream().max(Comparator.comparing(TermFundDO::getPaidOutTime)).map(TermFundDO::getPaidOutTime).ifPresent(loanFund::setPaidOutTime);
                if(loanFund.getPaidOutTime() != null) {
                    termFundList.stream().max(Comparator.comparing(TermFundDO::getPmtDueDate)).ifPresent(termDO->{
                        loanFund.setPaidOutType(PaidOutType.computePaidOutType(loanFund.getPaidOutTime().toLocalDate(), termDO.getPmtDueDate()));
                    });
                }
            }
        }
    }

    /**
     * 订单逾期统计
     *
     * @param loanFund     资金借据
     * @param termFundList 资金分期列表
     */
    public void statLoanFundOverdue(LoanFundDO loanFund, List<TermFundDO> termFundList) {
        // 分期逾期金额累计
        int overdueAmt = IntegerUtil.ZERO;
        List<TermFundDO> overdueTermDOList = termFundList.stream().filter(termDO -> termDO.getTermStatus().isOverdue()).collect(Collectors.toList());
        for (TermFundDO term : overdueTermDOList) {
            overdueAmt = IntegerUtil.plus(overdueAmt, term.getUnpaidAmt());
        }
        // 最大逾期天数
        if (overdueAmt > 0) {
            loanFund.setLoanStatus(LoanStatus.O);
        }
        if (overdueAmt == 0 && loanFund.getLoanStatus() == LoanStatus.O) {
            loanFund.setLoanStatus(LoanStatus.N);
        }
    }

}
