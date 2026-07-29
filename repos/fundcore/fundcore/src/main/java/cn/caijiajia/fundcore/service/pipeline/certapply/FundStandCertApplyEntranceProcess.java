package cn.caijiajia.fundcore.service.pipeline.certapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDateExpressionBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.cert.CertFilePullModeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.FundStandardObtainDataService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.standcert.CertDataQueryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;

import static cn.caijiajia.fundcore.constant.cert.StandCertApplyProcessFactConstant.*;

/**
 * 证明申请，入口，数据准备
 *
 * @auth ：majc
 * @date ：2025/3/10
 **/
@Slf4j
public class FundStandCertApplyEntranceProcess extends AbstractStandCertApplyProcess {

    @Autowired
    private Configs configs;

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private CertDataQueryService certDataQueryService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private GrayReleaseService grayReleaseService;

    @Autowired
    private FundStandardObtainDataService fundStandardObtainDataService;

    @Autowired
    private ContractSignLogService contractSignLogService;


    /**
     * 初始化 证明申请的上下文信息
     * 该方法负责根据当前的业务订单信息，进行资金网关请求数据的准备，处理上下文事实，以及决定是否需要生成协议
     *
     * @param processContext 流程上下文，包含流程执行过程中的各种信息和事实
     * @param bo             业务订单信息，包含具体的业务参数和配置
     * @return ProcessResult 处理结果，指示处理是否成功以及可能的错误信息
     */
    @Override
    protected ProcessResult execute(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo bo) {
        // 根据订单号获取阶段订单信息，包括资金网关请求数据
        StageOrder order = bo.getStageOrder();
        bo.setCertDataInfo(getCertData(bo));
        // 设置执行开始时间
        bo.setExecStartDate(new Date());
        // 设置资金网关请求数据
        bo.setFundGwRequest(getData(bo, order));
        // 添加上下文 fact
        addFact(processContext, bo);
        //初始化上下文
        bo.setCertApplyResultMap(new HashMap<>());
        // 执行下一个处理步骤
        return next();
    }


    /**
     * 根据申请证书请求匹配证书数据信息
     * 此方法根据不同的证书类型和条件来选择合适的证书数据信息
     *
     * @return 返回匹配到的证书数据信息对象，如果没有匹配到则返回null
     */
    private CertDataInfo getCertData(FundCertApplyBo bo) {
        // 创建证书数据信息查询对象并设置查询条件
        CertDataInfoBo certDataInfoBo = new CertDataInfoBo();
        certDataInfoBo.setCertType(bo.getCertTypeEnum().name());
        certDataInfoBo.setBankCode(bo.getBank());
        certDataInfoBo.setOrderNo(bo.getOrderNo());

        // 查询符合条件的证书数据信息列表
        List<CertDataInfo> certDataInfos = certDataQueryService.listCertDataInfo(certDataInfoBo);

        // 返回匹配结果
        return certDataInfos.stream().filter(a -> bo.getBizSerial().equals(a.getRsv1())).findFirst().orElse(null);
    }

    /**
     * 根据资方配置信息添加事实到流程上下文中
     * 此方法用于根据资方配置信息判断是否需要生成合同，并设置相应的模板代码
     *
     * @param processContext 流程上下文，用于存储处理过程中的信息
     * @param bo             业务对象，包含申请信息
     */
    private void addFact(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo bo) {
        // 更新流程上下文中的事实，添加资方信息
        Map<String, Object> facts = Optional.ofNullable(processContext.getFacts()).orElse(new HashMap<>());
        facts.put("bank", bo.getBank());
        processContext.addFacts(facts);
        // 获取资方配置信息
        Map<String, Object> bankMap = configs.getBankProperties().get(bo.getBank());

        // 检查资方配置信息是否存在，并包含证明生成类型和证明模板代码列表
        if (bankMap != null && bankMap.containsKey("proofGenerateType") && bankMap.containsKey("proofTemplateCodeList")) {
            // 判断当前证明生成类型是否包含在资方配置的证明生成类型中
            if (bankMap.get("proofGenerateType").toString().contains(bo.getCertTypeEnum().name())) {
                // 设置模板代码列表，并在流程上下文中添加需要生成合同的事实
                bo.setTemplateCodeList(Arrays.asList(bankMap.get("proofTemplateCodeList").toString()));
                processContext.addFact(NEED_GENERATE_CONTRACT, YesNoEnum.YES.name());
            }
        }
        CertConfigBo certConfigBo = getCertConfigBo(bo.getBank(), bo.getCertTypeEnum().name());
        // 检查是否需要调用网关文件转换
        if (CertFilePullModeEnum.APPLY_2_FILEGW.name().equals(certConfigBo.getPullMode())) {
            processContext.addFact(NEED_TRANSFER_FILEGW, YesNoEnum.YES.name());
        }

        // 目前联合贷资方生成的凭证需要回灌
        if (bo.isCertNeedReCharge()) {
            // 数禾协议系统需要生成协议
            processContext.addFact(NEED_GENERATE_CONTRACT, YesNoEnum.YES.name());
            // 数禾协议系统需要生成协议
            processContext.addFact(CERT_NEED_RECHARGE, YesNoEnum.YES.name());
            // 获取凭证模板code
            contractSignLogService.insertSelectiveByContractSignLog(bo.getOrderNo(), bo.getCertTemplateCode(), bo.getBank());
        }

    }

