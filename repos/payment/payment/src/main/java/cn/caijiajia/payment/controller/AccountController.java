package cn.caijiajia.payment.controller;

import cn.caijiajia.payment.common.constant.BizLogMonitorConstant;
import cn.caijiajia.payment.common.enums.TaskStatusEnum;
import cn.caijiajia.payment.common.req.account.*;
import cn.caijiajia.payment.common.resp.CommonResp;
import cn.caijiajia.payment.common.resp.PageInfoResp;
import cn.caijiajia.payment.common.resp.account.*;
import cn.caijiajia.payment.domain.bo.account.*;
import cn.caijiajia.payment.domain.bo.account.converter.AccountInfoConverter;
import cn.caijiajia.payment.domain.bo.merchpay.GetPayChannelAccountInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.GetPayChannelAccountInfoOutput;
import cn.caijiajia.payment.domain.bo.merchpay.PayChannelMerchIdInfoCacheBo;
import cn.caijiajia.payment.service.account.IAccountDataService;
import cn.caijiajia.payment.service.account.impl.AccountBalanceServiceImpl;
import cn.caijiajia.payment.service.account.impl.AccountTransInfoServiceImpl;
import cn.caijiajia.payment.service.dao.AccountService;
import cn.caijiajia.payment.service.util.AccountDataUtils;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author gogogo
 */
