package cn.caijiajia.payment.mgr.service.account.parsefile.listener;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigDo;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.AccountTransFileSkipDataRowFlagConfig;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportDataSourceEnum;
import cn.caijiajia.payment.common.enums.mgr.account.BankSerialNumberSortEnum;
import cn.caijiajia.payment.common.resp.paymgr.account.ErrorMessageResp;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountTransInfoDo;
import cn.caijiajia.payment.mgr.bo.account.AccountTransInfoFile2DoConvertRule;
import cn.caijiajia.payment.repository.manager.master.IAccountInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountTransInfoRepository;
import cn.caijiajia.payment.util.CollectionUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.math.NumberUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 检查文件内容是否合法
 */
@Slf4j
public class CheckAccountTransInfoListener extends AnalysisEventListener<Map<Integer, String>> {

    private IAccountTransInfoRepository accountTransInfoRepository;

    private IAccountInfoRepository accountInfoRepository;

    /**
     * 错误明细信息
     */
    private List<ErrorMessageResp> errorMessageRespList;

    private List<AccountTransInfoDo> accountTransInfoDoList = Lists.newArrayList();

    /**
     * 解析文件数据，将文件数据转为AccountTransInfoDo
     */
    private AccountTransInfoFile2DoConvertRule accountTransInfoFile2DoConvertRule;

    private PaymentConfigs paymentConfigs;

    public CheckAccountTransInfoListener(IAccountInfoRepository accountInfoRepository, IAccountTransInfoRepository accountTransInfoRepository, List<ErrorMessageResp> errorMessageRespList, AccountTransInfoFile2DoConvertRule accountTransInfoFile2DoConvertRule, PaymentConfigs paymentConfigs) {
        this.accountInfoRepository = accountInfoRepository;
        this.accountTransInfoRepository = accountTransInfoRepository;
        this.errorMessageRespList = errorMessageRespList;
        this.accountTransInfoFile2DoConvertRule = accountTransInfoFile2DoConvertRule;
        this.paymentConfigs = paymentConfigs;
    }

    /**
     * 读取每条数据会执行一次
     *
     * @param rowContentIdxContentMap one row value. Is is same as {@link AnalysisContext#readRowHolder()}
     * @param analysisContext         analysis context
     */
    @Override
    public void invoke(Map<Integer, String> rowContentIdxContentMap, AnalysisContext analysisContext) {
        log.debug("invoke data file rowIndex={}, detail={}", analysisContext.readRowHolder().getRowIndex(), JSONObject.toJSONString(rowContentIdxContentMap));
        AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo = accountTransInfoFile2DoConvertRule.getAccountTransInfoImportRuleConfigDo();
        if (CollectionUtil.mapAllValueIsNull(rowContentIdxContentMap)
                || AccountTransFileSkipDataRowFlagConfig.skipDataRow(paymentConfigs.getAccountTransFileSkipDataRowFlagConfig(), accountTransInfoImportRuleConfigDo.getBankCode(), rowContentIdxContentMap.get(0))) {
            return;
        }

        // 账户交易信息
        AccountTransInfoDo accountTransInfoDo = accountTransInfoFile2DoConvertRule.parseFile2AccountTransInfoDo(rowContentIdxContentMap);
        accountTransInfoDoList.add(accountTransInfoDo);
    }

    /**
     * 文件数据校验异常则直接停止解析
     *
     * @param exception
     * @param context
     * @throws Exception
     */
    @Override
    public void onException(Exception exception, AnalysisContext context) throws Exception {

        if (exception instanceof CjjServerException) {
            CjjServerException cjjServerException = (CjjServerException) exception;

            int errorCode = cjjServerException.getCode();
            ErrorRspCodeEnum errorRspCodeEnumByCode = ErrorRspCodeEnum.getErrorRspCodeEnumByCode(errorCode);
            String errorMsg = Objects.isNull(errorRspCodeEnumByCode) ? cjjServerException.getMessage() : errorRspCodeEnumByCode.getMsg();

            AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo = accountTransInfoFile2DoConvertRule.getAccountTransInfoImportRuleConfigDo();
            Integer rowIndex = context.readRowHolder().getRowIndex();
            ErrorMessageResp errorMessageResp = ErrorMessageResp.builder()
                    .bankCode(accountTransInfoImportRuleConfigDo.getBankCode())
                    .bankName(accountTransInfoImportRuleConfigDo.getBankName())
                    .fieldName(exception.getMessage())
                    .message(errorMsg)
                    .bankSerialNumber(String.valueOf(rowIndex))
                    .build();
            errorMessageRespList.add(errorMessageResp);
        }
        super.onException(exception, context);
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        log.debug("invokeHeadMap data file head detail={}", JSONObject.toJSONString(headMap));
    }

