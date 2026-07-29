package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmRepayFailCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRepayQueryResponse;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultNotifyService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 度小满还款结果通知
 * @author wuxiaoxing
 * @date 2022/11/6 17:11
 */
@Slf4j
@Service
public class DxmRepayResultNotifyServiceImpl implements IRepayResultNotifyService {

    @Autowired
    private DxmRepayService dxmRepayService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    /**
     * 处理还款结果通知
     * 当还款订单处理完成后，此方法用于构建详细的还款信息并通知借贷平台
     *
     * @param repayOrder 还款订单信息，包含还款结果和详细信息
     * @param lendOrder 借贷订单信息，与还款订单关联
     * @param orderInfoResp 订单信息响应，可能包含额外的订单详情
     */
    @Override
    public void repayResultNotify(RepayOrder repayOrder, LendOrder lendOrder, OrderInfoResp orderInfoResp) {
        // 解析还款订单的结果信息，转换为还款申请响应对象
        RepayApplyResultResp repayApplyResultResp = JSON.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class);

        // 过滤出扣款成功的阶段计划
        List<StagePlanVo> stagePlanVos = repayApplyResultResp.getRepayDetailList().stream()
                .filter(e -> DeductStatus.DEDUCT_SUCCESS.equals(e.getDeductStatus()) || DeductStatus.RECORD_SUCCESS.equals(e.getDeductStatus()))
                .collect(Collectors.toList());

        // 计算扣款成功的总金额和本金
        int successAmount = stagePlanVos.stream().mapToInt(StagePlanVo::getRepayAmount).sum();
        int successPrincipal = stagePlanVos.stream().mapToInt(StagePlanVo::getPrinciple).sum();

        // 解析还款订单的扩展信息，转换为还款提交请求对象
        RepaySubmitRequest repaySubmitRequest = JSON.parseObject(repayOrder.getExtInfo(), RepaySubmitRequest.class);
        // 构建银行信息
        DxmRepayQueryResponse.BankcardInfo bankcardInfo = DxmRepayQueryResponse.BankcardInfo.builder()
                .bankcard(repaySubmitRequest.getCardNo())
                .bankName(repaySubmitRequest.getBankName())
                .build();

        // 获取实际还款金额，如果未提供则默认为0
        Long realRepaymentAmount = 0L;
        if(Objects.nonNull(repaySubmitRequest.getRealRepaymentAmount())){
            realRepaymentAmount = repaySubmitRequest.getRealRepaymentAmount();
        }

        // 构建还款查询响应对象
        DxmRepayQueryResponse dxmRepayQueryResponse = DxmRepayQueryResponse.builder()
                .repayOrderId(repayOrder.getSerial())
                .instLoanId(lendOrder.getSerial())
                .customerId(Long.valueOf(lendOrder.getCuid()))
                .instRepayOrderId(repayOrder.getSerial())
                .repaymentAmount((long) successAmount)
                .repaymentPrincipalAmount((long) successPrincipal)
                .repaymentWay(1)
                .status(dxmRepayService.convertRepayStatus(repayOrder.getStatus(),realRepaymentAmount, repayApplyResultResp))
                .repaymentRealTime(DateUtil.convert2Str(repayApplyResultResp.getUpdateAt(), DateUtil.STANDARD_DATE_TIME_FORMAT))
                .repayDate(DateUtil.convert2Str(repayApplyResultResp.getUpdateAt(), DateUtil.STANDARD_DATE_FORMAT))
                .bankcardInfo(bankcardInfo)
                .build();

        // 如果成功还款金额小于等于0，则设置失败原因代码和信息
        if(successAmount <= 0){
            dxmRepayQueryResponse.setReasonCode(DxmRepayFailCode.P0007.getCode());
            dxmRepayQueryResponse.setReasonMsg(repayOrder.getMessage());
        }

        // 通知借贷平台还款结果
        dxmRepayService.repayResultNotify(lendOrder.getChannel(), dxmRepayQueryResponse);
    }
}
