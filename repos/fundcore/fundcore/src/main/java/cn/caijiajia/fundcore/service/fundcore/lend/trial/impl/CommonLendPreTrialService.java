package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.StageOrderTrialReq;
import cn.caijiajia.fundcore.bo.common.LendTrialBo;
import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.LendPreTrialService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * 放款前置试算服务默认实现。
 *
 * 与 {@link CommonLendTrialService} 拼装报文方式一致（fundgw 资方 groovy 按统一 schema 解析
 * messageBodyMap），但本服务专为"放款前刷新 loanTrialNo"使用：
 *   - 不写 LendTrialCacheService 缓存
 *   - 不发轻资产权益埋点
 *   - 不更新授信表利率
 *   - 直接从 LendTrialResult 取 loanTrialNo 返回
 *
 * 任何失败（网关返回 null / 业务错误 / loanTrialNo 为空）一律抛 RuntimeException
 * 由调用方（{@link cn.caijiajia.fundcore.service.standard.lend.FundStandardOutLendPreTrialProcess}）
 * catch 后置 lendPreTrialStatus=FAILED 驱动下游 LOGIC_JUDGE。
 */
@Slf4j
@Service
public class CommonLendPreTrialService implements LendPreTrialService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private Configs configs;

    @Override
    public String refreshLoanTrialNo(LendTransBo bo) {
        LendForm form = bo.getLendForm();
        String bank = form.getBank();
        String uid = form.getUid();

        StageOrderTrialReq trialReq = StageOrderTrialReq.builder()
                .uid(uid)
                .bank(bank)
                .amount(form.getAmount())
                .stage(form.getTotalStage())
                .assetId(form.getAssetId())
                .businessType(form.getBizType())
                .build();

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);

        JSONObject dataJson = obtainDataService.obtainDate(bank, ObtainTypeEnum.LOAN_TRIAL, trialReq);
        if (dataJson == null) {
            dataJson = new JSONObject();
        }
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank).assetId(form.getAssetId()).build());
        dataJson.put("creditInfo", creditInfo);

        LendTrialBo lendTrialBo = LendTrialBo.builder()
                .requestNo(sequenceUtil.getSeqNo(bank, BizSupportEnum.LEND_TRIAL))
                .trialDate(new Date())
                .channel(configs.getChannel() == null ? null : configs.getChannel().get(bank))
                .idCardNo(userInfo == null ? null : userInfo.getIdentificationNo())
                .uid(uid)
                .loanAmount(form.getAmount())
                .stageNo(form.getTotalStage())
                .data(dataJson)
                .assetId(form.getAssetId())
                .trialReq(trialReq)
                .build();

        LendTrialResult resp = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.LEND_TRIAL,
                JSONObject.toJSONString(lendTrialBo), LendTrialResult.class);

        if (resp == null) {
            throw new RuntimeException("放款前试算网关返回 null, bank=" + bank + ", uid=" + uid);
        }
        if (!Objects.equals(StatusEnum.SUCCESS, resp.getStatus())) {
            throw new RuntimeException("放款前试算资方返回失败, retCode=" + resp.getRetCode()
                    + ", retMsg=" + resp.getRetMsg());
        }
        if (StringUtils.isBlank(resp.getLoanTrialNo())) {
            throw new RuntimeException("放款前试算资方返回成功但 loanTrialNo 为空, bank=" + bank);
        }

        log.info("放款前试算成功, bank={}, uid={}, loanTrialNo={}", bank, uid, resp.getLoanTrialNo());
        return resp.getLoanTrialNo();
    }
}
