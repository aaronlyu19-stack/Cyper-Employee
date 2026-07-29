package cn.caijiajia.payment.controller.mgr;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.req.MerchantReq;
import cn.caijiajia.payment.common.resp.CommonMgrResp;
import cn.caijiajia.payment.common.resp.MerchantResp;
import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.bo.manage.mgr.MerchantBo;
import cn.caijiajia.payment.service.manage.MerchantConfigService;
import cn.caijiajia.payment.util.InputFilter;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.payment.common.constant.BPMConstant.ENCRYPT_STR;

@Api(value = "商户号配置接口")
@Slf4j
@RestController
@RequestMapping("/merchantConfig")
public class MerchantConfigController {
    @Autowired
    private PayPropertyValidator validator;
    @Autowired
    private MerchantConfigService merchantConfigService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private PaymentConfigs paymentConfigs;

    @ApiOperation(value = "商户号配置列表查询")
    @PostMapping(value = "/list")
    public PageResp<MerchantResp> getMerchantConfigList(@RequestBody MerchantReq merchantReq){
        MerchantBo merchantBo = buildMerchantBo(merchantReq);
        PageResp<MerchantBo> merchantBoPageResp = merchantConfigService.getMerchantConfigList(merchantBo);

        List<MerchantResp> merchantRespList = buildMerchantRespList(merchantBoPageResp.getData());

        return PageResp.<MerchantResp>builder().pageNum(merchantBoPageResp.getPageNum())
                .totalPage(merchantBoPageResp.getTotalPage())
                .total(merchantBoPageResp.getTotal())
                .data(merchantRespList)
                .build();
    }

    @ApiOperation(value = "新增商户号配置")
    @PostMapping(value = "/add")
    public CommonMgrResp addMerchantConfig(@RequestBody MerchantReq merchantReq){
        validator.validate(merchantReq);
        MerchantBo merchantBo = buildMerchantBo(merchantReq);
        merchantConfigService.addMerchantConfig(merchantBo);
        return CommonMgrResp.builder().errorCode(0).success(true).build();

    }

    @ApiOperation(value = "更新商户号配置")
    @PostMapping(value = "/update")
    public CommonMgrResp updateMerchantConfig(@RequestBody MerchantReq merchantReq){
        validator.validate(merchantReq);
        MerchantBo merchantBo = buildUpdatedMerchantBo(merchantReq);
        merchantConfigService.updateMerchantConfig(merchantBo);
        return CommonMgrResp.builder().errorCode(0).success(true).build();
    }

    @ApiOperation(value = "获取商户号配置详情")
    @GetMapping(value = "/detail")
    public MerchantResp getMerchantConfigDetail(@RequestParam(value = "merchantId") String merchantId,@RequestParam(value = "payChannel")String payChannel){
        Assert.hasText(merchantId,"merchantId不能为空");
        Assert.hasText(payChannel,"payChannel不能为空");
        MerchantBo merchantBo = merchantConfigService.getMerchantConfigDetail(merchantId,payChannel);
        MerchantResp merchantResp = new MerchantResp();
        BeanUtils.copyProperties(merchantBo,merchantResp);

        // 数据脱敏
        selfEncrypt(merchantResp);
        return merchantResp;
    }

    private MerchantBo buildMerchantBo(MerchantReq merchantReq){
        Assert.notNull(merchantReq,"merchantReq不能为空");
        merchantReq.setSort(InputFilter.filterSpecialCharacters(merchantReq.getSort()));
        merchantReq.setOrder(InputFilter.filterSpecialCharacters(merchantReq.getOrder()));
        MerchantBo merchantBo = modelMapper.map(merchantReq,MerchantBo.class);
        return merchantBo;
    }

    private List<MerchantResp> buildMerchantRespList(List<MerchantBo> merchantBoList){
        if (CollectionUtils.isEmpty(merchantBoList)){
            return new ArrayList<>();
        }
        List<MerchantResp> merchantRespList = new ArrayList<>(merchantBoList.size());
        merchantBoList.forEach(merchantBo -> {
            MerchantResp merchantResp = modelMapper.map(merchantBo,MerchantResp.class);
            merchantResp.setPayChannelMerchantIdCode(StringUtils.join(merchantBo.getPayChannel().name(), "_", merchantBo.getMerchantId()));
            merchantRespList.add(merchantResp);
        });
        return merchantRespList;
    }

    /**
     * payment 敏感字段payment自己脱敏
     *
     * @param merchantResp
     * @return
     */
    public MerchantResp selfEncrypt(MerchantResp merchantResp) {
       if (Objects.isNull(merchantResp)){
           return merchantResp;
       }
       if(StringUtils.isBlank(merchantResp.getMerchantConfig())){
           return merchantResp;
       }
       Map<String, PayChannelField> fieldMap = JSON.parseObject(merchantResp.getMerchantConfig(),new TypeReference<Map<String,PayChannelField>>(){});
        if (!MapUtils.isEmpty(fieldMap)){
            // 商户信息敏感字段加密
            fieldMap.forEach((k, v) -> {
                if (PayChannelFieldType.FILE.name().equals(v.getType().name())) {
                    // 文件类型，文件名称保持原装
                    if (v.getValue().startsWith(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX)) {
                        v.setValue(v.getValue().split(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX)[1]);
                    }
                }
                if (paymentConfigs.getMerchIdConfigInfoEncryptKey().contains(k)) {
                    if (!StringUtils.isBlank(v.getValue())) {
                        v.setValue(ENCRYPT_STR);
                    }
                }
            });
        }
        merchantResp.setMerchantConfig(JSON.toJSONString(fieldMap));
        return merchantResp;
    }

    /**
     * 替换调前端带过来的脱敏信息
     * @param merchantReq
     */
    private MerchantBo buildUpdatedMerchantBo(MerchantReq merchantReq) {
        MerchantBo merchantBo = buildMerchantBo(merchantReq);
        if (StringUtils.isBlank(merchantBo.getMerchantConfig())){
            return merchantBo;
        }
        MerchantBo beforeMerchantBo = merchantConfigService.getMerchantConfigDetail(merchantReq.getMerchantId(),merchantReq.getPayChannel().name());
        Map<String, PayChannelField> fieldEncrypt = JSON.parseObject(merchantBo.getMerchantConfig(),new TypeReference<Map<String,PayChannelField>>(){});;
        Map<String, PayChannelField> dbFieldEncrypt = JSON.parseObject(beforeMerchantBo.getMerchantConfig(),new TypeReference<Map<String,PayChannelField>>(){});;
        fieldEncrypt.forEach((k, v) -> {
            if (!MapUtils.isEmpty(dbFieldEncrypt)) {
                if (!PayChannelFieldType.FILE.equals(v.getType())) {
                    if (v.getValue().contains(ENCRYPT_STR)) {
                        PayChannelField payChannelField = dbFieldEncrypt.get(k);
                        v.setValue(payChannelField.getValue());
                    }
                }
            }
        });
        merchantBo.setMerchantConfig(JSON.toJSONString(fieldEncrypt));
        return merchantBo;
    }

}