@Slf4j
@RestController
public class AccountController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private IAccountDataService accountDataService;
    @Autowired
    private AccountBalanceServiceImpl accountBalanceServiceImpl;
    @Autowired
    private AccountTransInfoServiceImpl accountTransInfoServiceImpl;

    @Autowired
    private AccountInfoConverter accountInfoConverter;

    /**
     * 交易流水信息查询
     *
     * @param
     * @return
     */
    @RequestMapping(value = "/getPaymentTransserial", method = RequestMethod.GET)
    public String getPaymentTransserial(String transSerial) {
        return accountService.getPaymentTransserial(transSerial);
    }

    /**
     * uid查询validation信息
     *
     * @return
     */
    @RequestMapping(value = "/getValidationInfo", method = RequestMethod.GET)
    public String getValidationInfo(String uid) {
        return accountService.getValidationInfo(uid);
    }

    /**
     * uid查询translog信息
     *
     * @return
     */
    @RequestMapping(value = "/getTransInfo", method = RequestMethod.GET)
    public String getTransInfo(String uid) {
        return accountService.getTransInfo(uid);
    }

    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @PostMapping("/getCmbcPayTransInfo")
    public GetCmbcTransInfoResp getCmbcPayTransInfo(@Valid @RequestBody GetCmbcTransInfoReq getCmbcTransInfoReq) {

        return accountService.getCmbcPayTransInfo(getCmbcTransInfoReq);
    }

    @PostMapping("/listPayChannelAccountInfo")
    public QueryPayChannelAccountInfoResp listPayChannelAccountInfo(@Valid @RequestBody QueryPayChannelAccountInfoReq queryPayChannelAccountInfoReq) {

        GetPayChannelAccountInfoInput getPayChannelAccountInfoInput = GetPayChannelAccountInfoInput.buildQueryPayChannelAccountInfoReq2This(queryPayChannelAccountInfoReq);

        GetPayChannelAccountInfoOutput getPayChannelAccountInfoOutput = accountService.getPayChannelAccountInfo(getPayChannelAccountInfoInput);

        QueryPayChannelAccountInfoResp queryPayChannelAccountInfoResp = QueryPayChannelAccountInfoResp.builder()
                .build();
        if (Objects.isNull(getPayChannelAccountInfoOutput)
                || CollectionUtils.isEmpty(getPayChannelAccountInfoOutput.getPayChannelMerchIdInfoCacheBoList())) {
            return queryPayChannelAccountInfoResp;
        }

        List<QueryPayChannelAccountInfoResp.AccountInfo> accountInfoList = buildAccountCacheInfoOutput2AccountInfo(getPayChannelAccountInfoOutput.getPayChannelMerchIdInfoCacheBoList());
        queryPayChannelAccountInfoResp.setAccountInfoList(accountInfoList);

        return queryPayChannelAccountInfoResp;
    }

    @ApiOperation(value = "账户交易明细查询")
    @RequestMapping(value = "/account/getTransInfoDetail", method = RequestMethod.POST)
    public CommonResp<AccountTransInfoResp> getTransInfoDetail(@RequestBody @Valid GetAccountTransInfoDetailReq getTransInfoDetailReq) {
        Assert.isTrue(getTransInfoDetailReq.getStartTime().compareTo(getTransInfoDetailReq.getEndTime()) <= 0, "开始时间不能晚于结束时间");

        QueryAccountDataInput queryAccountDataInput = accountInfoConverter.mappingGetTransInfoReq2AccountDataInput(getTransInfoDetailReq);

        // 查询账户交易信息
        QueryAccountDataOutput<AccountTransInfoBo> queryAccountDataOutput = accountDataService.getTransInfoDetail(queryAccountDataInput);

        CommonResp<AccountTransInfoResp> accountTransInfoRespCommonResp = convertTransInfoDetailResp(queryAccountDataOutput);

        return accountTransInfoRespCommonResp;
    }

    @ApiOperation(value = "账户回执单明细查询")
    @RequestMapping(value = "/account/getElectronicBillInfo", method = RequestMethod.POST)
    public CommonResp<AccountElectronicBillInfoResp> getElectronicBillInfo(@RequestBody @Valid GetAccountElectronicBillInfoReq getAccountElectronicBillInfoReq) {
        Assert.isTrue(getAccountElectronicBillInfoReq.getStartTime().compareTo(getAccountElectronicBillInfoReq.getEndTime()) <= 0, "开始时间不能晚于结束时间");

        QueryAccountDataInput queryAccountDataInput = accountInfoConverter.mappingGetElectronicBillInfoReq2AccountDataInput(getAccountElectronicBillInfoReq);

        // 查询账户回执单信息
        QueryAccountDataOutput<AccountElectronicBillInfoBo> queryAccountDataOutput = accountDataService.getElectronicBillInfo(queryAccountDataInput);

        CommonResp<AccountElectronicBillInfoResp> accountelectronicBillInfoRespCommonResp = convertElectronicBillInfoResp(queryAccountDataOutput);

        return accountelectronicBillInfoRespCommonResp;
    }

    /**
     * 电子回执单存储文件信息查询（结算查询）
     *
     * @param req 请求参数：账户号或单据编号，业务日期等
     *
     * @return 电子回单分页信息
     */
    @ApiOperation(value = "电子回执单存储文件信息查询（结算查询）")
    @PostMapping("/account/getElectronicBillInnerPathInfo")
    public CommonResp<ElectronicBillInnerPathInfoResp> getElectronicBillInnerPathInfo(@RequestBody @Valid GetAccountElectronicBillInnerPathInfoReq req) {
        Assert.isTrue(req.getStartTime().compareTo(req.getEndTime()) <= 0, "开始时间不能晚于结束时间");
        req.setStartTime(DateUtil.beginOfDay(req.getStartTime()));
        req.setEndTime(DateUtil.endOfDay(req.getEndTime()));
        QueryAccountDataInput queryAccountDataInput = accountInfoConverter.mappingGetElectronicBillInnerPathInfoReq2AccountDataInput(req);

        return accountDataService.getElectronicBillInnerPathInfo(queryAccountDataInput);
    }

    @ApiOperation(value = "账户余额明细查询")
    @RequestMapping(value = "/account/getBalance", method = RequestMethod.POST)
    public CommonResp<AccountBalanceInfoResp> getBalance(@RequestBody @Valid GetAccountBalanceReq getAccountBalanceReq) {
        Assert.isTrue(getAccountBalanceReq.getStartTime().compareTo(getAccountBalanceReq.getEndTime()) <= 0, "开始时间不能晚于结束时间");

        QueryAccountDataInput queryAccountDataInput = accountInfoConverter.mappingGetAccountBalanceReq2AccountDataInput(getAccountBalanceReq);

        Date startTime = getAccountBalanceReq.getStartTime();
        Date endTime = getAccountBalanceReq.getEndTime();

        // 分实时余额和历史余额
        Date now = new Date();
        if (DateUtils.isSameDay(startTime, endTime)
                && DateUtils.isSameDay(endTime, now)) {
            // 实时余额
            return getCurrentBalance(queryAccountDataInput);
        }

        // 实时余额 + 历史余额
        return getBalance(queryAccountDataInput, now);
    }

    /**
     * 同步账户余额（保存）
     *
     * @param req 余额信息列表参数
     * @return 处理结果
     */
    @ApiOperation(value = "同步账户余额（保存）")
    @PostMapping("/account/syncAccountBalance")
    public CommonResp<String> syncAccountBalance(@RequestBody @Valid SyncAccountBalanceReq req) {
        return accountBalanceServiceImpl.syncAccountBalance(req);
    }

    /**
     * 同步账户交易明细（保存）
     *
     * @param req 交易明细列表参数
     * @return 处理结果
     */
    @ApiOperation(value = "同步账户交易明细（保存）")
    @PostMapping("/account/syncAccountTransInfo")
    public CommonResp<String> syncAccountTransInfo(@RequestBody @Valid SyncAccountTransInfoReq req) {
        return accountTransInfoServiceImpl.syncAccountTransInfo(req);
    }

    private CommonResp<AccountBalanceInfoResp> getBalance(QueryAccountDataInput queryAccountDataInput, Date now) {
        Date endTime = queryAccountDataInput.getEndTime();

        GetCurrentBalanceInfoOutput getCurrentBalanceInfoOutput = null;
        if (DateUtils.isSameDay(endTime, now)) {
            // 实时余额
            getCurrentBalanceInfoOutput = accountDataService.getCurrentBalanceInfo(queryAccountDataInput);
            queryAccountDataInput.setEndTime(DateUtils.addDays(endTime, -1));
        }
        // 账户历史余额
        QueryAccountDataOutput<AccountBalanceInfoBo> queryAccountDataOutput = accountDataService.getBalanceInfo(queryAccountDataInput);

        CommonResp<AccountBalanceInfoResp> accountBalanceInfoRespCommonResp = convertAccountBalanceInfoResp(queryAccountDataOutput, getCurrentBalanceInfoOutput);

        return accountBalanceInfoRespCommonResp;
    }

    private CommonResp<AccountBalanceInfoResp> getCurrentBalance(QueryAccountDataInput queryAccountDataInput) {
        CommonResp<AccountBalanceInfoResp> accountBalanceInfoRespCommonResp = new CommonResp<>();
        GetCurrentBalanceInfoOutput getCurrentBalanceInfoOutput = accountDataService.getCurrentBalanceInfo(queryAccountDataInput);
        if (Objects.isNull(getCurrentBalanceInfoOutput)) {
            return accountBalanceInfoRespCommonResp;
        }

        AccountInfoResp accountInfoResp = accountInfoConverter.mappingAccountInfoBo2Resp(getCurrentBalanceInfoOutput.getAccountInfoBo());
        BalanceInfoResp balanceInfoResp = accountInfoConverter.mappingAccountBalanceInfoBo2Resp(getCurrentBalanceInfoOutput.getAccountBalanceInfoBo());
        AccountBalanceInfoResp accountBalanceInfoResp = AccountBalanceInfoResp.builder()
                .accountInfoResp(accountInfoResp)
                .balanceInfoResp(balanceInfoResp)
                .build();
        accountBalanceInfoRespCommonResp.setDataList(Lists.newArrayList(accountBalanceInfoResp));
        PageInfoResp pageInfoResp = PageInfoResp.builder()
                .hasNextPage(false)
                .build();
        accountBalanceInfoRespCommonResp.setPageInfoResp(pageInfoResp);
        accountBalanceInfoRespCommonResp.setDataReadyStatus(TaskStatusEnum.SUCCESS.getCode());
        return accountBalanceInfoRespCommonResp;
    }

    private List<QueryPayChannelAccountInfoResp.AccountInfo> buildAccountCacheInfoOutput2AccountInfo(List<PayChannelMerchIdInfoCacheBo> payChannelMerchIdInfoCacheBoList) {
        List<QueryPayChannelAccountInfoResp.AccountInfo> accountInfoList = payChannelMerchIdInfoCacheBoList.stream()
                .map(payChannelMerchIdInfoCacheBo -> {
                    QueryPayChannelAccountInfoResp.AccountInfo accountInfo = new QueryPayChannelAccountInfoResp.AccountInfo();
                    BeanUtils.copyProperties(payChannelMerchIdInfoCacheBo, accountInfo);
                    if (!Objects.isNull(payChannelMerchIdInfoCacheBo)) {
                        String payChannelName = Objects.isNull(payChannelMerchIdInfoCacheBo.getPayChannelEnum()) ? null : payChannelMerchIdInfoCacheBo.getPayChannelEnum().name();
                        accountInfo.setPayChannel(payChannelName);
                    }
                    return accountInfo;
                })
                .filter(accountInfo -> !Objects.isNull(accountInfo))
                .collect(Collectors.toList());

        return accountInfoList;
    }

    private CommonResp<AccountTransInfoResp> convertTransInfoDetailResp(QueryAccountDataOutput<AccountTransInfoBo> queryAccountDataOutput) {

        PageInfo<AccountTransInfoBo> transInfoBoPageInfo = queryAccountDataOutput.getDataPageInfo();

        // 分页信息
        CommonResp<AccountTransInfoResp> accountTransInfoRespCommonResp = new CommonResp<>();
        PageInfoResp pageInfoResp = new PageInfoResp();
        pageInfoResp.setCurrentPage(transInfoBoPageInfo.getPageNum());
        pageInfoResp.setPages(transInfoBoPageInfo.getPages());
        pageInfoResp.setPageSize(transInfoBoPageInfo.getPageSize());
        pageInfoResp.setTotal(transInfoBoPageInfo.getTotal());
        pageInfoResp.setHasNextPage(transInfoBoPageInfo.isHasNextPage());
        accountTransInfoRespCommonResp.setPageInfoResp(pageInfoResp);

        // 业务数据
        List<AccountTransInfoBo> accountTransInfoBoList = transInfoBoPageInfo.getList();
        // 账户信息
        AccountInfoBo accountInfoBo = queryAccountDataOutput.getAccountInfoBo();
        AccountInfoResp accountInfoResp = accountInfoConverter.mappingAccountInfoBo2Resp(accountInfoBo);
        List<AccountTransInfoResp> accountTransInfoRespList = accountTransInfoBoList.stream()
                .map(accountTransInfoBo -> {
                    TransInfoResp transInfoResp = accountInfoConverter.mappingAccountTransInfoBo2Resp(accountTransInfoBo);
                    addDefaultClaimCode(transInfoResp);
                    return AccountTransInfoResp.builder()
                            .accountInfoResp(accountInfoResp)
                            .transInfoResp(transInfoResp)
                            .build();
                })
                .collect(Collectors.toList());
        accountTransInfoRespCommonResp.setDataList(accountTransInfoRespList);

        // 整体查询状态
        TaskStatusEnum taskStatusEnum = queryAccountDataOutput.getTaskStatusEnum();
        accountTransInfoRespCommonResp.setDataReadyStatus(taskStatusEnum.getCode());
        if (!TaskStatusEnum.isFinal(taskStatusEnum)) {
            accountTransInfoRespCommonResp.setDataReadyStatus(TaskStatusEnum.HANDING.getCode());
        }

        return accountTransInfoRespCommonResp;
    }

    /**
     * 交易流水中无认领段的场景下，从备注中提取单据号作为认领段
     *
     * @param transInfoResp 返回的交易流水
     */
    private void addDefaultClaimCode(TransInfoResp transInfoResp) {
        TransInfoResp.TransInfoExtend extend = transInfoResp.getExtend();
        Optional<String> optClaimCode = Optional.ofNullable(extend).map(TransInfoResp.TransInfoExtend::getClaimCode);
        if (optClaimCode.isPresent()) {
            return;
        }

        extend = ObjectUtils.defaultIfNull(extend, new TransInfoResp.TransInfoExtend());
        String itemNo = AccountDataUtils.extractItemNo(transInfoResp.getPurpose()).orElse(null);
        if (StringUtils.isNotEmpty(itemNo)) {
            extend.setClaimCode(itemNo);
            transInfoResp.setExtend(extend);
        }
    }

    private CommonResp<AccountElectronicBillInfoResp> convertElectronicBillInfoResp(QueryAccountDataOutput<AccountElectronicBillInfoBo> queryAccountDataOutput) {

        PageInfo<AccountElectronicBillInfoBo> electronicBillInfoBoPageInfo = queryAccountDataOutput.getDataPageInfo();

        // 分页信息
        CommonResp<AccountElectronicBillInfoResp> accountElectronicBillInfoRespCommonResp = new CommonResp<>();
        PageInfoResp pageInfoResp = new PageInfoResp();
        pageInfoResp.setCurrentPage(electronicBillInfoBoPageInfo.getPageNum());
        pageInfoResp.setPages(electronicBillInfoBoPageInfo.getPages());
        pageInfoResp.setPageSize(electronicBillInfoBoPageInfo.getPageSize());
        pageInfoResp.setTotal(electronicBillInfoBoPageInfo.getTotal());
        pageInfoResp.setHasNextPage(electronicBillInfoBoPageInfo.isHasNextPage());
        accountElectronicBillInfoRespCommonResp.setPageInfoResp(pageInfoResp);

        // 业务数据
        List<AccountElectronicBillInfoBo> accountElectronicBillInfoBoList = electronicBillInfoBoPageInfo.getList();
        // 账户信息
        AccountInfoBo accountInfoBo = queryAccountDataOutput.getAccountInfoBo();
        AccountInfoResp accountInfoResp = accountInfoConverter.mappingAccountInfoBo2Resp(accountInfoBo);
        List<AccountElectronicBillInfoResp> accountElectronicBillInfoRespList = accountElectronicBillInfoBoList.stream()
                .map(accountElectronicBillInfoBo -> {
                    ElectronicBillInfoResp electronicBillInfoResp = accountInfoConverter.mappingElectronicBillInfoBo2Resp(accountElectronicBillInfoBo);
                    AccountElectronicBillInfoResp accountElectronicBillInfoResp = AccountElectronicBillInfoResp.builder()
                            .accountInfoResp(accountInfoResp)
                            .electronicBillInfoResp(electronicBillInfoResp)
                            .build();
                    return accountElectronicBillInfoResp;
                })
                .collect(Collectors.toList());
        accountElectronicBillInfoRespCommonResp.setDataList(accountElectronicBillInfoRespList);

        // 整体查询状态
        TaskStatusEnum taskStatusEnum = queryAccountDataOutput.getTaskStatusEnum();
        accountElectronicBillInfoRespCommonResp.setDataReadyStatus(taskStatusEnum.getCode());
        if (!TaskStatusEnum.isFinal(taskStatusEnum)) {
            accountElectronicBillInfoRespCommonResp.setDataReadyStatus(TaskStatusEnum.HANDING.getCode());
        }

        return accountElectronicBillInfoRespCommonResp;
    }

    private CommonResp<AccountBalanceInfoResp> convertAccountBalanceInfoResp(QueryAccountDataOutput<AccountBalanceInfoBo> queryAccountDataOutput, GetCurrentBalanceInfoOutput getCurrentBalanceInfoOutput) {

        PageInfo<AccountBalanceInfoBo> accountBalanceInfoBoPageInfo = queryAccountDataOutput.getDataPageInfo();

        // 分页信息
        CommonResp<AccountBalanceInfoResp> accountBalanceInfoRespCommonResp = new CommonResp<>();
        PageInfoResp pageInfoResp = new PageInfoResp();
        pageInfoResp.setCurrentPage(accountBalanceInfoBoPageInfo.getPageNum());
        pageInfoResp.setPages(accountBalanceInfoBoPageInfo.getPages());
        pageInfoResp.setPageSize(accountBalanceInfoBoPageInfo.getPageSize());
        pageInfoResp.setTotal(accountBalanceInfoBoPageInfo.getTotal());
        pageInfoResp.setHasNextPage(accountBalanceInfoBoPageInfo.isHasNextPage());
        accountBalanceInfoRespCommonResp.setPageInfoResp(pageInfoResp);

        // 业务数据
        List<AccountBalanceInfoBo> accountBalanceInfoBoList = accountBalanceInfoBoPageInfo.getList();
        if (!Objects.isNull(getCurrentBalanceInfoOutput)
                && !Objects.isNull(getCurrentBalanceInfoOutput.getAccountBalanceInfoBo())) {
            AccountBalanceInfoBo accountBalanceInfoBo = getCurrentBalanceInfoOutput.getAccountBalanceInfoBo();
            accountBalanceInfoBoList.add(accountBalanceInfoBo);
        }
        // 账户信息
        AccountInfoBo accountInfoBo = queryAccountDataOutput.getAccountInfoBo();
        AccountInfoResp accountInfoResp = accountInfoConverter.mappingAccountInfoBo2Resp(accountInfoBo);
        List<AccountBalanceInfoResp> accountBalanceInfoRespList = accountBalanceInfoBoList.stream()
                .map(accountBalanceInfoBo -> {
                    BalanceInfoResp balanceInfoResp = accountInfoConverter.mappingAccountBalanceInfoBo2Resp(accountBalanceInfoBo);
                    AccountBalanceInfoResp accountBalanceInfoResp = AccountBalanceInfoResp.builder()
                            .accountInfoResp(accountInfoResp)
                            .balanceInfoResp(balanceInfoResp)
                            .build();
                    return accountBalanceInfoResp;
                })
                .collect(Collectors.toList());
        accountBalanceInfoRespCommonResp.setDataList(accountBalanceInfoRespList);

        // 整体查询状态
        TaskStatusEnum taskStatusEnum = queryAccountDataOutput.getTaskStatusEnum();
        accountBalanceInfoRespCommonResp.setDataReadyStatus(taskStatusEnum.getCode());
        if (!TaskStatusEnum.isFinal(taskStatusEnum)) {
            accountBalanceInfoRespCommonResp.setDataReadyStatus(TaskStatusEnum.HANDING.getCode());
        }

        return accountBalanceInfoRespCommonResp;
    }
}
