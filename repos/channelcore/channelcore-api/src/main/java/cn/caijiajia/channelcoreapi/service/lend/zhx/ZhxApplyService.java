package cn.caijiajia.channelcoreapi.service.lend.zhx;

import cn.caijiajia.channelcoreapi.api.controller.zhx.bean.*;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditSupplementInfoBo;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.applycenter.IApplyCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.user.IUserDelegator;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import io.micrometer.core.instrument.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * <pre>
 * 进件相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/9
 */
@Slf4j
@Service
public class ZhxApplyService {

    @Autowired
    private CreditApplyRepository creditApplyRepository;

    @Autowired
    private LendRecordService lendRecordService;

    @Autowired
    private CreditApplyService creditApplyService;

    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private UserRepository userRepository;


    /**
     * 检查进件幂等性
     *
     * @param channel     渠道
     * @param applySerial 渠道进件流水号
     * @return 进件结果
     */
    public ZhxLendApplyResp checkLendApplyIdempotent(String channel, String applySerial) {
        final CreditApplyRecord creditApplyRecord = creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial);
        LendRecord lendRecord = lendRecordService.queryByChannelParam(channel, applySerial, null);
        return (ZhxLendApplyResp) Optional.ofNullable(creditApplyRecord).map(record -> new ZhxLendApplyResp()
                        .setApplySerial(applySerial)
                        .setUid(record.getUid())
                        .setOrderNo(lendRecord.getOrderNo())
                        .setCreditStatus(Optional.ofNullable(record.getCreditStatus()).map(ZhxCreditStatus::getByInnerStatus).orElse(null))
                        .setLendStatus(Optional.ofNullable(lendRecord).map(LendRecord::getLoanStatus).map(ZhxLendStatus::getByInnerStatus).orElse(null))
                        .setCode(Optional.ofNullable(record.getCode()).map(ResponseEnum::getCode).orElse(ResponseEnum.SUCCESS.getCode()))
                        .setMsg(record.getMessage()))
                .orElse(null);
    }


    /**
     * 获取提审授信记录
     *
     * @param channel     渠道
     * @param applySerial 渠道进件流水号
     * @return 进件结果
     */
    public CreditApplyRecord findCreditApplyRecord(String channel, String applySerial) {
        return creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial);
    }

    /**
     * 获取借款记录
     *
     * @param channel     渠道
     * @param applySerial 渠道进件流水号
     * @return 进件结果
     */
    public LendRecord findLendApplyRecord(String channel, String applySerial) {
        return lendRecordService.queryByChannelParam(channel, applySerial, null);
    }



    public ZhxCreditSyncResp getZhxCreditSyncResp(String channel, String applySerial) {
        CreditApplyBO creditApplyBO = creditApplyService.loadCreditApplyBO(channel, applySerial);
        ZhxCreditStatus status = ZhxCreditStatus.getByInnerStatus(creditApplyBO.getCreditApplyStatus());
        ZhxCreditSyncResp zhxCreditSyncResp = new ZhxCreditSyncResp();
        zhxCreditSyncResp.setApplySerial(creditApplyBO.getApplySerial());
        zhxCreditSyncResp.setCreditStatus(status);
        Integer code = Optional.ofNullable(creditApplyBO.getCode()).map(ResponseEnum::getCode).orElse(ResponseEnum.SUCCESS.getCode());
        zhxCreditSyncResp.setCode(code);
        zhxCreditSyncResp.setMsg(creditApplyBO.getMsg());
        return zhxCreditSyncResp;

    }

    public ZhxLendSyncResp ZhxLendSyncResp(String channel, String applySerial) {
        LendRecord lendRecord = lendRecordService.queryByChannelParam(channel, applySerial, null);
        ZhxLendSyncResp zhxLendSyncResp = new ZhxLendSyncResp();
        zhxLendSyncResp.setLendStatus(ZhxLendStatus.getByInnerStatus(lendRecord.getLoanStatus()));
        zhxLendSyncResp.setApplySerial(lendRecord.getChannelLendSerial());
        Integer code = Optional.ofNullable(lendRecord.getCode()).map(ResponseEnum::getCode).orElse(ResponseEnum.SUCCESS.getCode());
        zhxLendSyncResp.setCode(code);
        zhxLendSyncResp.setMsg(lendRecord.getMessage());
        return zhxLendSyncResp;
    }

    /**
     * 补充信息
     *
     * @param creditSupplementInfoBo 补充信息
     */
    public void supplement(CreditSupplementInfoBo creditSupplementInfoBo) {
        // 变更用户手机号
        String newMobile = Optional.ofNullable(creditSupplementInfoBo).map(CreditSupplementInfoBo::getUserBaseInfo).map(UserBaseInfo::getMobile).orElse(null);
        if (StringUtils.isNotBlank(newMobile)) {
            final IUserDelegator userDelegator = delegatorFactory.getDelegator(IUserDelegator.class);
            userDelegator.changeMobile(creditSupplementInfoBo.getUid(), creditSupplementInfoBo.getChannel(), newMobile);
            userRepository.updateMobile(creditSupplementInfoBo.getChannel(), creditSupplementInfoBo.getUid(), newMobile);
        }
        final IApplyCenterDelegator applyCenterDelegator = delegatorFactory.getDelegator(IApplyCenterDelegator.class);
        // 提交补充
        applyCenterDelegator.sceneSupplyment(creditSupplementInfoBo);
    }
}
