package cn.caijiajia.fundcore.service.focusloan;

import cn.caijiajia.bankgateway.common.req.focusloan.CreditForm;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditQueryReq;
import cn.caijiajia.bankgateway.common.resp.focusloan.CreditResp;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 小贷多主体 service层
 *
 * @author 黄士民
 * @date 2024/8/20 20:02
 */
@Slf4j
@Service
public class FocusLoanService {

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private Configs configs;
    @Autowired
    private FocusLoanFactory focusLoanFactory;

    public static final String CREDIT_INDEX = "credit:%s:%s:%s";
    public static final String FOCUS_LOAN_GRAY_FLAG = "focusLoanGrayFlag";

    /**
     * 小贷授信提交接口，上游由creditcore调用，资金by案件号幂等
     * 贷前：
     * 案件号存在，直接返回
     * 不存在，走小贷授信
     * 贷中：
     * 案件号存在，走fbp借款，有结果后返回
     * 不存在，先走授信，在走fbp借款，再返回
     *
     * @param creditForm 请求参数
     * @return CreditResp
     */
    @Transactional(rollbackFor = Exception.class)
    public CreditResp submitCredit(CreditForm creditForm) {
        // 异步流程key
        String key = String.format(CREDIT_INDEX, creditForm.getChannel(), creditForm.getUid(), creditForm.getBizSerial());
        try {
            // 是否走同步流程
            boolean synCredit = isSynCredit(creditForm.getUid());
            distributedLock.lock(key);
            AbstractFocusLoanService focusLoanService = focusLoanFactory.findFocusLoanService(creditForm.getCreditScene());
            return synCredit ? focusLoanService.handlerSynCredit(creditForm) : focusLoanService.handlerCredit(creditForm);
        } catch (Exception e) {
            log.warn("流水号{},提交授信异常", creditForm.getBizSerial(), e);
            // 返回提交失败，上游可重试
            return CreditResp.builder()
                    .creditStatus(CreditPortraitStatusEnum.FAIL.name())
                    .message(e.getMessage())
                    .build();
        } finally {
            distributedLock.unlock(key);
        }
    }
    /**
     * 查询提审记录
     *
     * @param req 请求参数
     * @return
     */
    public CreditResp queryCredit(CreditQueryReq req) {
        String creditScene = StringUtils.isNotBlank(req.getCreditScene()) ? req.getCreditScene() : findCreditScene(req);
        AbstractFocusLoanService focusLoan = focusLoanFactory.findFocusLoanService(creditScene);
        return focusLoan.queryCredit(req);
    }

    /**
     * 查询授信场景
     *
     * @param req
     * @return
     */
    private String findCreditScene(CreditQueryReq req) {
        CreditPortraitWithBLOBs creditPortrait = creditPortraitService.queryCreditPortraitByBizSerial(req.getBizSerial());
        if (creditPortrait != null) {
            CreditPortraitResult creditPortraitResult = JSONObject.parseObject(creditPortrait.getRespInfo(), CreditPortraitResult.class);
            return creditPortraitResult.getCreditScene();
        }
        return null;
    }

    /**
     * 是否同步授信
     *
     * @param uid uid
     * @return boolean
     */
    public boolean isSynCredit(String uid) {
        try {
            Map<String, JSONObject> grayMap = configs.getBusinessGrayBanks();
            if (grayMap == null || !grayMap.containsKey(FOCUS_LOAN_GRAY_FLAG)) {
                return false;
            }
            JSONObject grayObject = grayMap.get(FOCUS_LOAN_GRAY_FLAG);
            if (grayObject.containsKey(BankEnum.FOCUS_LOAN_XD.name())) {
                // 获取uid 前缀
                List<String> uidPrefix = grayObject.getJSONArray(BankEnum.FOCUS_LOAN_XD.name()).toJavaList(String.class);
                // uid为空，或者匹配上，在灰度内
                return CollectionUtils.isEmpty(uidPrefix) || uidPrefix.stream().anyMatch(v -> uid.indexOf(v) == 0);
            }
        } catch (Exception e) {
            log.warn("获取小贷同步流程灰度标识失败！原因:【{}】", e.getMessage());
        }
        return false;
    }
}
