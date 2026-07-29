package cn.caijiajia.payment.client.feign.filegw;

import cn.caijiajia.filegw.common.constant.ConstantVar;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.filegw.feignclient.FilegwFeignClient;
import cn.caijiajia.payment.client.wrapper.filegw.BaseFileGwRequest;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.filegw.TransferBaseResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 文件网关适配器
 *
 * @Version 1.0
 **/
@Slf4j
@Component
public class FileGatewayAdaptor {

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private FilegwFeignClient filegwFeignClient;

    /**
     * gw配置key连接符
     */
    public static final String KEY_JOIN = "_";

    /**
     * 网关接口id
     */
    private static final String GW_INTERFACE_ID = "interfaceId";

    /**
     * 网关appId
     */
    private static final String NOT_FOUND_CONFIG_MAPPING_ERROR = "网关请求参数:{},{},找不到对应的gw映射";
    private static final String CONFIG_MAPPING_EMPTY_ERROR = "网关请求参数:{},{},gw配置参数为空";
    private static final String INVOKE_TRANSFER_ERROR = "网关接口 {} 调用文件网关异常,bizSerial:{}";
    private static final String WRAPPER_TRANSFER_RESPONSE_ERROR = "网关接口 {} message转换返回类异常,bizSerial:{}";

    /**
     * 文件网关客户端发送报文
     *
     * 文件网关处理的文件（包括读取的源文件和写入目的地址的文件）的客户端工具，支持处理不同类型的文件，支持类型有{@link cn.caijiajia.filegw.common.constant.FileResourceType}
     * 先读取上游文件，根据网关的目的资源类型配置（包括目的桶和地址）写入目的地址。
     * 如果目的资源类型是报文网关，则在写入目的桶后将目的地址传递到报文网关，由其做进一步的业务处理。
     * @param payChannelCode 资方code，必传字段
     * @param bizTypeEnumV2  业务类型，必传字段
     * @param srcPathId        文件源地址标识，可选字段
     *                       当字段为空时，文件网关转移的源文件地址从文件网关路径配置中获取，
     *                       当不为空时，文件网关直接用此地址标识作为被迁移数据源地址，此标识不限于地址，也可以文件名或其他地址标识;
     *                       以下【SRC_PATH】代指文件网关作为被迁移数据源地址。
     *                       转移的源文件是单文件时，【SRC_PATH】为文件地址；当源文件有多个，【SRC_PATH】为源文件目录；
     *                       当需要下载对方文件时，【SRC_PATH】为对方定义的地址标识，可以是文件名
     * @param extField       扩展字段，可选字段。主要包括文件地址变量键值对，以及其他附属字段，用于替换文件网关配置的变量参数。
     * @return <T> 网关返回需要转换的类
     */
    public <T extends TransferBaseResult> T sendMsg(@NotNull(message = "渠道方信息不能为空") String payChannelCode,
                                                    BizTypeEnumV2 bizTypeEnumV2, String srcPathId, String extField,
                                                    Class<T> clazz) {
        String configKey = String.join(KEY_JOIN, payChannelCode, bizTypeEnumV2.name());
        String configJsonString = Optional.ofNullable(paymentConfigs.getFileGwMapping()).map(o -> o.get(configKey)).orElse(null);
        if (StringUtils.isBlank(configJsonString)) {
            log.error(NOT_FOUND_CONFIG_MAPPING_ERROR, payChannelCode, bizTypeEnumV2);
            return null;
        }
        JSONObject fileGwConfig = JSON.parseObject(configJsonString);
        String interfaceId = fileGwConfig.getString(GW_INTERFACE_ID);
        if (StringUtils.isBlank(interfaceId)) {
            log.error(CONFIG_MAPPING_EMPTY_ERROR, payChannelCode, bizTypeEnumV2);
            return null;
        }
        FileGwTransferReq gwReq = buildGwReq(interfaceId, srcPathId, extField);
        FileGwTransferResp gwResp = filegwFeignClient.transfer(gwReq);
        return wrapperFileGwResponse(gwResp, clazz, interfaceId, gwReq.getBizSerial());
    }

