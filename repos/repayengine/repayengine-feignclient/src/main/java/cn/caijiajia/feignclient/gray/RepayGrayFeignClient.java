package cn.caijiajia.feignclient.gray;

import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 支持灰度调用的接口列表
 *
 * @author lujie
 * @date 2019-09-14 15:23
 */
@Service("repayGrayFeignClient")
public class RepayGrayFeignClient {

    private final static String REPAY_APLLY_API_NAME = "repayApply";
    @Autowired
    private RepayFeignClient repayFeignClient;
    @Autowired
    private GrayApiConfigs grayApiConfigs;


    /**
     * 支持灰度调用的还款提交接口
     */
    public RepayApplySubmitResp repay(RepayApplySubmitReq request) {
        RepayApplyReq repayApplyReq = RepayApplyReq.builder().build();
        BeanUtils.copyProperties(request, repayApplyReq);
        repayApplyReq.setRepayCategory(RepayType.isByAmount(request.getRepayType()) ? RepayCategory.BILL : RepayCategory.STAGE);

        List<RepayApplyReq.PayTool> payToolList = request.getPayItemList().stream().map(payItem -> buildPayTool(payItem)).collect(Collectors.toList());

        repayApplyReq.setPayToolList(payToolList);
        //根据灰度条件构建目标 ApiName
        String apiName = fetchRepayApiName(grayApiConfigs, repayApplyReq);

        if (CollectionUtils.isNotEmpty(request.getStagePlanItemList())) {
            List<RepayApplyReq.StageRepayApply> stageRepayApplyList = request.getStagePlanItemList().stream().map(stagePlanItem -> buildStageRepayApply(stagePlanItem)).collect(Collectors.toList());
            repayApplyReq.setStageRepayApplyList(stageRepayApplyList);
            //主动还款根据提前结清流程进行灰度
            apiName = fetchRepayApiNameV3(apiName, "/apply_submit/v3.0.0", repayApplyReq);
        }

        return repayFeignClient.repayApply(request);
    }

    private RepayApplyReq.StageRepayApply buildStageRepayApply(RepayApplySubmitReq.StagePlanItem stagePlanItem) {
        return RepayApplyReq.StageRepayApply.builder()
                .stageNo(stagePlanItem.getStageNo())
                .stageOrderNo(stagePlanItem.getStageOrderNo())
                .stagePlanNo(stagePlanItem.getStagePlanNo())
                .amount(stagePlanItem.getAmount())
                .build();
    }

    private RepayApplyReq.PayTool buildPayTool(RepayApplySubmitReq.PayItem payItem) {
        return RepayApplyReq.PayTool.builder()
                .payType(payItem.getPayType())
                .payInstrumentNo(payItem.getPayInstrumentNo())
                .payAmount(payItem.getPayAmount())
                .build();
    }

    /**
     * 根据灰度条件判断应该走的还款接口
     *
     * @param grayApiConfigs 灰度配置
     * @param request        接口请求参数
     */
    private String fetchRepayApiName(GrayApiConfigs grayApiConfigs, RepayApplyReq request) {
        GrayApiConfigs.AssetGrayApiSetting repayApplyGrayApiConfig = grayApiConfigs.defaultIfNull().get(REPAY_APLLY_API_NAME);
        String defaultApiName = repayApplyGrayApiConfig.getDefaultApiName();
        String grayApiName = repayApplyGrayApiConfig.getGrayApiName();
        Map<String, List<String>> grayApiDimension = repayApplyGrayApiConfig.getGrayApiDimension();
        Boolean grayByRepayCategory = grayApiDimension.get("repayCategory").contains(request.getRepayCategory().name());
        List<String> payToolNameList = request.getPayToolList()
                .stream()
                .map(RepayApplyReq.PayTool::getPayType)
                .map(PayType::name)
                .collect(Collectors.toList());

        Boolean grayByPayType = grayApiDimension.get("payType").stream().anyMatch(item -> payToolNameList.contains(item));
        if (grayByRepayCategory && grayByPayType) {
            return grayApiName;
        }
        return defaultApiName;
    }


    private String fetchRepayApiNameV3(String defaultApiName, String grayApiName, RepayApplyReq request) {
        if (CollectionUtils.isEmpty(grayApiConfigs.getGrayApiV3UidPrefix())) {
            return grayApiName;
        }
        String resultApiName = defaultApiName;
        for (String uidPrefix : grayApiConfigs.getGrayApiV3UidPrefix()) {
            if (request.getUid().startsWith(uidPrefix)) {
                resultApiName = grayApiName;
                break;
            }
        }
        return resultApiName;
    }
}
