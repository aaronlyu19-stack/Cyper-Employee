package cn.caijiajia.fundcore.service.reconv2.verifier;

import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreLendReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.FundReconDifLog;
import cn.caijiajia.fundrecon.bo.reconv2.LendReconBo;
import cn.caijiajia.fundrecon.domain.fundrecon.LendRecon;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @author MJC
 * @create 2022/7/27
 * @desc 还款对账 校验数据差异
 **/
@Slf4j
@Service
public class LendReconVerifier implements IReconVerifier<FundCoreLendReconContext, LendReconBo> {


    @Autowired
    protected TransLogService transLogService;

    public static final List<String> SUCCESS_STATUS_LIST = Lists.newArrayList(StageOrderStatus.LENDING.toString(), StageOrderStatus.PAY_OFF.toString());


    @Override
    public FundReconDifLog contrast(FundCoreLendReconContext context, LendReconBo reconBo) {
        StageOrder stageOrder = context.getStageOrder();
        if (ReconResultStatus.SUCCESS.name().equals(stageOrder.getReconState())) {
            log.warn("标准化放款对账，已对账,{}", JSON.toJSONString(reconBo));
            return buildBankDataError(stageOrder, reconBo);
        }

        Pair<Integer, Boolean> integerBooleanPair = checkDif(stageOrder, reconBo);

        return buildDif(stageOrder, reconBo, integerBooleanPair);
    }

    private FundReconDifLog buildDif(StageOrder stageOrder, LendReconBo reconBo, Pair<Integer, Boolean> difPair) {
        if (difPair.getLeft() == 0 && difPair.getRight()) {
            return null;
        }

        FundReconDifLog fundReconDifLog = new FundReconDifLog();
        fundReconDifLog.setLoanReceiptNo(reconBo.getBankTransNo());
        fundReconDifLog.setHbStageOrderNo(stageOrder.getStageOrderNo());
        fundReconDifLog.setBankOriginalData(JSON.toJSONString(reconBo));
        fundReconDifLog.setHbOriginalData(JSON.toJSONString(stageOrder));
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

    private FundReconDifLog buildBankDataError(StageOrder stageOrder, LendReconBo reconBo) {
        FundReconDifLog fundReconDifLog = new FundReconDifLog();
        fundReconDifLog.setLoanReceiptNo(reconBo.getBankTransNo());
        fundReconDifLog.setHbStageOrderNo(stageOrder.getStageOrderNo());
        fundReconDifLog.setType(ReconDifType.BANK_DATA_ERROR);
        fundReconDifLog.setBankOriginalData(JSON.toJSONString(reconBo));
        fundReconDifLog.setHbOriginalData(JSON.toJSONString(stageOrder));
        fundReconDifLog.setOrderDate(reconBo.getReconDate());
        return fundReconDifLog;
    }


    private Pair<Integer, Boolean> checkDif(StageOrder stageOrder, LendReconBo reconBo) {
        int difAmount = Math.abs(IntegerMathUtil.minus(reconBo.getTransPrincipal(), stageOrder.getAmount()));

        boolean hbSuccess = SUCCESS_STATUS_LIST.contains(stageOrder.getHbStatus());
        boolean bankSuccess = null != reconBo.getTransDate();

        return Pair.of(difAmount, hbSuccess == bankSuccess);
    }


    @Override
    public boolean support(FileReconContext context) {
        return Arrays.asList(ReconFileType.LEND).contains(context.getReconType());
    }

    @Override
    public int orderBy() {
        return Level.BASIC_LEVEL.getLevel();
    }
}
