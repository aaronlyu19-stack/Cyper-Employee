package cn.caijiajia.fundcore.service.reconv2;

import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreLendReconContext;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubLoanReceiptService;
import cn.caijiajia.fundcore.service.reconv2.verifier.ReconVerifierFactory;
import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.FundReconDifLog;
import cn.caijiajia.fundrecon.bo.reconv2.LendReconBo;
import cn.caijiajia.fundrecon.bo.reconv2.LendReconLineContext;
import cn.caijiajia.fundrecon.constant.FileReconConstant;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import cn.caijiajia.fundrecon.service.reconv2.reconhandler.biz.BaseLendReconBizHandler;
import cn.caijiajia.fundrecon.service.reconv2.service.SubFundLendReconService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author MJC
 * @create 2022/7/27
 * @desc 放款对账处理器
 **/
@Slf4j
@Service
public class SubLendReconBizHandler extends BaseLendReconBizHandler<FundCoreLendReconContext> {


    @Autowired
    protected SubLoanReceiptService subLoanReceiptService;
    @Autowired
    protected ReconVerifierFactory reconVerifierFactory;
    @Autowired
    protected ClearingConfigs clearingConfigs;

    @Autowired
    private CommReconService commReconService;

    @Autowired
    private SubFundLendReconService subFundLendReconService;

    /**
     * 上下文数据准备
     *
     * @param context
     * @param lineContext
     * @return
     */
    @Override
    public FundCoreLendReconContext before(FileReconContext context, LendReconLineContext lineContext) {
        LendReconBo reconBo = lineContext.getReconLine();
        FundCoreLendReconContext reconContext = new FundCoreLendReconContext();
        reconContext.setBank(context.getBank());
        reconContext.setAssetId(context.getAssetId());
        SubLoanReceipt subLoanReceipt = commReconService.getSubLoanReceipt(reconBo.getSubAssetId(), reconBo.getSubLoanReceiptNo());
        if (subLoanReceipt == null) {
            return reconContext;
        }

        reconContext.setSubLoanReceipt(subLoanReceipt);
        return reconContext;
    }

    /**
     * 差异比对
     *
     * @param pair
     * @param lineContext
     * @return
     */
    @Override
    public FundReconDifLog contrast(Pair<FileReconContext, FundCoreLendReconContext> pair, LendReconLineContext lineContext) {
        LendReconBo reconBo = lineContext.getReconLine();
        FundReconDifLog fundReconDifLog = new FundReconDifLog();
        FundCoreLendReconContext right = pair.getRight();
        if (right.getSubLoanReceipt() == null) {
            fundReconDifLog.setLoanReceiptNo(reconBo.getBankTransNo());
            fundReconDifLog.setType(ReconDifType.HB_SINGLE_OUT);
            fundReconDifLog.setOrderDate(reconBo.getReconDate());
            return fundReconDifLog;
        }

        // 由于子借据放款没有子资方，需要手动设置
        reconBo.setSubFund(right.getSubLoanReceipt().getSubFund());
        log.info("标准化对账此处的assetId值为,{}", reconBo.getAssetId());
        fundReconDifLog = reconVerifierFactory.findVerifier(pair.getLeft()).contrast(right, reconBo);
        log.info("标准化放款对账，输出差异,{}", JSON.toJSONString(fundReconDifLog));
        return fundReconDifLog;
    }

    @Override
    protected void updateBizData(FundCoreLendReconContext right, FundReconDifLog difLog) {
        if (right.getSubLoanReceipt() == null) {
            return;
        }
        SubLoanReceipt subLoanReceipt = right.getSubLoanReceipt();
        if (difLog != null) {
            subLoanReceiptService.updateLendReconResult(subLoanReceipt.getSubLoanReceiptNo(), subLoanReceipt.getSubAssetId(), ReconResultStatus.FAIL);
        } else {
            subLoanReceiptService.updateLendReconResult(subLoanReceipt.getSubLoanReceiptNo(), subLoanReceipt.getSubAssetId(), ReconResultStatus.SUCCESS);
        }
    }

    @Override
    protected void updateReconLine(FileReconContext context, FundReconDifLog difLog, LendReconLineContext lineContext) {
        subFundLendReconService.updateReconDone(difLog, lineContext.getReconLine());
    }

    /**
     * finally块中调用，目前用于解除分布式锁
     *
     * @param pair
     */
    @Override
    public void after(Pair<FileReconContext, FundCoreLendReconContext> pair,FundReconDifLog difLog,LendReconLineContext lineContext) {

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