    /**
     * 获取资方证书申请的数据
     *
     * @param bo         资方证书申请的业务对象，包含申请的相关信息
     * @param stageOrder 阶段订单对象，包含订单的相关信息
     * @return 返回包含资方证书申请数据的JSON对象
     */
    private JSONObject getData(FundCertApplyBo bo, StageOrder stageOrder) {
        // 创建一个空的JSONObject用于存储数据
        JSONObject data = new JSONObject();

        // 将证书申请业务对象放入数据中
        data.put("certApplyBo", bo);

        // 发起申请的当前时间
        data.put("agreedRepayDate", DateUtils.dateToString(bo.getExecStartDate(), DateStyle.YYYY_MM_DD));

        // 证明申请类型
        data.put("proofApplyType", bo.getCertTypeEnum().name());

        // 证明申请流水号
        data.put("applyNo", sequenceUtil.getSeqNo(bo.getBank(), BizSupportEnum.SETTLE_CERT_APPLY));

        // 取数
        JSONObject gwData = grayReleaseService.execute(stageOrder.getUid(), stageOrder.getFund(), stageOrder.getAssetId(),
                () -> obtainDataOld(stageOrder, bo),
                () -> fundStandardObtainDataService.standardObtainDataByScene(ObtainTypeEnum.VOUCHER_APPLICATION_CHECK.name(), ObtainParamBo.builder()
                        .uid(stageOrder.getUid())
                        .cardNo(stageOrder.getLendCardNo())
                        .bank(stageOrder.getFund())
                        .assetId(stageOrder.getAssetId())
                        .lendAmount(stageOrder.getAmount())
                        .orderNo(stageOrder.getStageOrderNo())
                        .build()),
                "标准流程凭证取数-certApply");
        data.put("data", gwData);

        // 获取用户信息
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(bo.getUid());
        data.put("userApplyInfoResp", userApplyInfoResp);

        // 借据号
        data.put("loanReceiptNo", stageOrder.getLoanReceiptNo());

        // 订单
        data.put("stageOrder", stageOrder);

        // 业务日期
        data.put("bizDate", bo.getApplyFundCertReq().getBizDate());

        // 资方结清时间
        data.put("fundRepayTime", DateUtils.dateToString(stageOrder.getFundRepayTime(), DateStyle.YYYYMMDD));

        //授信信息
        data.put("creditInfo", creditInfoService.getCreditInfoUnionSnapshot(stageOrder));

        return JSONObject.parseObject(JSONObject.toJSONString(data));
    }


    /**
     * 根据订单订单和资方申请请信息获取数据
     * 此方法首先根据订单信息获取基本数据，然后根据配置信息获取自定义数据，并将两者合并返回
     *
     * @param order 订单订单对象，包含订单相关信息
     * @param bo    基金申请业务对象，包含基金申请相关信息
     * @return 返回包含基本数据和自定义数据的JSON对象
     */
    @Deprecated
    private JSONObject obtainDataOld(StageOrder order, FundCertApplyBo bo) {
        // 创建参数映射，用于获取基本数据
        Map<String, Object> params = new HashMap<>();
        params.put("uid", order.getUid());
        params.put("orderNo", order.getStageOrderNo());
        params.put("lendCardNo", order.getLendCardNo());

        // 调用服务获取基本数据
        JSONObject jsonObject = obtainDataService.obtainData(order.getFund(), ObtainTypeEnum.VOUCHER_APPLICATION_CHECK, params);

        // 自定义取数
        JSONObject selfJsonObject = null;

        // 根据银行和获取数据类型获取自定义数据配置
        List<ObtainDateExpressionBo> obtainDateExpressionBos = configs.getObtainDataBySelfConfig().get(bo.getBank() + "/" + ObtainTypeEnum.VOUCHER_APPLICATION_CHECK);

        // 如果自定义数据配置为空，则直接返回基本数据
        if (CollectionUtils.isEmpty(obtainDateExpressionBos)) {
            return jsonObject;
        }

        // 根据自定义数据配置获取自定义数据
        selfJsonObject = obtainDataService.obtainData(obtainDateExpressionBos, bo);

        // 如果基本数据为空，则返回自定义数据
        if (jsonObject == null) {
            return selfJsonObject;
        }

        // 如果自定义数据为空，则返回基本数据
        if (selfJsonObject == null) {
            return jsonObject;
        }

        // 合并基本数据和自定义数据，并返回
        jsonObject.putAll(selfJsonObject);
        return jsonObject;
    }


}
