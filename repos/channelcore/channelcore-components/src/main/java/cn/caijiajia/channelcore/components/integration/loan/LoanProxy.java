package cn.caijiajia.channelcore.components.integration.loan;

import cn.caijiajia.channelcore.components.domain.loan.LoanSyncBO;
import cn.caijiajia.channelcore.components.service.loan.LoanConvertor;
import cn.caijiajia.channelcore.constants.enums.LoanSyncStatus;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.loancore.common.req.LoanSyncReq;
import cn.caijiajia.loancore.common.resp.LoanSyncResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.LoanClient;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 账务外部接口代理类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Slf4j
@Service
public class LoanProxy {

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private LoanConvertor loanConvertor;

    /**
     * 同步账务信息到数禾
     *
     * @param loanSyncBO 账务同步BO
     */
    public void syncLoan(LoanSyncBO loanSyncBO) {
        try {
            // 转换请求参数
            LoanSyncReq loanSyncReq = loanConvertor.convertLoanSyncReq(loanSyncBO);

            // 调用数禾账务同步接口
            LoanSyncResp loanSyncResp = loanClient.syncLoan(loanSyncReq);

            // 处理响应结果
            if (loanSyncResp == null || !String.valueOf(ErrorResponseEnum.SUCCESS.getCode()).equals(loanSyncResp.getRespCode())) {
                handleSyncFailure(loanSyncBO, loanSyncResp);
            } else {
                handleSyncSuccess(loanSyncBO);
            }
        } catch (FeignException e) {
            log.error("同步账务 Feign 调用异常, lendSerial={}, error={}",
                    loanSyncBO.getLendSerial(), e.getMessage(), e);
            loanSyncBO.setCode(ChannelBusinessErrorEnum.CALL_EXTERNAL_ERROR.name());
            loanSyncBO.setMsg(StringUtils.defaultIfBlank(e.getMessage(), "同步账务调用异常"));
            loanSyncBO.setLoanSyncStatus(LoanSyncStatus.FAIL);
        } catch (Exception e) {
            log.error("同步账务系统异常, lendSerial={}", loanSyncBO.getLendSerial(), e);
            loanSyncBO.setCode(ChannelBusinessErrorEnum.CALL_EXTERNAL_ERROR.name());
            loanSyncBO.setMsg(StringUtils.defaultIfBlank(e.getMessage(), "同步账务系统异常"));
            loanSyncBO.setLoanSyncStatus(LoanSyncStatus.FAIL);
        }
    }

    /**
     * 处理同步失败
     *
     * @param loanSyncBO   账务同步BO
     * @param loanSyncResp 账务同步响应
     */
    private void handleSyncFailure(LoanSyncBO loanSyncBO, LoanSyncResp loanSyncResp) {
        loanSyncBO.setLoanSyncStatus(LoanSyncStatus.FAIL);
        loanSyncBO.setCode(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name());

        String errorMsg = loanSyncResp != null ? loanSyncResp.getRespDesc() : null;
        loanSyncBO.setMsg(StringUtils.defaultIfBlank(errorMsg, ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.getMsg()));

        log.warn("账务同步失败, lendSerial={}, code={}, msg={}",
                loanSyncBO.getLendSerial(), loanSyncBO.getCode(), loanSyncBO.getMsg());
    }

    /**
     * 处理同步成功
     *
     * @param loanSyncBO 账务同步BO
     */
    private void handleSyncSuccess(LoanSyncBO loanSyncBO) {
        loanSyncBO.setLoanSyncStatus(LoanSyncStatus.SUCCESS);
        loanSyncBO.setCode(ChannelBusinessErrorEnum.SUCCESS.name());
        loanSyncBO.setMsg(ChannelBusinessErrorEnum.SUCCESS.getMsg());

        log.info("账务同步成功, lendSerial={}", loanSyncBO.getLendSerial());
    }
}
