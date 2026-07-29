package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.QficoAssessResult;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.QficoType;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxQficoApplyRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxQficoApplyResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxQficoQueryRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxQficoQueryResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxUserInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxBizResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.BankCardInfo;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.hutool.json.JSONUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <pre>
 * 360数科智信信用分相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/3/23
 */
@Service
public class SkzxQficoService {

    @Resource
    private CommonService commonService;

    /**
     * 授信信用分评估申请
     *
     * @param lawId
     * @param creditApplyNo
     * @param skzxUserInfo
     * @return
     */
    public SkzxQficoApplyResponse qficoCreditApply(String lawId, String creditApplyNo, SkzxUserInfo skzxUserInfo) {
        final SkzxQficoApplyRequest qficoApplyRequest = SkzxQficoApplyRequest.builder()
                .qficoApplyNo(lawId)
                .name(skzxUserInfo.getName())
                .mobile(skzxUserInfo.getMobile())
                .idCardNo(skzxUserInfo.getIdCardNo())
                .type(QficoType.CREDIT.name().toLowerCase())
                .businessNo(creditApplyNo)
                .build();
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "applyQFICO");
        final SkzxBizResponse skzxBizResponse = commonService.egressPost(SystemChannel.SKZX.getChannel(), "applyQFICO", qficoApplyRequest, null, SkzxBizResponse.class);
        if (skzxBizResponse != null) {
            final String output = skzxBizResponse.getOutput();
            if (StringUtils.isNotBlank(output) && JSONUtil.isJson(output)) {
                return JSONUtil.toBean(output, SkzxQficoApplyResponse.class);
            }
        }
        return SkzxQficoApplyResponse.builder()
                .qficoApplyNo(lawId)
                .assessResult(QficoAssessResult.F.name())
                .build();
    }

    /**
     * 授信信用分评估结果查询
     *
     * @param lawId
     * @param skzxUserInfo
     * @return
     */
    public SkzxQficoQueryResponse qficoCreditResult(String lawId, SkzxUserInfo skzxUserInfo) {
        final SkzxQficoQueryRequest qficoQueryRequest = SkzxQficoQueryRequest.builder()
                .qficoApplyNo(lawId)
                .name(skzxUserInfo.getName())
                .mobile(skzxUserInfo.getMobile())
                .idCardNo(skzxUserInfo.getIdCardNo())
                .type(QficoType.CREDIT.name().toLowerCase())
                .build();
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "queryQFICOResult");
        final SkzxBizResponse skzxBizResponse = commonService.egressPost(SystemChannel.SKZX.getChannel(), "queryQFICOResult", qficoQueryRequest, null, SkzxBizResponse.class);
        if (skzxBizResponse != null) {
            final String output = skzxBizResponse.getOutput();
            if (StringUtils.isNotBlank(output) && JSONUtil.isJson(output)) {
                return JSONUtil.toBean(output, SkzxQficoQueryResponse.class);
            }
        }
        return SkzxQficoQueryResponse.builder()
                .qficoApplyNo(lawId)
                .assessResult(QficoAssessResult.F.name())
                .build();
    }

    /**
     * 借款信用分评估申请
     *
     * @param lawId
     * @param loanApplyNo
     * @param bankCardInfo
     * @return
     */
    public SkzxQficoApplyResponse qficoLendApply(String lawId, String loanApplyNo, BankCardInfo bankCardInfo) {
        final SkzxQficoApplyRequest qficoApplyRequest = SkzxQficoApplyRequest.builder()
                .qficoApplyNo(lawId)
                .name(bankCardInfo.getUserName())
                .mobile(bankCardInfo.getUserMobile())
                .idCardNo(bankCardInfo.getIdCardNo())
                .type(QficoType.LOAN.name().toLowerCase())
                .businessNo(loanApplyNo)
                .build();
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "applyQFICO");
        final SkzxBizResponse skzxBizResponse = commonService.egressPost(SystemChannel.SKZX.getChannel(), "applyQFICO", qficoApplyRequest, null, SkzxBizResponse.class);
        if (skzxBizResponse != null) {
            final String output = skzxBizResponse.getOutput();
            if (StringUtils.isNotBlank(output) && JSONUtil.isJson(output)) {
                return JSONUtil.toBean(output, SkzxQficoApplyResponse.class);
            }
        }
        return SkzxQficoApplyResponse.builder()
                .qficoApplyNo(lawId)
                .assessResult(QficoAssessResult.F.name())
                .build();
    }

    /**
     * 借款信用分评估结果查询
     *
     * @param lawId
     * @param bankCardInfo
     * @return
     */
    public SkzxQficoQueryResponse qficoLendResult(String lawId, BankCardInfo bankCardInfo) {
        final SkzxQficoQueryRequest qficoQueryRequest = SkzxQficoQueryRequest.builder()
                .qficoApplyNo(lawId)
                .name(bankCardInfo.getUserName())
                .mobile(bankCardInfo.getUserMobile())
                .idCardNo(bankCardInfo.getIdCardNo())
                .type(QficoType.LOAN.name().toLowerCase())
                .build();
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "queryQFICOResult");
        final SkzxBizResponse skzxBizResponse = commonService.egressPost(SystemChannel.SKZX.getChannel(), "queryQFICOResult", qficoQueryRequest, null, SkzxBizResponse.class);
        if (skzxBizResponse != null) {
            final String output = skzxBizResponse.getOutput();
            if (StringUtils.isNotBlank(output) && JSONUtil.isJson(output)) {
                return JSONUtil.toBean(output, SkzxQficoQueryResponse.class);
            }
        }
        return SkzxQficoQueryResponse.builder()
                .qficoApplyNo(lawId)
                .assessResult(QficoAssessResult.F.name())
                .build();
    }
}