    public <T extends TransferBaseResult> T sendMsgV2(BaseFileGwRequest baseFileGwRequest, Class<T> clazz) {
        String fileGWInterfaceId = baseFileGwRequest.getInterfaceId();

        Args.notBlank(fileGWInterfaceId, "interfaceId");

        String srcFilePathId = baseFileGwRequest.getSrcFilePathId();
        String reqJsonStr = baseFileGwRequest.getReqJsonStr();
        FileGwTransferReq gwReq = buildGwReq(fileGWInterfaceId, srcFilePathId, reqJsonStr);
        FileGwTransferResp gwResp;
        try {
            gwResp = filegwFeignClient.transfer(gwReq);
        } catch (Exception e) {
            log.error(String.format("%s调用文件网关异常", fileGWInterfaceId), e);
            gwResp = new FileGwTransferResp();
            gwResp.setAccept(false);
        }
        return wrapperFileGwResponseV2(gwResp, clazz, fileGWInterfaceId, gwReq.getBizSerial());
    }

    private <T extends TransferBaseResult> T wrapperFileGwResponse(FileGwTransferResp gwResp, Class<T> clazz,
                                                                   String interfaceId, String bizSerial) {
        if (gwResp == null) {
            log.warn("网关接口 {} 通信失败,bizSerial:{}", interfaceId, bizSerial);
            return null;
        }
        try {
            Map<String, Object> retExtParamsMap = gwResp.getExtField();
            Object gwData = Optional.ofNullable(retExtParamsMap).map(o -> o.get(ConstantVar.FUNDGW_RET_PARAMS)).orElse(null);
            T resp = JSONObject.parseObject(JSON.toJSONString(gwData), clazz);
            if (resp == null) {
                resp = clazz.newInstance();
            }
            String status = gwResp.isAccept() ? TransResultStatus.SUCCESS.name() : TransResultStatus.FAILED.name();
            resp.setStatus(status);
            resp.setCode(gwResp.getCode());
            resp.setMessage(gwResp.getDesc());
            resp.setBizSerial(gwResp.getBizSerial());
            return resp;
        } catch (Exception e) {
            log.warn(WRAPPER_TRANSFER_RESPONSE_ERROR, interfaceId, bizSerial, e);
        }
        return null;
    }

    private <T extends TransferBaseResult> T wrapperFileGwResponseV2(FileGwTransferResp gwResp, Class<T> clazz,
                                                                   String interfaceId, String bizSerial) {
        if (gwResp == null) {
            log.warn("网关接口 {} 通信失败,bizSerial:{}", interfaceId, bizSerial);
            return null;
        }
        try {
            Map<String, Object> retExtParamsMap = gwResp.getExtField();
            Object gwData = Optional.ofNullable(retExtParamsMap).map(o -> o.get(ConstantVar.FUNDGW_RET_PARAMS)).orElse(null);
            T resp = JSONObject.parseObject(JSON.toJSONString(gwData), clazz);
            if (resp == null) {
                resp = clazz.newInstance();
            }
            String status = gwResp.isAccept() ? TransResultStatus.SUCCESS.name() : TransResultStatus.FAILED.name();
            resp.setStatus(status);
            resp.setCode(gwResp.getCode());
            resp.setMessage(gwResp.getDesc());
            resp.setBizSerial(gwResp.getBizSerial());
            resp.setDstPath(gwResp.getDstPath());
            resp.setExtField(gwResp.getExtField());
            return resp;
        } catch (Exception e) {
            log.warn(WRAPPER_TRANSFER_RESPONSE_ERROR, interfaceId, bizSerial, e);
        }
        return null;
    }

    /**
     * 封装网关请求报文
     *
     * @param interfaceId 接口id，必传字段
     * @param srcPath     数据迁移的源地址或文件名，可选字段。
     * @param extField    扩展字段，可选字段
     * @return 文件网关数据转移接口的请求参数。当涉及多文件上传下载时，可以使用参数srcPath。
     */
    private FileGwTransferReq buildGwReq(String interfaceId, String srcPath, String extField) {
        FileGwTransferReq transferReq = FileGwTransferReq.builder()
                .bizSerial(UUID.randomUUID().toString())
                .interfaceId(interfaceId)
                .srcPath(srcPath)
                .build();
        if(StringUtils.isNotBlank(extField)){
            Map<String, Object> extFieldMap = JSON.parseObject(extField, new TypeReference<Map<String, Object>>() {
            });
            transferReq.setExtField(extFieldMap);
        }
        return transferReq;
    }

}
