package cn.caijiajia.hbloandeal.feignclient;

import cn.caijiajia.hbloandeal.common.bo.ChannelInfo;
import cn.caijiajia.hbloandeal.common.bo.DebitCardListVo;
import cn.caijiajia.hbloandeal.common.bo.MainPageInfo;
import cn.caijiajia.hbloandeal.common.bo.QuickAction;
import cn.caijiajia.hbloandeal.common.req.*;
import cn.caijiajia.hbloandeal.common.resp.*;
import cn.caijiajia.hbloandeal.contants.ServiceConstant;
import cn.caijiajia.hbloandeal.lend.req.TryLendReq;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface LoanDealFeignClient {

    /**
     * 我的待还信息
     *
     * @return
     */
    @GetMapping("/repay/myPendingRepay")
    PendingRepayResp getPendingRepay();

    /**
     * 根据订单号查询 借还详情 信息
     *
     * @param orderNo
     * @return
     */
    @GetMapping("/repay/repayDetail/{orderNo}")
    RepayDetailResp getRepayDetail(@PathVariable(value = "orderNo") String orderNo);

    /**
     * H5首页主要信息
     *
     * @return
     */
    @GetMapping("/mainPageInfo")
    MainPageInfo getMainPage();

    /**
     * H5首页渠道信息
     *
     * @return
     */
    @GetMapping("/getMainPageChannelInfo")
    ChannelInfo getChannelInfo();

    /**
     * 储蓄卡列表
     *
     * @param debitCardReq
     * @return
     */
    @GetMapping("/card/debitCardList")
    DebitCardListVo getDebitCardList(@ModelAttribute DebitCardReq debitCardReq);

    /**
     * 还款校验
     *
     * @param repayCheckReq
     * @return
     */
    @PostMapping("/repay/checkRepay")
    RepaymentCheckResp checkRepay(@RequestBody CheckRepaymentReq repayCheckReq);

    /**
     * 还款提交
     *
     * @param repaySubmitReq
     * @return
     */
    @PostMapping("/repay/submitRepay")
    RepaySubmitResp submitRepay(@RequestBody RepaySubmitReq repaySubmitReq);

    /**
     * 发送动码
     *
     * @param sendVCodeReq
     * @return
     */
    @PostMapping("/vcode/send")
    SendVCodeResp signCardVCodeSend(@RequestBody SendVCodeReq sendVCodeReq);

    /**
     * 验证动码
     *
     * @param verifyVcodeReq
     */
    @PostMapping("/vcode/verify")
    void signCardVCodeVerify(@RequestBody @Valid VerifyVcodeReq verifyVcodeReq);

    /**
     * 借款
     *
     * @param tryLendReq
     * @return
     */
    @PostMapping("/lend/post/tryLend")
    TryLendResp tryLend(@RequestBody TryLendReq tryLendReq);

    /**
     * 用户额度
     *
     * @param userLimitReq
     * @return
     */
    @PostMapping("/getUserLimit")
    Map<String, BizTypeLimit> getUserLimit(@RequestBody UserLimitReq userLimitReq);

    /**
     * 是否有预借款记录
     */
    @GetMapping("/hasPreLoanRecords")
    boolean hasPreLoanRecords(@RequestParam("uid") String uid);

    /**
     * 是否有预借款记录
     */
    @GetMapping("/repay/repayLog/{repayLogId}")
    RepayLogResp getRepayLogInfo(@PathVariable("repayLogId") String repayLogId);

    @PostMapping("/supplement/saveCompleteInfo")
    void saveSupplementCompleteInfo(Map<String, String> params);

    /**
     * 获取用户状态
     *
     * @param uid,showDsEntry
     * @return
     */
    @GetMapping("/getUserStatus")
    UserStatusResp getUserStatus(@RequestParam("uid") String uid,@RequestParam("showDsEntry") boolean showDsEntry);

    /**
     * 还享花APP二维码
     *
     * @return
     */
    @GetMapping("/enjoyPay/app/display/qrCode")
    QuickAction getHbPayQrCode();

    /**
     * 根据uid查询 预借款 信息
     *
     * @param uid
     * @return
     */
    @GetMapping("/openapi/getPreLoanInfo/{uid}")
    PreLoanInfoResp queryPreLoanInfo(@PathVariable(value = "uid") String uid);

    /**
     * 获取借款操作日志记录列表
     *
     * @param req 请求参数
     * @return 借款操作日志记录列表
     */
    @PostMapping("/openapi/loanOperationRecord")
    List<LendOperationRecordResp> loanOperationRecord(@RequestBody LendOperationRecordReq req);
}
