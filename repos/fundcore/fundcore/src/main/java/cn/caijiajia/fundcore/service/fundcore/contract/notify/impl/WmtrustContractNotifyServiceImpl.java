package cn.caijiajia.fundcore.service.fundcore.contract.notify.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.trans.IFileNotifyTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.enums.BizSupportEnum.FILE_TRANSFER;
import static cn.caijiajia.fundcore.enums.BizSupportEnum.LEND;
import static cn.caijiajia.fundcore.enums.StatusEnum.*;
import static cn.caijiajia.fundcore.enums.TransCodeEnum.*;

/**
 * 外贸信托协议上传通知
 *
 * @author liuchenglong
 * @date 2023/08/03/11:40
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.WMTRUST)
public class WmtrustContractNotifyServiceImpl implements IContractNotifyService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private SequenceUtil sequenceUtil;

    private static final String NOTIFY_RESULT = "notifyResult";
    private static final String SIGN_RESULT = "signResult";


    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, String contractName) {
        return null;
    }

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, List<String> contractNames) {
        // ===================== 未调用过协议通知，调用协议通知 ========================
        if (Objects.isNull(lendTransBo.getDataJson().get(NOTIFY_RESULT))) {
            lendTransBo.getDataJson().put("contractNotifyApplyNo", sequenceUtil.getSeqNo(lendTransBo.getBank(), FILE_TRANSFER));
            ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), CONTRACT_NOTIFY,
                    JSON.toJSONString(lendTransBo), ContractNotifyResult.class);
            if (notifyResult != null && Objects.equals(notifyResult.getStatus(), FAIL)) {
                log.warn("外贸信托协议通知返回结果为失败, bizSerial:{}, notifyResult:{}",
                        lendTransBo.getBizSerial(), JSON.toJSONString(notifyResult));
                return fail("协议通知接口返回报文为空");
            }
            if (notifyResult != null && Objects.equals(notifyResult.getStatus(), SUCCESS)) {
                lendTransBo.getDataJson().put(NOTIFY_RESULT, SUCCESS.name());
            } else {
                lendTransBo.getDataJson().put(NOTIFY_RESULT, PROCESS.name());
            }
        }
        // ===================== 协议通知结果为处理中，调用协议通知查询 ========================
        if (Objects.equals(lendTransBo.getDataJson().get(NOTIFY_RESULT), PROCESS.name())) {
            ContractNotifyResult notifyQueryResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), CONTRACT_NOTIFY_QUERY,
                    JSON.toJSONString(lendTransBo), ContractNotifyResult.class);
            if (notifyQueryResult != null && Objects.equals(notifyQueryResult.getStatus(), FAIL)) {
                // 协议通知查询失败，移除协议通知标识，以便重新调用协议通知
                lendTransBo.getDataJson().remove(NOTIFY_RESULT);
                log.warn("外贸信托协议通知查询返回结果为失败, bizSerial:{}, notifyQueryResult:{}",
                        lendTransBo.getBizSerial(), JSON.toJSONString(notifyQueryResult));
                return fail("外贸信托协议通知查询返回结果为失败");
            }
            if (notifyQueryResult != null && Objects.equals(notifyQueryResult.getStatus(), SUCCESS)) {
                lendTransBo.getDataJson().put(NOTIFY_RESULT, SUCCESS.name());
            } else {
                // 处理中，暂时返回失败，以便重试查询
                return fail("外贸信托协议通知查询返回结果未明");
            }
        }

        StatusEnum status = Optional.ofNullable(lendTransBo.getLendProcess())
                .map(LendProcessParam::getLendResult)
                .map(QuotaHandleResult::getStatus).orElse(null);
        if (!Objects.equals(lendTransBo.getBizSupport(), LEND) || !Objects.equals(status, SUCCESS)) {
            // 放款成功后，才会有需要的回灌的协议签章，才会继续执行，否则直接返回
            return ContractNotifyResult.builder().status(SUCCESS).build();
        }

        // =================== 协议通知成功 && 未调用成功过签章申请，调用签章申请 ======================
        if (Objects.equals(lendTransBo.getDataJson().get(NOTIFY_RESULT), SUCCESS.name())
                && Objects.isNull(lendTransBo.getDataJson().get(SIGN_RESULT))) {
            String contractSignApplyNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), FILE_TRANSFER);
            lendTransBo.getDataJson().put("contractSignApplyNo", contractSignApplyNo);
            ContractNotifyResult signResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), CONTRACT_RECHARGE,
                    JSON.toJSONString(lendTransBo), ContractNotifyResult.class);
            if (signResult != null && Objects.equals(signResult.getStatus(), FAIL)) {
                log.warn("外贸信托协议签章返回结果为失败, bizSerial:{}, signResult:{}",
                        lendTransBo.getBizSerial(), JSON.toJSONString(signResult));
                return fail("外贸信托协议签章返回结果为失败");
            }
            if (signResult != null && Objects.equals(signResult.getStatus(), SUCCESS)) {
                lendTransBo.getDataJson().put(SIGN_RESULT, SUCCESS.name());
            } else {
                lendTransBo.getDataJson().put(SIGN_RESULT, PROCESS.name());
            }
        }
        // =================== 签章申请处理中，调用签章申请查询 ======================
        if (Objects.equals(lendTransBo.getDataJson().get(SIGN_RESULT), PROCESS.name())) {
            ContractNotifyResult signQueryResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), CONTRACT_NOTIFY_QUERY,
                    JSON.toJSONString(lendTransBo), ContractNotifyResult.class);
            if (signQueryResult != null && Objects.equals(signQueryResult.getStatus(), FAIL)) {
                // 协议签章查询失败，移除协议签章标识，以便重新调用协议签章
                lendTransBo.getDataJson().remove(SIGN_RESULT);
                log.warn("外贸信托协议签章查询返回结果为失败, bizSerial:{}, signQueryResult:{}",
                        lendTransBo.getBizSerial(), JSON.toJSONString(signQueryResult));
                return fail("外贸信托协议签章查询返回结果为失败");
            }
            if (signQueryResult != null && Objects.equals(signQueryResult.getStatus(), SUCCESS)) {
                lendTransBo.getDataJson().put(SIGN_RESULT, SUCCESS.name());
                return ContractNotifyResult.builder().status(SUCCESS).build();
            }
            // 处理中，暂时返回失败，以便重试查询
            return fail("外贸信托协议签章查询返回结果未明");
        }
        return ContractNotifyResult.builder().status(SUCCESS).build();
    }

    private ContractNotifyResult fail(String failMessage) {
        return ContractNotifyResult.builder()
                .status(FAIL)
                .retCode(String.valueOf((ErrorResponse.RESPONSE_BLANK_CODE)))
                .retMsg(failMessage)
                .build();
    }

    @Override
    public ContractNotifyResult notifyQuery(LendTransBo lendTransBo) {
        // 在场景结束后移除协议签章标识，以便重新调用协议签章
        lendTransBo.getDataJson().remove(SIGN_RESULT);
        lendTransBo.getDataJson().remove(NOTIFY_RESULT);
        return ContractNotifyResult.builder().status(SUCCESS).build();
    }

    @Override
    public ContractNotifyResult notify(IFileNotifyTransBo lendTransBo) {
        return null;
    }

}
