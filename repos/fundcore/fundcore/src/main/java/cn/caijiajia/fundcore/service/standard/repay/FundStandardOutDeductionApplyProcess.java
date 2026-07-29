package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liuhai
 * @Date : 2023/6/19
 * 标准扣款指令申请节点
 */
@Slf4j
@Service
public class FundStandardOutDeductionApplyProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {
    private static final List<String> bankList = Lists.newArrayList("NJBANK");
    private static final List<String> assetIdList = Lists.newArrayList("NJBANK_ZHX_LHHK", "NJBANK_SXJJXZ_LHHK");
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        //1.判断资方是否在所需范围，在的话调用申请网关
        //2.返回成功走到下一步
        if (StringUtils.isEmpty(repayTransBo.getRepayApplyNo())) {
            String repayNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);
            repayTransBo.setRepayApplyNo(repayNo);
        }
        if (bankList.contains(repayTransBo.getBank())) {
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), repayTransBo.getStageNoList());
            //排除已经代偿的还款请求
            if (stagePlans.stream().anyMatch(e -> (e.getIsMargin() != null && e.getIsMargin()))) {
                return createSuccessProcessResult();
            }
            //灵活还款排除线下还款
            if (repayTransBo.getRepayReq().getExt() != null && repayTransBo.getRepayReq().getExt().containsKey("channel")) {
                if (assetIdList.contains(repayTransBo.getAssetId()) && "OFFLINE_REPAY".equals(repayTransBo.getRepayReq().getExt().get("channel"))) {
                    return createSuccessProcessResult();
                }
            }
            String reqStr = JSONObject.toJSONString(repayTransBo);
            TransCodeEnum transCodeEnum = TransCodeEnum.DEDUCTION_APPLY;
            fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), transCodeEnum, reqStr, RepayResult.class);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