    /**
     * 所有数据读取完毕，会执行此方法
     *
     * @param analysisContext
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        if (CollectionUtils.isEmpty(this.accountTransInfoDoList)) {
            return;
        }

//        对上传的流水每一条都根据发生进行余额校验，
//        对初始余额根据「借」「贷」类型判断发生额的流入和流出，如果是流入，在余额基础上加发生额得到新的余额，如果是流出，在余额基础上减发生额，得到新的余额；新的余额和该条交易的交易后余额比对，一致的话则进行下一交易明细的校验，直到全部流水校验完成，中间出现一条余额不一致的情况则不再进行后面的校验
//        初始余额：该账户第一次上传流水，把第一条交易的余额当作初始余额；该账户不是第一次上传流水，把距离与上传流水的交易日期最近一日的最后一条交易的余额当作初始余额
//        如果判断每一次上传明细的第一条明细：根据规则中该银行类别的升降序配置，如果是升序，文件的第一条记录就是第一条明细，如果是降序，文件的最后一条记录就是第一条明细
        Map<String, List<AccountTransInfoDo>> cardNoAccountTransInfoDoMap = accountTransInfoDoList.stream().collect(Collectors.groupingBy(AccountTransInfoDo::getAccountId));
        Map<String, AccountInfoDo> carNoAccountInfoDoMap = Maps.newHashMap();
        cardNoAccountTransInfoDoMap.forEach((cardNo, accountTransInfoDoList) -> {

            AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo = accountTransInfoFile2DoConvertRule.getAccountTransInfoImportRuleConfigDo();
            BankSerialNumberSortEnum bankSerialNumberSort = accountTransInfoImportRuleConfigDo.getBankSerialNumberSort();
            if (BankSerialNumberSortEnum.DESC.equals(bankSerialNumberSort)) {
                // 反转
                Collections.reverse(accountTransInfoDoList);
            }
            // 初始余额：该账户第一次上传流水，把第一条交易的余额当作初始余额；该账户不是第一次上传流水，把距离与上传流水的交易日期最近一日的最后一条交易的余额当作初始余额

            Long lastAccountBalance = null;
            AccountTransInfoDo lastAccountTransInfoDoDB = getLastAccountTransInfoDo(carNoAccountInfoDoMap, cardNo);
            // 最近一条交易明细对应账户余额
            if (lastAccountTransInfoDoDB != null) {
                lastAccountBalance = lastAccountTransInfoDoDB.getAccountBalance();
            }

            for (AccountTransInfoDo accountTransInfoDo : accountTransInfoDoList) {
                if (lastAccountTransInfoDoDB == null && lastAccountBalance == null) {
                    // 初始余额：该账户第一次上传流水，把第一条交易的余额当作初始余额，此场景首条流水不需要校验
                    lastAccountBalance = accountTransInfoDoList.get(0).getAccountBalance();
                    continue;
                }

                // 对初始余额根据「借」「贷」类型判断发生额的流入和流出
                // 如果是流入，在余额基础上加发生额得到新的余额；
                // 如果是流出，在余额基础上减发生额，得到新的余额；
                // 新的余额和该条交易的交易后余额比对，一致的话则进行下一交易明细的校验，直到全部流水校验完成，中间出现一条余额不一致的情况则不再进行后面的校验
                // 当前明细余额
                LoanTypeEnum loanType = accountTransInfoDo.getLoanType();
                if (LoanTypeEnum.BORROW.equals(loanType)) {
                    // 借-流出，在余额基础上减发生额，得到新的余额；
                    lastAccountBalance -= accountTransInfoDo.getIncurredAmount();
                } else if (LoanTypeEnum.LOAN.equals(loanType)) {
                    // 贷-流入，在余额基础上加发生额得到新的余额；
                    lastAccountBalance += accountTransInfoDo.getIncurredAmount();
                }
                Long accountBalance = accountTransInfoDo.getAccountBalance();
                if (NumberUtils.compare(lastAccountBalance, accountBalance) != 0) {
                    ErrorMessageResp errorMessageResp = ErrorMessageResp.builder()
                            .bankCode(accountTransInfoImportRuleConfigDo.getBankCode())
                            .bankName(accountTransInfoImportRuleConfigDo.getBankName())
                            .fieldName("交易后余额")
                            .message(String.format("银行账号:%s,行号:%s,余额错误期望值和当前值不符,期望值:%s,当前值%s", cardNo, analysisContext.readRowHolder().getRowIndex(), lastAccountBalance, accountBalance))
                            .bankSerialNumber(String.valueOf(analysisContext.readRowHolder().getRowIndex()))
                            .build();
                    errorMessageRespList.add(errorMessageResp);
                    break;
                }
            }

        });
    }

    private AccountTransInfoDo getLastAccountTransInfoDo(Map<String, AccountInfoDo> carNoAccountInfoDoMap, String accountNo) {
        if (!carNoAccountInfoDoMap.containsKey(accountNo)) {
            // 获取该卡号对应的账户信息
            AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo = accountTransInfoFile2DoConvertRule.getAccountTransInfoImportRuleConfigDo();
            AccountInfoDo accountInfoDoDB = accountInfoRepository.getByUKAccountTypeNo(AccountTypeV2Enum.BANK, accountTransInfoImportRuleConfigDo.getBankCode(), accountNo);
            carNoAccountInfoDoMap.put(accountNo, accountInfoDoDB);
        }

        AccountInfoDo accountInfoDo = carNoAccountInfoDoMap.get(accountNo);
        if (accountInfoDo == null) {
            return null;
        }
        List<AccountTransInfoDo> lastAccountTransInfoDoList = accountTransInfoRepository.listByAccountId(accountInfoDo.getAccountId(), AccountTransInfoImportDataSourceEnum.OFF_LINE, 1, null, null);
        // 初始余额：该账户第一次上传流水，把第一条交易的余额当作初始余额；该账户不是第一次上传流水，把距离与上传流水的交易日期最近一日的最后一条交易的余额当作初始余额
        if (!CollectionUtils.isEmpty(lastAccountTransInfoDoList)) {
            return lastAccountTransInfoDoList.get(0);
        }
        return null;
    }

}
