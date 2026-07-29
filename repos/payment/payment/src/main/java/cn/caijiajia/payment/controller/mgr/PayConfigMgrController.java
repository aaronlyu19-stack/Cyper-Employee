package cn.caijiajia.payment.controller.mgr;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.validation.Valid;

import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.domain.bo.manage.mgr.BizCodeConfigDetailBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.BizTypeAndMerchantIdBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.MerchantIdInfoBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.PayBizConfigBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.PayChannelInfoBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.PayChannelMerchantIdInfoBo;
import cn.caijiajia.payment.domain.bo.manage.req.QueryMerchantIdDetailReq;
import cn.caijiajia.payment.domain.bo.manage.req.SaveBizCodeConfigReq;
import cn.caijiajia.payment.domain.bo.manage.req.SubmitMerchantIdInfoReq;
import cn.caijiajia.payment.domain.bo.manage.resp.BizCodeConfigListRep;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.dto.QueryBizCodeConfigReq;
import cn.caijiajia.payment.service.common.kms.KmsService;
import cn.caijiajia.payment.service.configmanage.payconfig.IPayConfigMgrService;
import cn.caijiajia.payment.service.configmanage.payconfig.MerchantAttachmentService;
import cn.caijiajia.payment.util.FieldConverter;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.modelmapper.ModelMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Created by zengxiaojie on 2019/6/19.
 */
@Api(description = "bizCode配置接口")
@RestController
@RequestMapping("/payConfig")
public class PayConfigMgrController {

    @Autowired
    private IPayConfigMgrService payConfigMgrService;

    @Autowired
    private MerchantAttachmentService attachmentService;

    @Autowired
    private FieldConverter fieldConverter;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private KmsService kmsService;

    private static final String SUCCESS = "success";

    /**
     * 获取支付渠道列表
     *
     * @return
     */
    @ApiOperation("获取支付渠道列表")
    @RequestMapping(value = "/getPayChannelList", method = RequestMethod.POST)
    public List<PayChannelInfoBo> getPayChannelList(String payChannel) {
        return payConfigMgrService.getPayChannels(payChannel);
    }

    /**
     * 获取支付渠道详情
     *
     * @return
     */
    @ApiOperation("获取支付渠道详情")
    @RequestMapping(value = "/getPayChannelDetail", method = RequestMethod.POST)
    public PayChannelInfoBo getPayChannelDetail(String payChannel) {
        return payConfigMgrService.getPayChannelDetail(payChannel);
    }

    /**
     * 根据渠道获取商户号配置
     *
     * @param payChannel
     * @return
     */
    @ApiOperation("根据渠道获取商户号配置")
    @RequestMapping(value = "/getMerchantIdInfoList", method = RequestMethod.POST)
    public List<PayChannelMerchantIdInfoBo> getMerchantIdInfoList(String payChannel) {
        return payConfigMgrService.queryMerchantIdList(payChannel);
    }

    /**
     * 商户号提交
     *
     * @param req
     */
    @ApiOperation("商户号提交(新增或修改的保存)")
    @RequestMapping(value = "/submitMerchantId", method = RequestMethod.POST)
    public Map<String, String> submitMerchantIdInfo(@RequestBody @Valid SubmitMerchantIdInfoReq req) {
        MerchantIdInfo merchantIdInfo = modelMapper.map(req, MerchantIdInfo.class);
        if (Strings.isNullOrEmpty(merchantIdInfo.getMerchantDesc())) {
            merchantIdInfo.setMerchantDesc("");
        }

        // 对前端传入的参数Map 进行封装
        Map<String, Object> configMap = new HashMap<>();
        req.getMerchantConfigMap().entrySet().forEach(payChannelFieldBoEntry -> {

            Map<String, Object> paramsMap = Maps.newHashMap();
            paramsMap.put("value", payChannelFieldBoEntry.getValue().getValue());
            paramsMap.put("type", payChannelFieldBoEntry.getValue().getType());

            if (PayChannelFieldType.FILE.equals(PayChannelFieldType.valueOf(payChannelFieldBoEntry.getValue().getType()))) {
                Map<String, Object> moduleMap = Maps.newHashMap();
                // 获取上次配置的版本号
                if ("UPDATE".equals(req.getOperateType())) {
                    MerchantIdInfoBo merchantIdDetail = payConfigMgrService.getMerchantIdDetail(req.getPayChannel(), req.getMerchantId());
                    merchantIdDetail.getMerchantConfigArgs().forEach((key, payChannelFieldBo) -> {
                        if (PayChannelFieldType.FILE.name().equals(payChannelFieldBo.getType()) && key.equals(payChannelFieldBoEntry.getKey())) {
                            moduleMap.put("edition", Optional.ofNullable(payChannelFieldBo.getEdition()).orElse(0) + 1);
                        }
                    });
                } else {
                    moduleMap.put("edition", 1);
                }

                paramsMap.put("module", moduleMap);
            }

            configMap.put(payChannelFieldBoEntry.getKey(), paramsMap);
        });
        merchantIdInfo.setFieldMap(fieldConverter.toFieldMap(JSON.toJSONString(configMap)));
        merchantIdInfo.setFieldMapEncrypt(fieldConverter.toFieldMapEncrypt(JSON.toJSONString(configMap)));

        if ("ADD".equals(req.getOperateType())) {
            payConfigMgrService.addMerchantId(merchantIdInfo);
        } else {
            payConfigMgrService.updateMerchantId(merchantIdInfo);
        }

        Map<String, String> resultMap = Maps.newHashMap();
        resultMap.put("result", SUCCESS);
        return resultMap;
    }

