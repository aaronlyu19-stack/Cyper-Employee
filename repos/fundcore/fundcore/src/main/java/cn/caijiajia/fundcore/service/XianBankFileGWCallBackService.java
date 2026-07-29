package cn.caijiajia.fundcore.service;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

/**
 * 西安回调处理代偿文件
 * Created by huangshimin on 2020-09-08.
 */
@Slf4j
@Service
public class XianBankFileGWCallBackService extends FoundConfigGwCallBackService  {

    private static final String D_MARGIN_FILE = "d.xianbank.margin.file";

    private static final String D_LPR_FILE = "d.xianbank.lpr.file";

    @Autowired
    private CommonService commonService;
    @Autowired
    private StageOrderService stageOrderService;
    @Resource(name = "fundcore")
    private RedisClient redisClient;
    @Autowired
    private CreditLimitService creditLimitService;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Override
    protected String getBank() {
        return BankEnum.XIANBANK.name();
    }

    @Override
    public RespCode service(FileGwNotifyReq fileGwNotifyReq) {
        String resultPath = fileGwNotifyReq.getResultPath();

        try {
            DbKeyThreadlocalStore.setBankThreadLocal(getBank());
            String fileStr = commonService.findFileStr(resultPath);
            String interfaceId = fileGwNotifyReq.getInterfaceId();

            switch (interfaceId) {
                case D_MARGIN_FILE:
                    handleMarginFile(fileStr);
                    break;
                case D_LPR_FILE:
                    handleLprFile(fileStr);
                    break;
                default:
            }
        } catch (Exception e) {
            log.warn("西安解析文件失败",e);
            return RespCode.EXCEPT;
        }
        return RespCode.SUCCESS;
    }

    /**
     * 处理LPR文件
     * @param fileStr
     */
    private void handleLprFile(String fileStr) {
        if (StringUtils.isBlank(fileStr)) {
            return;
        }
        LprQueryResult lprQueryResult = new LprQueryResult();
        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                String file = scanner.nextLine();
                if (Strings.isNullOrEmpty(file)){
                    continue;
                }
                List<String> stringList = Splitter.on("@|$").splitToList(file);
                String lprCode = stringList.get(5);
                String publishDate = stringList.get(1);
                publishDate = String.join("-", publishDate.substring(0, 4), publishDate.substring(4, 6), publishDate.substring(6));
                String baseRate = new BigDecimal(stringList.get(8)).divide(new BigDecimal(100)).toString();
                if ("LPR1Y".equals(lprCode)) {
                    lprQueryResult.setBaseRate(baseRate);
                    lprQueryResult.setPublishDate(publishDate);
                } else {
                    lprQueryResult.setFiveBaseRate(baseRate);
                    lprQueryResult.setFivePublishDate(publishDate);
                }
            }
        }
        // 更新redis中lpr信息
        String lprKey = String.join(":", "fundcore", "lprInfo", getBank());
        redisClient.getRedisOps().opsForValue().set(lprKey, JSONObject.toJSONString(lprQueryResult), 365, TimeUnit.DAYS);

        log.info("西安银行LPR利率，在redis中的值:{}", redisClient.get(lprKey));
    }

    /**
     * 处理代偿文件
     * @param fileStr
     */
    private void handleMarginFile(String fileStr) {
        List<JSONObject> marginData = analysisMarginFile(fileStr);
        marginData.forEach(data -> {
            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(data.getString(GwParamKeyConstant.LOAN_NO));
            StagePlan stagePlan = stagePlanService.getStagePlanByStage(order.getStageOrderNo(), data.getInteger("stageNo"));
            if (stagePlan != null) {
                StagePlan plan = new StagePlan();
                plan.setId(stagePlan.getId());
                plan.setIsMargin(true);
                plan.setReconState(ReconResultStatus.SUCCESS.toString());
                plan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                plan.setFundRepaidTime(DateUtils.stringToDate(data.getString("marginDate"), DateStyle.YYYY_MM_DD));
                plan.setActualAmount(MoneyUtil.yuan2Fen(new BigDecimal(data.getString("marginAmt"))));
                stagePlanService.updateByPrimaryKeySelective(plan);
                if (stagePlan.getStageNo().equals(order.getTotalStage()) && StagePlanStatusEnum.LENDING.name().equals(order.getFundStatus())) {
                    StageOrder updateOrder = new StageOrder();
                    updateOrder.setId(order.getId());
                    updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                    updateOrder.setFundRepayTime(DateUtils.stringToDate(data.getString("marginDate"), DateStyle.YYYY_MM_DD));
                    stageOrderService.updateByPrimaryKeySelective(updateOrder);
                }

                // 代偿更新完订单分期表，刷新还款额度
                creditLimitService.updateCreditLimitByEventListener(order.getFund(),order.getUid(), "XianBankFileGWCallBackService", order.getAssetId());

                // 代偿 二清信息变更
                updateClearingMargin(data);

                // 发送代偿消息
                commonService.insertRepayTcCode(data, TradeTypeEnum.COMPENSATE,stagePlan);
            }
        });
    }

    private void updateClearingMargin(JSONObject data) {
        clearingRepayReconAgentAdapter.handleMargin(data,ClearingRepayLabelEnum.COMPENSATORY);

    }

    /**
     * 解析代偿文件
     * @param fileStr
     * @return
     */
    private List<JSONObject> analysisMarginFile(String fileStr) {
        List<JSONObject> marginData = new ArrayList<>();

        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                String file = scanner.nextLine();
                if (Strings.isNullOrEmpty(file)) {
                    continue;
                }
                List<String> stringList = Splitter.on("|&|").splitToList(file);
                // 失败直接跳过
                if ("E".equals(stringList.get(12))) {
                    continue;
                }
                JSONObject marginFile = new JSONObject();
                marginFile.put("loanNo", stringList.get(4));
                marginFile.put("stageNo", stringList.get(5));
                marginFile.put("marginAmt", stringList.get(6));
                marginFile.put("marginDate", stringList.get(11));
                marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, MoneyUtil.yuan2Fen(stringList.get(7)));
                marginFile.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, MoneyUtil.yuan2Fen(stringList.get(8)));
                marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, MoneyUtil.yuan2Fen(stringList.get(9)));
                marginFile.put(ClearingReconConstant.ACTUAL_REPAID_FEE, MoneyUtil.yuan2Fen(stringList.get(10)));
                marginData.add(marginFile);
            }
        }
        return marginData;
    }
}
