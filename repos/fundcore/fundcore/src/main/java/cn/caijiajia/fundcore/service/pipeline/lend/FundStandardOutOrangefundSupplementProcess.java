//package cn.caijiajia.fundcore.service.pipeline.lend;
//
//import cn.caijiajia.bankgateway.common.constant.SupplementItemEnum;
//import cn.caijiajia.bizflow.common.api.ProcessContext;
//import cn.caijiajia.bizflow.common.api.ProcessResult;
//import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
//import cn.caijiajia.filegw.common.req.FileGwTransferReq;
//import cn.caijiajia.filegw.common.req.SubFileTransferReq;
//import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
//import cn.caijiajia.framework.exceptions.CjjClientException;
//import cn.caijiajia.fundcore.bo.common.CommonResult;
//import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
//import cn.caijiajia.fundcore.bo.log.LogPayLoad;
//import cn.caijiajia.fundcore.configuration.Configs;
//import cn.caijiajia.fundcore.constant.ErrorResponse;
//import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
//import cn.caijiajia.fundcore.domain.CreditInfo;
//import cn.caijiajia.fundcore.enums.StatusEnum;
//import cn.caijiajia.fundcore.enums.TransCodeEnum;
//import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
//import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
//import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
//import cn.caijiajia.fundcore.service.standard.infoupload.build.FundStandardFileGwTransferReqBuilder;
//import cn.caijiajia.fundcore.util.substitutor.LoggerUtil;
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections4.CollectionUtils;
//import org.apache.commons.collections4.MapUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.Map;
//import java.util.Objects;
//
//import static cn.caijiajia.fundcore.constant.CommonConstant.SUPPLEMENT_BEFORE_LEND;
//import static java.util.stream.Collectors.toList;
//
///**
// * 桔子分期放款前补件
// *
// * @author liuchenglong
// * @date 2023/06/28/14:45
// */
//@Slf4j
//@Service
//public class FundStandardOutOrangefundSupplementProcess extends BaseBizFlowProcess<LendTransBo> {
//
//    @Autowired
//    private Configs configs;
//    @Autowired
//    private CreditInfoService creditInfoService;
//    @Autowired
//    private FundGatewayAdaptor fundGatewayAdaptor;
//
//    @Autowired
//    private FundStandardFileGwTransferReqBuilder fileGwTransferReqBuilder;
//    @Autowired
//    private FileGwTransferAdapter fileGwTransferAdapter;
//
//    @Override
//    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
//        String uid = lendTransBo.getUid();
//        String orderNo = lendTransBo.getStageOrderNo();
//        String bizSerial = lendTransBo.getBizSerial();
//        String bank = lendTransBo.getBank();
//        try {
//            if (!haveSupplementConfig(bank) || !fundNeedSupplement(uid, bank)) {
//                // 未配置补件 or 资方不需要补件
//                return createSuccessProcessResult();
//            }
//            List<FileGwTransferReq> fileGwTransferReq =
//                    fileGwTransferReqBuilder.buildFileTransferReq(lendTransBo, processContext.getFacts());
//            if (org.springframework.util.CollectionUtils.isEmpty(fileGwTransferReq)) {
//                LoggerUtil.info(log, () -> LogPayLoad.builder("资方在当前节点没有需要上传的文件",
//                        lendTransBo.getBank(), lendTransBo.getBizSupport()));
//                return createSuccessProcessResult();
//            }
//
//            // 执行补件
//            for (FileGwTransferReq req : fileGwTransferReq) {
//                FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(req);
//                if (fileGwTransferResp != null
//                        && fileGwTransferResp.isAccept()
//                        && "2000".equals(fileGwTransferResp.getCode())) {
//                    lendTransBo.getLendProcess().setDstPath(fileGwTransferResp.getDstPath());
//                    List<String> fileNames = req.getSubFileTransferReqs().stream()
//                            .map(SubFileTransferReq::getDstFileName)
//                            .collect(toList());
//                    lendTransBo.setContractNames(fileNames);
//                    continue;
//                }
//                return createPausedProcessResult(fileGwTransferResp != null ? fileGwTransferResp.getDesc() : "请求异常网关返回未空");
//            }
//
//        } catch (Exception e) {
//            LoggerUtil.warn(log, e, () -> LogPayLoad.builder("桔子分期放款前补件", bizSerial, uid, orderNo));
//            return createPausedProcessResult("桔子分期放款前补件异常");
//        }
//        return createSuccessProcessResult();
//    }
//
//    private boolean haveSupplementConfig(String bank) {
//        Map<String, List<String>> bankAssetIdList = configs.getBankAssetidList();
//        return MapUtils.isNotEmpty(bankAssetIdList)
//                && CollectionUtils.isNotEmpty(bankAssetIdList.get(SUPPLEMENT_BEFORE_LEND))
//                && bankAssetIdList.get(SUPPLEMENT_BEFORE_LEND).contains(bank);
//    }
//
//    private boolean fundNeedSupplement(String uid, String bank) {
//        JSONObject params = new JSONObject();
//        CreditInfo creditInfo = creditInfoService.queryCreditInfoByUid(uid);
//        if (creditInfo == null) {
//            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "未查询到客户授信纪录");
//
//        }
//        params.put(GwParamKeyConstant.UID, uid);
//        params.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
//        params.put(GwParamKeyConstant.CREDIT_INFO, creditInfo);
//        CommonResult lendSuppleResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.LEND_SUPPLE,
//                JSON.toJSONString(params),
//                CommonResult.class);
//        if (lendSuppleResult == null || !Objects.equals(lendSuppleResult.getStatus(), StatusEnum.SUCCESS)) {
//            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "调用资方补件查询未返回成功");
//        }
//        JSONObject result = (JSONObject) lendSuppleResult.getResult();
//        Boolean needSupplement = result.getBoolean(SupplementItemEnum.IDENTIFICATION_INFO.name());
//        return Objects.equals(needSupplement, Boolean.TRUE);
//    }
//
//    private void file(ProcessContext<LendTransBo> processContext,LendTransBo lendTransBo) {
//        lendTransBo.getSparklingStrategyOutBo().getFileGenerateConfigs();
//    }
//
//    @Override
//    public String getName() {
//        return this.getClass().getSimpleName();
//    }
//}
