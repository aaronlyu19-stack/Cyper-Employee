package cn.caijiajia.fundcore.service.reconv2.verifier;

import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreLendReconContext;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.FundReconDifLog;
import cn.caijiajia.fundrecon.bo.reconv2.LendReconBo;
import cn.caijiajia.fundrecon.constant.FileReconConstant;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author MJC
 * @create 2022/7/27
 * @desc 还款对账 校验数据差异
 **/
@Slf4j
@Service
public class SubLendReconVerifier implements IReconVerifier<FundCoreLendReconContext, LendReconBo> {


    @Autowired
    protected TransLogService transLogService;

    public static final List<String> SUCCESS_STATUS_LIST = Lists.newArrayList(StageOrderStatus.LENDING.toString(), StageOrderStatus.PAY_OFF.toString());


    @Override
    public FundReconDifLog contrast(FundCoreLendReconContext context, LendReconBo reconBo) {
        SubLoanReceipt subLoanReceipt = context.getSubLoanReceipt();
        if (ReconResultStatus.SUCCESS.name().equals(subLoanReceipt.getReconStatus())) {
            log.warn("标准化放款对账，已对账,{}", JSON.toJSONString(reconBo));
            return buildBankDataError(subLoanReceipt, reconBo);
        }

        // pair 返回比较的金额 和 状态
        Pair<Integer, Boolean> integerBooleanPair = checkDif(subLoanReceipt, reconBo);

        return buildDif(subLoanReceipt, reconBo, integerBooleanPair);
    }

    /**
     * 记录差异数据
     * @param subLoanReceipt
     * @param reconBo
     * @param difPair
     * @return
     */
    private FundReconDifLog buildDif(SubLoanReceipt subLoanReceipt, LendReconBo reconBo, Pair<Integer, Boolean> difPair) {
        // 如果没有差异，则不记录
        if (difPair.getLeft() == 0 && difPair.getRight()) {
            return null;
        }

        FundReconDifLog fundReconDifLog = new FundReconDifLog();
        fundReconDifLog.setLoanReceiptNo(reconBo.getSubLoanReceiptNo());
        fundReconDifLog.setHbStageOrderNo(subLoanReceipt.getStageOrderNo());
        fundReconDifLog.setBankOriginalData(JSON.toJSONString(reconBo));
        fundReconDifLog.setHbOriginalData(JSON.toJSONString(subLoanReceipt));
        fundReconDifLog.setOrderDate(reconBo.getTransDate());
        fundReconDifLog.setReconDifAmount(difPair.getLeft());
        if (difPair.getLeft() > 0) {
            fundReconDifLog.setType(ReconDifType.AMOUNT_DIF);
        }
        if (!difPair.getRight()) {
            fundReconDifLog.setType(ReconDifType.STATUS_DIF);
        }

        if (difPair.getLeft() > 0 && !difPair.getRight()) {
            fundReconDifLog.setType(ReconDifType.AMOUNT_AND_STATUS_DIF);
        }
        return fundReconDifLog;
    }

    private FundReconDifLog buildBankDataError(SubLoanReceipt subLoanReceipt, LendReconBo reconBo) {
        FundReconDifLog fundReconDifLog = new FundReconDifLog();
        fundReconDifLog.setLoanReceiptNo(reconBo.getSubLoanReceiptNo());
        fundReconDifLog.setHbStageOrderNo(subLoanReceipt.getStageOrderNo());
        fundReconDifLog.setType(ReconDifType.BANK_DATA_ERROR);
        fundReconDifLog.setBankOriginalData(JSON.toJSONString(reconBo));
        fundReconDifLog.setHbOriginalData(JSON.toJSONString(subLoanReceipt));
        fundReconDifLog.setOrderDate(reconBo.getReconDate());
        return fundReconDifLog;
    }


    /**
     * 比对金额 和 状态
     * @param subLoanReceipt 从业务表中查询的子借据
     * @param reconBo 对账原始数据
     * @return 金额差异 和 状态差异
     */
    private Pair<Integer, Boolean> checkDif(SubLoanReceipt subLoanReceipt, LendReconBo reconBo) {
        int difAmount = Math.abs(IntegerMathUtil.minus(reconBo.getFundPrincipal(), subLoanReceipt.getSubFundLoanAmount()));

        boolean hbSuccess = SUCCESS_STATUS_LIST.contains(subLoanReceipt.getHbStatus());
        boolean bankSuccess = null != reconBo.getTransDate();

        return Pair.of(difAmount, hbSuccess == bankSuccess);
    }


    @Override
    public boolean support(FileReconContext context) {
        return FileReconConstant.JOINT_LOAN_ORDER_SUB.equals(context.getJointLoanOrderType()) && Objects.equals(ReconFileType.LEND, context.getReconType());
    }

    @Override
    public int orderBy() {
        return Level.MIDDLE_LEVEL.getLevel();
    }
}