    @ApiOperation("payment需要同步前端的业务配置")
    @RequestMapping(value = "/getPayBizConfgiBo", method = RequestMethod.GET)
    public PayBizConfigBo getPayBizConfgiBo() {

        // 分账商户类型配置
        List<PayBizConfigBo.BizConfigInfo> shareCodeTypes = Arrays.asList(ShareCodeEnum.values()).stream()
                .map(shareCodeEnum -> {
                    PayBizConfigBo.BizConfigInfo bizConfigInfo = new PayBizConfigBo.BizConfigInfo();
                    bizConfigInfo.setCode(shareCodeEnum.name());
                    bizConfigInfo.setDesc(shareCodeEnum.getDesc());
                    return bizConfigInfo;
                })
                .collect(Collectors.toList());

        return PayBizConfigBo.builder()
                .shareCodeTypes(shareCodeTypes)
                .build();
    }

    /**
     * 查询商户号明细
     *
     * @param req
     * @return
     */
    @ApiOperation("查询商户号明细")
    @RequestMapping(value = "/getMerchantIdInfoDetail", method = RequestMethod.POST)
    public MerchantIdInfoBo getMerchantIdInfoDetail(@RequestBody QueryMerchantIdDetailReq req) {
        MerchantIdInfoBo merchantIdDetail = payConfigMgrService.getMerchantIdDetail(req.getPayChannel(), req.getMerchantId());
        return kmsService.selfEncrypt(merchantIdDetail);
    }

    /**
     * 查询业务编码列表
     *
     * @param req
     * @return
     */
    @ApiOperation("查询业务编码列表")
    @RequestMapping(value = "/getBizCodeConfigList", method = RequestMethod.POST)
    public BizCodeConfigListRep getBizCodeConfigList(@RequestBody QueryBizCodeConfigReq req) {
        if (req.getPageNum() == 0) {
            req.setPageNum(1);
        }

        if (req.getPageSize() == 0) {
            req.setPageSize(10);
        }
        return payConfigMgrService.getBizCodeConfigList(req);
    }

    /**
     * 根据渠道查询支持的业务类型
     */
    @ApiOperation("根据渠道查询支持的业务类型")
    @RequestMapping(value = "getBizTypeAndMerchantId", method = RequestMethod.POST)
    public BizTypeAndMerchantIdBo getBizTypeAndMerchantIdByPayChannel(String payChannel) {
        return payConfigMgrService.getBizTypeAndMerchantId(payChannel);
    }

    /**
     * 提交业务编码(新增、修改)
     * 老的配置页面，已废弃
     *
     * @param req
     */
    @Deprecated
    @ApiOperation("提交业务编码(新增、修改)")
    @RequestMapping(value = "/submitBizCodeConfig", method = RequestMethod.POST)
    public Map<String, String> submitBizCodeConfig(@RequestBody @Valid SaveBizCodeConfigReq req) {
        if (Strings.isNullOrEmpty(req.getBizDesc())) {
            req.setBizDesc("");
        }

        if ("ADD".equals(req.getOperateType())) {
            payConfigMgrService.addBizCodeConfig(req);
        } else if ("UPDATE".equals(req.getOperateType())) {
            payConfigMgrService.updateBizCodeConfig(req);
        }
        Map<String, String> resultMap = Maps.newHashMap();
        resultMap.put("result", SUCCESS);

        return resultMap;
    }

    /**
     * 查询业务编码详情
     *
     * @param bizCode
     * @return
     */
    @ApiOperation("查询业务编码详情")
    @RequestMapping(value = "/getBizCodeConfigDetail", method = RequestMethod.POST)
    public BizCodeConfigDetailBo getBizCodeConfigDetail(String bizCode) {
        return payConfigMgrService.getBizCodeConfigDetail(bizCode);
    }

    @ApiOperation("商户文件上传")
    @RequestMapping(value = "upload/merchant/attachment", method = RequestMethod.POST)
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file, @RequestParam("payChannel") String payChannel,@RequestParam("fileKeyName") String fileKeyName) {
        return this.attachmentService.uploadAttachment(file, payChannel, fileKeyName);
    }

}
