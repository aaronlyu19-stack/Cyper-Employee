package cn.caijiajia.fundcore.service.standard.creditportrait.focusloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.idcardchange.IdCardChangeResult;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.CONTRACT_INFO;

/**
 * xd更新影像文件同步
 *
 * @author huchen
 * @date 2025/05/15
 */
@Slf4j
@Service
public class FundStandardXdUpdateImageSynFileProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    protected FundGatewayAdaptor fundGatewayAdaptor;
    private static final List<StatusEnum> DONE_STATUS = Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL);
    private static final String RET_CODE = "NOT_NOTIFY_FILE";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        IdCardChangeResult changeResult = lendTransBo.getIdCardChangeResult();
        // 如果补件接口返回用户不存在 则无需通知文件地址
        if (Objects.equals(changeResult.getRetCode(), RET_CODE)) {
            return createSuccessProcessResult();
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.BIZ_SERIAL, UUID.randomUUID().toString());
        dataJson.put(GwParamKeyConstant.UID, lendTransBo.getUid());
        dataJson.put(GwParamKeyConstant.BANK, lendTransBo.getBank());
        dataJson.put(GwParamKeyConstant.APPLY_NO, sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.ID_CARD_CHANGE_NOTIFY));
        dataJson.put(GwParamKeyConstant.BIZ_SUPPORT, lendTransBo.getBizSupport());
        dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
        // 协议照片名称信息
        dataJson.put(CONTRACT_INFO, lendTransBo.getContractNames());

        changeResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(),
                TransCodeEnum.UPLOAD_FILE, dataJson.toJSONString(), IdCardChangeResult.class);
        if (changeResult == null || !DONE_STATUS.contains(changeResult.getStatus())) {
            return createPausedProcessResult("用户证件变更通知失败，稍后重试");
        }
        lendTransBo.setIdCardChangeResult(changeResult);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
