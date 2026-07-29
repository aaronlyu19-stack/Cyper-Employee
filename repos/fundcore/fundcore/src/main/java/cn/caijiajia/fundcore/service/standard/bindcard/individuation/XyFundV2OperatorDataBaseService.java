package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.enums.FirstLoanTagEnum;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 小赢卡贷（新）扩展处理类
 * @author liangboran
 */
@Slf4j
@Service
public class XyFundV2OperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private StageOrderMapper stageOrderMapper;

    @Autowired
    private StageService stageService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private AccountLimitQueryService accountLimitQueryService;

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        try {
            // 1. 小赢卡贷（新）授信成功后，通过账户汇总信息接口更新额度信息
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            accountLimitQueryService.getAccountInfo(creditInfo);
        } catch (Exception e) {
            log.warn("小赢卡贷（新）授信成功后更新额度信息异常，uid={}", uid, e);
        }
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String stageOrderNo = lendForm.getStageOrderNo();
        this.pasteFirstLoanTag(uid, stageOrderNo);
    }

    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.TRUE);

    }

    @Override
    public String getBank() {
        return BankEnum.XYFUNDV2.name();
    }

    /**
     * 赋值订单表的首复借标签
     * 小赢循环额度的首复借标签以我方口径为准
     * 首复借by客户+机构维度判断，需同时判断循环额度和单笔单批2个bank下的借款情况
     * 客户在单笔单批（XYFUND）放款成功，再来循环额度（XYFUNDV2）产品下也放款成功，为复借
     * 客户在单笔单批无放款成功记录，在循环额度下首次借款成功，为首借；后续借款为复借
     * 总结：两个bank下均无放款成功记录为首借，否则为复借
     * @param uid 用户id
     * @param stageOrderNo 本次放款成功的订单号
     */
    private void pasteFirstLoanTag(String uid, String stageOrderNo) {
        String lock = String.join(":", "firstLoanTag", BankEnum.XYFUNDV2.name(), uid);
        List<String> fundList= Arrays.asList(BankEnum.XYFUND.name(), BankEnum.XYFUNDV2.name());
        distributedLock.lock(lock);
        try {
            StageOrderExample stageOrderExample = new StageOrderExample();
            stageOrderExample.createCriteria()
                    .andFundStatusIn(Arrays.asList(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.PAY_OFF.name()))
                    .andUidEqualTo(uid)
                    .andFundIn(fundList);
            stageOrderExample.setOrderByClause("created_at desc");
            List<StageOrder> stageOrders = stageOrderMapper.selectByExample(stageOrderExample);
            if (CollectionUtils.isEmpty(stageOrders)) {
                log.warn("小赢卡贷（新）放款后赋值订单首复借标签失败，未查询到该用户下放款成功的订单，uid={}，本次订单号={}", uid, stageOrderNo);
                return;
            }
            if (stageOrders.size() > 1) {
                this.stageService.updateFirstLoanTagByStageOrderNo(stageOrderNo, FirstLoanTagEnum.NOT_FIRST_LOAN.getCode());
                return;
            }
            if (stageOrders.get(0).getStageOrderNo().equals(stageOrderNo)) {
                this.stageService.updateFirstLoanTagByStageOrderNo(stageOrderNo, FirstLoanTagEnum.FIRST_LOAN.getCode());
                return;
            }
            if (StringUtils.isNotBlank(stageOrders.get(0).getFirstLoanTag())) {
                log.warn("小赢卡贷（新）放款后赋值订单异常，查询到该用户下只有一笔订单，但单号不符，打复借标志，uid={}，本次订单号={}，已有订单号={}", uid, stageOrderNo, stageOrders.get(0).getStageOrderNo());
                this.stageService.updateFirstLoanTagByStageOrderNo(stageOrderNo, FirstLoanTagEnum.NOT_FIRST_LOAN.getCode());
            }
        } catch (Exception e) {
            log.warn("小赢卡贷（新）放款后订单打首复借标志异常，uid={}，订单号={}", uid, stageOrderNo, e);
        } finally {
            distributedLock.unlock(lock);
        }
    }
}
